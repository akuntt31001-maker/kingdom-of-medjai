package com.example.medjai.camera

import android.opengl.Matrix
import com.example.medjai.world.GridSystem
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

class IsometricCamera {
    companion object {
        const val MIN_DISTANCE = 13.5f
        const val MAX_DISTANCE = 37.0f
        const val DEFAULT_DISTANCE = 23.5f
        const val WORLD_PAN_LIMIT = 10.5f
        private const val AZIMUTH_RAD = (PI / 4.0).toFloat()          // 45° true isometric angle
        private const val ELEVATION_RAD = (38.0 * PI / 180.0).toFloat() // 38° heroic diorama tilt
        private const val FOV_DEG = 34f
        private const val NEAR_PLANE = 1.5f
        private const val FAR_PLANE = 120f
    }

    var targetX = 0f
        private set
    var targetZ = 0f
        private set
    var distance = DEFAULT_DISTANCE
        private set

    private var desiredTargetX = 0f
    private var desiredTargetZ = 0f
    private var desiredDistance = DEFAULT_DISTANCE

    var viewportWidth = 1080
        private set
    var viewportHeight = 1920
        private set

    val viewMatrix = FloatArray(16)
    val projMatrix = FloatArray(16)
    val vpMatrix = FloatArray(16)
    private val invVpMatrix = FloatArray(16)

    private val eyePos = FloatArray(3)
    private val forward = FloatArray(3)
    private val right = FloatArray(3)

    init {
        updateBasis()
        recomputeMatrices()
    }

    fun setViewport(width: Int, height: Int) {
        viewportWidth = width.coerceAtLeast(1)
        viewportHeight = height.coerceAtLeast(1)
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        // Slightly widen FOV on narrow portrait phones so the whole starter village reads cleanly
        val effectiveFov = if (aspect < 0.72f) FOV_DEG + 11f else if (aspect < 1.0f) FOV_DEG + 5f else FOV_DEG
        Matrix.perspectiveM(projMatrix, 0, effectiveFov, aspect, NEAR_PLANE, FAR_PLANE)
        recomputeMatrices()
    }

    fun panByScreenDelta(dxPx: Float, dyPx: Float) {
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        val effectiveFov = if (aspect < 0.72f) FOV_DEG + 11f else if (aspect < 1.0f) FOV_DEG + 5f else FOV_DEG
        val visibleWorldHeight = 2f * distance * tan((effectiveFov * PI / 360.0).toFloat())
        val unitsPerPx = visibleWorldHeight / viewportHeight.toFloat()

        // Project camera horizontal right vector onto XZ plane
        val rx = right[0]
        val rz = right[2]
        // Project camera forward vector onto XZ plane (screen up = +forwardXZ)
        val fx = forward[0]
        val fz = forward[2]
        val fLen = kotlin.math.sqrt(fx * fx + fz * fz).coerceAtLeast(0.001f)
        val nfx = fx / fLen
        val nfz = fz / fLen

        // Scale forward drag slightly for elevation foreshortening
        val invSinElev = (1f / sin(ELEVATION_RAD)).coerceAtMost(1.85f)

        val moveRight = -dxPx * unitsPerPx
        val moveUp = dyPx * unitsPerPx * invSinElev * 0.72f

        desiredTargetX = (desiredTargetX + rx * moveRight + nfx * moveUp)
            .coerceIn(-WORLD_PAN_LIMIT, WORLD_PAN_LIMIT)
        desiredTargetZ = (desiredTargetZ + rz * moveRight + nfz * moveUp)
            .coerceIn(-WORLD_PAN_LIMIT, WORLD_PAN_LIMIT)
    }

    fun zoomByScale(scaleFactor: Float) {
        if (scaleFactor <= 0.01f || !scaleFactor.isFinite()) return
        desiredDistance = (desiredDistance / scaleFactor).coerceIn(MIN_DISTANCE, MAX_DISTANCE)
    }

