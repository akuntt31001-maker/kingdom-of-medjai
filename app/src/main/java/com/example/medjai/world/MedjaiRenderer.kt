package com.example.medjai.world

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.medjai.buildings.BuildingMeshLibrary
import com.example.medjai.camera.IsometricCamera
import com.example.medjai.core.BuildingInstance
import com.example.medjai.core.BuildingType
import com.example.medjai.core.DecoKind
import com.example.medjai.core.PlacementState
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class RenderSceneSnapshot(
    val buildings: List<BuildingInstance> = emptyList(),
    val selectedBuildingId: Long? = null,
    val placementState: PlacementState = PlacementState.Idle,
    val showGrid: Boolean = false,
    val showShadows: Boolean = true
)

class MedjaiRenderer(
    val camera: IsometricCamera
) : GLSurfaceView.Renderer {

    @Volatile
    var sceneSnapshot: RenderSceneSnapshot = RenderSceneSnapshot()

    private lateinit var litShader: LitShader
    private lateinit var flatShader: FlatShader
    private lateinit var worldGen: WorldGenerator
    private lateinit var buildingMeshes: BuildingMeshLibrary

    private lateinit var gridLinesBuffer: FloatBuffer
    private var gridLineVertexCount = 0
    private lateinit var unitQuadBuffer: FloatBuffer
    private lateinit var shadowDiscBuffer: FloatBuffer
    private var shadowDiscVertexCount = 0

    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val lightDir = floatArrayOf(0.58f, 0.78f, 0.42f)

    private var lastFrameNs = 0L
    private var elapsedSec = 0f

    // Reusable buffers to avoid GC pressure per frame
    private val tintNormal = floatArrayOf(1f, 1f, 1f)
    private val tintGhostValid = floatArrayOf(0.45f, 1.0f, 0.58f)
    private val tintGhostInvalid = floatArrayOf(1.0f, 0.36f, 0.32f)
    private val tintSelected = floatArrayOf(1.08f, 1.05f, 0.96f)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // Warm sunlit misty turquoise-emerald horizon sky
        GLES20.glClearColor(0.38f, 0.62f, 0.57f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        litShader = LitShader()
        flatShader = FlatShader()
        worldGen = WorldGenerator()
        buildingMeshes = BuildingMeshLibrary()

        buildGridLinesBuffer()
        buildUnitQuadBuffer()
        buildShadowDiscBuffer()
        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        camera.setViewport(width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNs = System.nanoTime()
        val dt = ((nowNs - lastFrameNs) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
        lastFrameNs = nowNs
        elapsedSec += dt

        camera.update(dt)
        val snap = sceneSnapshot

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // 1. Render opaque lit 3D terrain & water
        GLES20.glUseProgram(litShader.programId)
        GLES20.glUniform3f(litShader.uLightDir, lightDir[0], lightDir[1], lightDir[2])

        Matrix.setIdentityM(modelMatrix, 0)
        drawMesh(worldGen.terrainMesh, tintNormal, 0f, 1f)

        // Gentle animated shimmer on turquoise oasis river
        val shimmer = 0.22f + 0.08f * sin(elapsedSec * 2.2f)
        drawMesh(worldGen.waterMesh, floatArrayOf(0.95f, 1.0f, 1.02f), shimmer, 0.90f)

        // 2. Flat overlays: Shadows, Grid lines, Selection highlight, Placement footprint
        GLES20.glUseProgram(flatShader.programId)
        GLES20.glDepthMask(false)

        if (snap.showShadows) {
            drawShadows(snap)
        }

        if (snap.showGrid) {
            drawGridLines()
        }

        // Highlight selected building footprint pad
        if (snap.selectedBuildingId != null && snap.placementState is PlacementState.Idle) {
            val selected = snap.buildings.firstOrNull { it.id == snap.selectedBuildingId }
            if (selected != null) {
                val pulse = 0.28f + 0.14f * sin(elapsedSec * 5f)
                drawFootprintPad(
                    selected.gridX, selected.gridZ, selected.footprint,
                    1.0f, 0.85f, 0.32f, pulse
                )
            }
        }

        // Draw placement footprint indicator (Green = valid, Red = blocked)
        when (val p = snap.placementState) {
            is PlacementState.PlacingNew -> {
                if (p.isValid) {
                    drawFootprintPad(p.gridX, p.gridZ, p.type.footprint, 0.25f, 0.96f, 0.48f, 0.44f)
                } else {
                    drawFootprintPad(p.gridX, p.gridZ, p.type.footprint, 0.96f, 0.26f, 0.24f, 0.50f)
                }
            }
            is PlacementState.MovingExisting -> {
                if (p.isValid) {
                    drawFootprintPad(p.gridX, p.gridZ, p.type.footprint, 0.25f, 0.96f, 0.48f, 0.44f)
                } else {
                    drawFootprintPad(p.gridX, p.gridZ, p.type.footprint, 0.96f, 0.26f, 0.24f, 0.50f)
                }
            }
            PlacementState.Idle -> Unit
        }

        GLES20.glDepthMask(true)

        // 3. Render 3D decorations (trees, palms, rocks, bushes, torches)
        GLES20.glUseProgram(litShader.programId)
        GLES20.glUniform3f(litShader.uLightDir, lightDir[0], lightDir[1], lightDir[2])

        for (deco in worldGen.decorations) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, deco.x, 0f, deco.z)
            Matrix.rotateM(modelMatrix, 0, deco.rotationDeg, 0f, 1f, 0f)
            Matrix.scaleM(modelMatrix, 0, deco.scale, deco.scale, deco.scale)
            val mesh = when (deco.kind) {
                DecoKind.PINE_TREE -> worldGen.pineMesh
                DecoKind.OAK_TREE -> worldGen.oakMesh
                DecoKind.PALM_TREE -> worldGen.palmMesh
                DecoKind.ROCK_CLUSTER -> worldGen.rockMesh
                DecoKind.BUSH -> worldGen.bushMesh
                DecoKind.BANNER_TORCH -> worldGen.torchPostMesh
            }
            drawMesh(mesh, tintNormal, 0f, 1f)

            if (deco.kind == DecoKind.BANNER_TORCH) {
                val flameScale = 0.85f + 0.22f * sin(elapsedSec * 9.5f + deco.x * 2f)
                Matrix.translateM(modelMatrix, 0, 0f, 1.46f, 0f)
                Matrix.scaleM(modelMatrix, 0, flameScale, flameScale * 1.15f, flameScale)
                drawMesh(buildingMeshes.torchFlame, tintNormal, 0.95f, 0.95f)
            }
        }

        // 4. Render all placed kingdom buildings
        val movingId = (snap.placementState as? PlacementState.MovingExisting)?.buildingId
        for (b in snap.buildings) {
            if (b.id == movingId) continue
            val isSelected = b.id == snap.selectedBuildingId
            val wx = GridSystem.gridToWorldX(b.gridX, b.footprint)
            val wz = GridSystem.gridToWorldZ(b.gridZ, b.footprint)
            // Subtle architectural growth as buildings level up!
            val levelHeightScale = 1f + (b.level - 1) * 0.055f
            val tint = if (isSelected) tintSelected else tintNormal
            val emissive = if (isSelected) 0.14f + 0.05f * sin(elapsedSec * 5f) else 0f
            drawBuildingAt(b.type, wx, wz, levelHeightScale, tint, emissive, 1f, b.id)

            // Floating bobbing 3D beacon above mines/collectors with ready resources
            if (b.hasCollectable) {
                val bob = 2.65f + 0.18f * sin(elapsedSec * 3.8f + b.id * 1.1f)
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, wx, bob, wz)
                Matrix.rotateM(modelMatrix, 0, (elapsedSec * 95f + b.id * 45f) % 360f, 0f, 1f, 0f)
                val beacon = if (b.type == BuildingType.GOLD_MINE) {
                    buildingMeshes.goldBeacon
                } else {
                    buildingMeshes.elixirBeacon
                }
                drawMesh(beacon, tintNormal, 0.85f, 0.95f)
            }
        }

        // 5. Render ghost preview mesh when placing or moving a building
        when (val p = snap.placementState) {
            is PlacementState.PlacingNew -> {
                val wx = GridSystem.gridToWorldX(p.gridX, p.type.footprint)
                val wz = GridSystem.gridToWorldZ(p.gridZ, p.type.footprint)
                val ghostTint = if (p.isValid) tintGhostValid else tintGhostInvalid
                drawBuildingAt(p.type, wx, wz, 1.0f, ghostTint, 0.40f, 0.72f, 999L)
            }
            is PlacementState.MovingExisting -> {
                val wx = GridSystem.gridToWorldX(p.gridX, p.type.footprint)
                val wz = GridSystem.gridToWorldZ(p.gridZ, p.type.footprint)
                val ghostTint = if (p.isValid) tintGhostValid else tintGhostInvalid
                drawBuildingAt(p.type, wx, wz, 1.0f, ghostTint, 0.40f, 0.72f, p.buildingId)
            }
            PlacementState.Idle -> Unit
        }
    }

    private fun drawBuildingAt(
        type: BuildingType,
        wx: Float,
        wz: Float,
        heightScale: Float,
        tint: FloatArray,
        emissive: Float,
        alpha: Float,
        seedId: Long
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, wx, 0f, wz)
        Matrix.scaleM(modelMatrix, 0, 1f, heightScale, 1f)
        drawMesh(buildingMeshes.getStaticMesh(type), tint, emissive, alpha)

        // Animated signature details per building type
        when (type) {
            BuildingType.TOWN_HALL -> {
                val bob = 4.95f + 0.14f * sin(elapsedSec * 2.6f)
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, wx, bob * heightScale, wz)
                Matrix.rotateM(modelMatrix, 0, (elapsedSec * 52f) % 360f, 0f, 1f, 0f)
                drawMesh(buildingMeshes.townHallCrystal, tint, 0.68f, alpha)
            }
            BuildingType.CANNON -> {
                val sweep = 32f * sin(elapsedSec * 0.85f + seedId * 0.9f) + 25f
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, wx, 0f, wz)
                Matrix.rotateM(modelMatrix, 0, sweep, 0f, 1f, 0f)
                Matrix.scaleM(modelMatrix, 0, 1f, heightScale, 1f)
                drawMesh(buildingMeshes.cannonBarrel, tint, emissive, alpha)
            }
            BuildingType.ELIXIR_COLLECTOR -> {
                val bob = 2.45f + 0.12f * sin(elapsedSec * 3.1f + seedId)
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, wx, bob * heightScale, wz)
                Matrix.rotateM(modelMatrix, 0, (elapsedSec * 70f) % 360f, 0f, 1f, 0f)
                drawMesh(buildingMeshes.elixirOrb, tint, 0.62f, alpha)
            }
            else -> Unit
        }
    }

    private fun drawMesh(mesh: ColorMesh, tint: FloatArray, emissive: Float, alpha: Float) {
        Matrix.multiplyMM(mvpMatrix, 0, camera.vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(litShader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(litShader.uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform3f(litShader.uTintColor, tint[0], tint[1], tint[2])
        GLES20.glUniform1f(litShader.uEmissive, emissive)
        GLES20.glUniform1f(litShader.uAlpha, alpha)
        mesh.draw(litShader)
    }

    private fun drawShadows(snap: RenderSceneSnapshot) {
        GLES20.glUniform4f(flatShader.uColor, 0.08f, 0.18f, 0.11f, 0.28f)
        for (b in snap.buildings) {
            val wx = GridSystem.gridToWorldX(b.gridX, b.footprint) - 0.28f
            val wz = GridSystem.gridToWorldZ(b.gridZ, b.footprint) - 0.22f
            val r = b.footprint * 0.56f
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, wx, 0.015f, wz)
            Matrix.scaleM(modelMatrix, 0, r * 1.12f, 1f, r * 0.96f)
            drawFlatBuffer(shadowDiscBuffer, shadowDiscVertexCount, GLES20.GL_TRIANGLE_FAN)
        }
        for (d in worldGen.decorations) {
            if (d.kind == DecoKind.BANNER_TORCH) continue
            val r = d.scale * 0.92f
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, d.x - 0.24f, 0.015f, d.z - 0.18f)
            Matrix.scaleM(modelMatrix, 0, r, 1f, r * 0.9f)
            drawFlatBuffer(shadowDiscBuffer, shadowDiscVertexCount, GLES20.GL_TRIANGLE_FAN)
        }
    }

    private fun drawGridLines() {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, camera.vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(flatShader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniform4f(flatShader.uColor, 1f, 1f, 0.90f, 0.34f)
        gridLinesBuffer.position(0)
        GLES20.glVertexAttribPointer(flatShader.aPosition, 3, GLES20.GL_FLOAT, false, 0, gridLinesBuffer)
        GLES20.glEnableVertexAttribArray(flatShader.aPosition)
        GLES20.glLineWidth(2f)
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, gridLineVertexCount)
    }

    private fun drawFootprintPad(
        gridX: Int,
        gridZ: Int,
        footprint: Int,
        r: Float,
        g: Float,
        b: Float,
        a: Float
    ) {
        val wx = GridSystem.gridToWorldX(gridX, footprint)
        val wz = GridSystem.gridToWorldZ(gridZ, footprint)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, wx, 0.035f, wz)
        Matrix.scaleM(modelMatrix, 0, footprint.toFloat(), 1f, footprint.toFloat())
        GLES20.glUniform4f(flatShader.uColor, r, g, b, a)
        drawFlatBuffer(unitQuadBuffer, 4, GLES20.GL_TRIANGLE_FAN)
    }

    private fun drawFlatBuffer(buffer: FloatBuffer, count: Int, mode: Int) {
        Matrix.multiplyMM(mvpMatrix, 0, camera.vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(flatShader.uMvpMatrix, 1, false, mvpMatrix, 0)
        buffer.position(0)
        GLES20.glVertexAttribPointer(flatShader.aPosition, 3, GLES20.GL_FLOAT, false, 0, buffer)
        GLES20.glEnableVertexAttribArray(flatShader.aPosition)
        GLES20.glDrawArrays(mode, 0, count)
    }

    private fun buildGridLinesBuffer() {
        val lines = mutableListOf<Float>()
        val n = GridSystem.GRID_SIZE
        val h = GridSystem.HALF_GRID
        val y = 0.025f
        for (i in 0..n) {
            val c = i - h
            // X line
            lines.add(-h); lines.add(y); lines.add(c)
            lines.add(h); lines.add(y); lines.add(c)
            // Z line
            lines.add(c); lines.add(y); lines.add(-h)
            lines.add(c); lines.add(y); lines.add(h)
        }
        gridLineVertexCount = lines.size / 3
        gridLinesBuffer = ByteBuffer.allocateDirect(lines.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer().apply {
                put(lines.toFloatArray())
                position(0)
            }
    }

    private fun buildUnitQuadBuffer() {
        val verts = floatArrayOf(
            -0.5f, 0f, -0.5f,
            -0.5f, 0f, 0.5f,
            0.5f, 0f, 0.5f,
            0.5f, 0f, -0.5f
        )
        unitQuadBuffer = ByteBuffer.allocateDirect(verts.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer().apply {
                put(verts)
                position(0)
            }
    }

    private fun buildShadowDiscBuffer() {
        val segments = 14
        val verts = FloatArray((segments + 2) * 3)
        var idx = 0
        verts[idx++] = 0f; verts[idx++] = 0f; verts[idx++] = 0f
        for (s in segments downTo 0) {
            val a = (2f * PI.toFloat() * s) / segments
            verts[idx++] = cos(a)
            verts[idx++] = 0f
            verts[idx++] = sin(a)
        }
        shadowDiscVertexCount = segments + 2
        shadowDiscBuffer = ByteBuffer.allocateDirect(verts.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer().apply {
                put(verts)
                position(0)
            }
    }
}
