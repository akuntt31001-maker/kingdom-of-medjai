package com.example.medjai.world

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Packed GPU-friendly static vertex buffer:
 * stride = 9 floats = pos(3) + normal(3) + color(3)
 */
class ColorMesh(
    val vertexBuffer: FloatBuffer,
    val vertexCount: Int
) {
    fun draw(shader: LitShader) {
        if (vertexCount <= 0) return
        val stride = 9 * 4
        vertexBuffer.position(0)
        GLES20.glVertexAttribPointer(shader.aPosition, 3, GLES20.GL_FLOAT, false, stride, vertexBuffer)
        GLES20.glEnableVertexAttribArray(shader.aPosition)

        vertexBuffer.position(3)
        GLES20.glVertexAttribPointer(shader.aNormal, 3, GLES20.GL_FLOAT, false, stride, vertexBuffer)
        GLES20.glEnableVertexAttribArray(shader.aNormal)

        vertexBuffer.position(6)
        GLES20.glVertexAttribPointer(shader.aColor, 3, GLES20.GL_FLOAT, false, stride, vertexBuffer)
        GLES20.glEnableVertexAttribArray(shader.aColor)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
    }
}

class MeshBuilder(initialCapacityFloats: Int = 4096) {
    private var data = FloatArray(initialCapacityFloats)
    private var size = 0

    private fun ensure(extra: Int) {
        if (size + extra > data.size) {
            var next = data.size * 2
            while (next < size + extra) next *= 2
            data = data.copyOf(next)
        }
    }

    fun rgb(hex: Int): FloatArray = floatArrayOf(
        ((hex shr 16) and 0xFF) / 255f,
        ((hex shr 8) and 0xFF) / 255f,
        (hex and 0xFF) / 255f
    )

    fun tri(
        ax: Float, ay: Float, az: Float,
        bx: Float, by: Float, bz: Float,
        cx: Float, cy: Float, cz: Float,
        hex: Int,
        shade: Float = 1f
    ) {
        val ux = bx - ax; val uy = by - ay; val uz = bz - az
        val vx = cx - ax; val vy = cy - ay; val vz = cz - az
        var nx = uy * vz - uz * vy
        var ny = uz * vx - ux * vz
        var nz = ux * vy - uy * vx
        val len = sqrt(nx * nx + ny * ny + nz * nz)
        if (len > 1e-5f) {
            nx /= len; ny /= len; nz /= len
        } else {
            nx = 0f; ny = 1f; nz = 0f
        }
        val r = (((hex shr 16) and 0xFF) / 255f * shade).coerceIn(0f, 1f)
        val g = (((hex shr 8) and 0xFF) / 255f * shade).coerceIn(0f, 1f)
        val b = ((hex and 0xFF) / 255f * shade).coerceIn(0f, 1f)

        ensure(27)
        val d = data
        var i = size
        d[i++] = ax; d[i++] = ay; d[i++] = az; d[i++] = nx; d[i++] = ny; d[i++] = nz; d[i++] = r; d[i++] = g; d[i++] = b
        d[i++] = bx; d[i++] = by; d[i++] = bz; d[i++] = nx; d[i++] = ny; d[i++] = nz; d[i++] = r; d[i++] = g; d[i++] = b
        d[i++] = cx; d[i++] = cy; d[i++] = cz; d[i++] = nx; d[i++] = ny; d[i++] = nz; d[i++] = r; d[i++] = g; d[i++] = b
        size = i
    }

    fun quad(
        ax: Float, ay: Float, az: Float,
        bx: Float, by: Float, bz: Float,
        cx: Float, cy: Float, cz: Float,
        dx: Float, dy: Float, dz: Float,
        hex: Int,
        shade: Float = 1f
    ) {
        tri(ax, ay, az, bx, by, bz, cx, cy, cz, hex, shade)
        tri(ax, ay, az, cx, cy, cz, dx, dy, dz, hex, shade)
    }