    fun centerOnVillage() {
        desiredTargetX = 0f
        desiredTargetZ = 0f
        desiredDistance = DEFAULT_DISTANCE
    }

    fun focusOnWorld(wx: Float, wz: Float, targetDist: Float = distance.coerceAtMost(21f)) {
        desiredTargetX = wx.coerceIn(-WORLD_PAN_LIMIT, WORLD_PAN_LIMIT)
        desiredTargetZ = wz.coerceIn(-WORLD_PAN_LIMIT, WORLD_PAN_LIMIT)
        desiredDistance = targetDist.coerceIn(MIN_DISTANCE, MAX_DISTANCE)
    }

    fun update(dtSeconds: Float) {
        val alpha = 1f - kotlin.math.exp(-10.5f * dtSeconds.coerceIn(0.001f, 0.1f))
        targetX += (desiredTargetX - targetX) * alpha
        targetZ += (desiredTargetZ - targetZ) * alpha
        distance += (desiredDistance - distance) * alpha
        updateBasis()
        recomputeMatrices()
    }

    private fun updateBasis() {
        val cosEl = cos(ELEVATION_RAD)
        val sinEl = sin(ELEVATION_RAD)
        val cosAz = cos(AZIMUTH_RAD)
        val sinAz = sin(AZIMUTH_RAD)

        eyePos[0] = targetX + distance * cosEl * cosAz
        eyePos[1] = distance * sinEl
        eyePos[2] = targetZ + distance * cosEl * sinAz

        forward[0] = -cosEl * cosAz
        forward[1] = -sinEl
        forward[2] = -cosEl * sinAz

        // Right = normalize(forward x (0, 1, 0))
        right[0] = -sinAz
        right[1] = 0f
        right[2] = cosAz
    }

    private fun recomputeMatrices() {
        Matrix.setLookAtM(
            viewMatrix, 0,
            eyePos[0], eyePos[1], eyePos[2],
            targetX, 0f, targetZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        Matrix.invertM(invVpMatrix, 0, vpMatrix, 0)
    }

    /**
     * Casts a ray from screen pixel coordinates (top-left origin) onto the Y=0 ground plane.
     * Returns FloatArray(2) [worldX, worldZ], or null if parallel/behind camera.
     */
    fun screenToGround(screenX: Float, screenY: Float): FloatArray? {
        val ndcX = (2f * screenX / viewportWidth.toFloat()) - 1f
        val ndcY = 1f - (2f * screenY / viewportHeight.toFloat())

        val nearPoint = FloatArray(4)
        val farPoint = FloatArray(4)
        Matrix.multiplyMV(nearPoint, 0, invVpMatrix, 0, floatArrayOf(ndcX, ndcY, -1f, 1f), 0)
        Matrix.multiplyMV(farPoint, 0, invVpMatrix, 0, floatArrayOf(ndcX, ndcY, 1f, 1f), 0)

        if (nearPoint[3] == 0f || farPoint[3] == 0f) return null
        val nx = nearPoint[0] / nearPoint[3]
        val ny = nearPoint[1] / nearPoint[3]
        val nz = nearPoint[2] / nearPoint[3]

        val fx = farPoint[0] / farPoint[3]
        val fy = farPoint[1] / farPoint[3]
        val fz = farPoint[2] / farPoint[3]

        val dirX = fx - nx
        val dirY = fy - ny
        val dirZ = fz - nz
        if (kotlin.math.abs(dirY) < 0.0001f) return null

        val t = -ny / dirY
        if (t < 0f) return null

        return floatArrayOf(nx + dirX * t, nz + dirZ * t)
    }

    fun screenToGrid(screenX: Float, screenY: Float): Pair<Int, Int>? {
        val hit = screenToGround(screenX, screenY) ?: return null
        return GridSystem.worldToGrid(hit[0], hit[1])
    }
}