    /**
     * Adds an axis-aligned box with center X/Z, bottom Y = y0, height = h.
     */
    fun box(
        cx: Float, y0: Float, cz: Float,
        w: Float, h: Float, d: Float,
        hex: Int,
        topHex: Int = hex
    ) {
        val x0 = cx - w / 2f; val x1 = cx + w / 2f
        val z0 = cz - d / 2f; val z1 = cz + d / 2f
        val y1 = y0 + h
        // Top
        quad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, topHex, 1.04f)
        // Front (+Z)
        quad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, hex, 1.00f)
        // Back (-Z)
        quad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, hex, 0.86f)
        // Right (+X)
        quad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, hex, 0.94f)
        // Left (-X)
        quad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, hex, 0.88f)
    }

    /**
     * Adds a gable/pitched triangular prism roof along X or Z.
     */
    fun gableRoof(
        cx: Float, y0: Float, cz: Float,
        w: Float, h: Float, d: Float,
        hex: Int,
        alongX: Boolean = true
    ) {
        val x0 = cx - w / 2f; val x1 = cx + w / 2f
        val z0 = cz - d / 2f; val z1 = cz + d / 2f
        val y1 = y0 + h
        if (alongX) {
            // Slopes
            quad(x0, y0, z1, x1, y0, z1, x1, y1, cz, x0, y1, cz, hex, 1.02f)
            quad(x1, y0, z0, x0, y0, z0, x0, y1, cz, x1, y1, cz, hex, 0.85f)
            // Gable caps
            tri(x1, y0, z1, x1, y0, z0, x1, y1, cz, hex, 0.78f)
            tri(x0, y0, z0, x0, y0, z1, x0, y1, cz, hex, 0.78f)
        } else {
            quad(x1, y0, z1, x1, y0, z0, cx, y1, z0, cx, y1, z1, hex, 1.02f)
            quad(x0, y0, z0, x0, y0, z1, cx, y1, z1, cx, y1, z0, hex, 0.86f)
            tri(x0, y0, z1, x1, y0, z1, cx, y1, z1, hex, 0.78f)
            tri(x1, y0, z0, x0, y0, z0, cx, y1, z0, hex, 0.78f)
        }
    }

    /**
     * Adds a cylinder or frustum/cone with custom segment count.
     */
    fun cylinder(
        cx: Float, y0: Float, cz: Float,
        rBottom: Float, rTop: Float, h: Float,
        segments: Int,
        hex: Int,
        topHex: Int = hex,
        rotOffsetRad: Float = 0f,
        capTop: Boolean = true
    ) {
        val y1 = y0 + h
        for (s in 0 until segments) {
            val a0 = rotOffsetRad + (2f * PI.toFloat() * s) / segments
            val a1 = rotOffsetRad + (2f * PI.toFloat() * (s + 1)) / segments
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val bx0 = cx + c0 * rBottom; val bz0 = cz + s0 * rBottom
            val bx1 = cx + c1 * rBottom; val bz1 = cz + s1 * rBottom
            val tx0 = cx + c0 * rTop; val tz0 = cz + s0 * rTop
            val tx1 = cx + c1 * rTop; val tz1 = cz + s1 * rTop
            val shade = 0.90f + 0.10f * c0
            if (rTop > 0.001f) {
                quad(bx1, y0, bz1, bx0, y0, bz0, tx0, y1, tz0, tx1, y1, tz1, hex, shade)
            } else {
                tri(bx1, y0, bz1, bx0, y0, bz0, cx, y1, cz, hex, shade)
            }
            if (capTop && rTop > 0.001f) {
                tri(cx, y1, cz, tx1, y1, tz1, tx0, y1, tz0, topHex, 1.05f)
            }
        }
    }

    fun pyramid(
        cx: Float, y0: Float, cz: Float,
        w: Float, h: Float, d: Float,
        hex: Int
    ) {
        val x0 = cx - w / 2f; val x1 = cx + w / 2f
        val z0 = cz - d / 2f; val z1 = cz + d / 2f
        val y1 = y0 + h
        tri(x0, y0, z1, x1, y0, z1, cx, y1, cz, hex, 1.03f)
        tri(x1, y0, z1, x1, y0, z0, cx, y1, cz, hex, 0.94f)
        tri(x1, y0, z0, x0, y0, z0, cx, y1, cz, hex, 0.84f)
        tri(x0, y0, z0, x0, y0, z1, cx, y1, cz, hex, 0.89f)
    }

    /**
     * Adds a low-poly faceted crystal / gem octahedron centered at (cx, cy, cz).
     */
    fun crystal(
        cx: Float, cy: Float, cz: Float,
        rx: Float, ry: Float, rz: Float,
        hex: Int
    ) {
        val topY = cy + ry
        val botY = cy - ry
        val pts = arrayOf(
            floatArrayOf(cx + rx, cy, cz),
            floatArrayOf(cx, cy, cz + rz),
            floatArrayOf(cx - rx, cy, cz),
            floatArrayOf(cx, cy, cz - rz)
        )
        for (i in 0 until 4) {
            val a = pts[i]
            val b = pts[(i + 1) % 4]
            val shade = if (i < 2) 1.08f else 0.88f
            tri(b[0], b[1], b[2], a[0], a[1], a[2], cx, topY, cz, hex, shade)
            tri(a[0], a[1], a[2], b[0], b[1], b[2], cx, botY, cz, hex, shade * 0.82f)
        }
    }

    /**
     * Adds a tilted horizontal cylinder (great for cannon barrels or mine beams!).
     */
    fun horizCylinder(
        cx: Float, cy: Float, cz: Float,
        length: Float, rBack: Float, rFront: Float,
        segments: Int, hex: Int
    ) {
        val z0 = cz - length / 2f
        val z1 = cz + length / 2f
        for (s in 0 until segments) {
            val a0 = (2f * PI.toFloat() * s) / segments
            val a1 = (2f * PI.toFloat() * (s + 1)) / segments
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            quad(
                cx + c0 * rBack, cy + s0 * rBack, z0,
                cx + c1 * rBack, cy + s1 * rBack, z0,
                cx + c1 * rFront, cy + s1 * rFront, z1,
                cx + c0 * rFront, cy + s0 * rFront, z1,
                hex, 0.90f + 0.12f * s0
            )
            // Front cap
            tri(cx, cy, z1, cx + c0 * rFront, cy + s0 * rFront, z1, cx + c1 * rFront, cy + s1 * rFront, z1, hex, 0.55f)
            // Back cap
            tri(cx, cy, z0, cx + c1 * rBack, cy + s1 * rBack, z0, cx + c0 * rBack, cy + s0 * rBack, z0, hex, 0.80f)
        }
    }

    /**
     * Adds a flat disc (e.g., courtyard cobblestone base or shadow disc).
     */
    fun disc(
        cx: Float, y: Float, cz: Float,
        rx: Float, rz: Float,
        segments: Int, hex: Int
    ) {
        for (s in 0 until segments) {
            val a0 = (2f * PI.toFloat() * s) / segments
            val a1 = (2f * PI.toFloat() * (s + 1)) / segments
            tri(
                cx, y, cz,
                cx + cos(a1) * rx, y, cz + sin(a1) * rz,
                cx + cos(a0) * rx, y, cz + sin(a0) * rz,
                hex, 1.0f
            )
        }
    }

    fun build(): ColorMesh {
        val buf = ByteBuffer.allocateDirect(size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
        buf.put(data, 0, size)
        buf.position(0)
        return ColorMesh(buf, size / 9)
    }
}
