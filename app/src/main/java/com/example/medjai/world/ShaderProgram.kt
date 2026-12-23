package com.example.medjai.world

import android.opengl.GLES20

class LitShader {
    val programId: Int
    val uMvpMatrix: Int
    val uModelMatrix: Int
    val uLightDir: Int
    val uTintColor: Int
    val uEmissive: Int
    val uAlpha: Int
    val aPosition: Int
    val aNormal: Int
    val aColor: Int

    init {
        val vertexSrc = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec3 aColor;
            varying vec3 vNormal;
            varying vec3 vColor;
            varying vec3 vWorldPos;
            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                vWorldPos = worldPos.xyz;
                vNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
                vColor = aColor;
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """.trimIndent()

        val fragmentSrc = """
            precision mediump float;
            uniform vec3 uLightDir;
            uniform vec3 uTintColor;
            uniform float uEmissive;
            uniform float uAlpha;
            varying vec3 vNormal;
            varying vec3 vColor;
            varying vec3 vWorldPos;
            void main() {
                vec3 n = normalize(vNormal);
                vec3 l = normalize(uLightDir);
                float ndl = max(dot(n, l), 0.0);
                // Hemisphere ambient: warm sky top + soft emerald meadow bounce underneath
                float hemi = n.y * 0.5 + 0.5;
                vec3 ambient = mix(vec3(0.24, 0.31, 0.25), vec3(0.56, 0.60, 0.62), hemi);
                // Warm golden sunlight
                vec3 sun = vec3(1.00, 0.93, 0.78) * (ndl * 0.78);
                // Gentle cool rim light from back-left for crisp 3D silhouette separation
                float rim = pow(clamp(1.0 - max(n.y, 0.0), 0.0, 1.0), 2.5) * 0.14;
                vec3 lit = vColor * uTintColor * (ambient + sun + vec3(rim * 0.7, rim * 0.9, rim));
                vec3 finalRgb = mix(lit, vColor * uTintColor * 1.18, clamp(uEmissive, 0.0, 1.0));
                // Soft warm atmospheric haze far from village center
                float dist = length(vWorldPos.xz);
                float fog = smoothstep(22.0, 44.0, dist);
                finalRgb = mix(finalRgb, vec3(0.46, 0.66, 0.61), fog * 0.55);
                gl_FragColor = vec4(finalRgb, uAlpha);
            }
        """.trimIndent()

        programId = ShaderUtils.linkProgram(vertexSrc, fragmentSrc)
        uMvpMatrix = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
        uModelMatrix = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uLightDir = GLES20.glGetUniformLocation(programId, "uLightDir")
        uTintColor = GLES20.glGetUniformLocation(programId, "uTintColor")
        uEmissive = GLES20.glGetUniformLocation(programId, "uEmissive")
        uAlpha = GLES20.glGetUniformLocation(programId, "uAlpha")
        aPosition = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormal = GLES20.glGetAttribLocation(programId, "aNormal")
        aColor = GLES20.glGetAttribLocation(programId, "aColor")
    }
}

class FlatShader {
    val programId: Int
    val uMvpMatrix: Int
    val uColor: Int
    val aPosition: Int

    init {
        val vertexSrc = """
            uniform mat4 uMvpMatrix;
            attribute vec3 aPosition;
            void main() {
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """.trimIndent()

        val fragmentSrc = """
            precision mediump float;
            uniform vec4 uColor;
            void main() {
                gl_FragColor = uColor;
            }
        """.trimIndent()

        programId = ShaderUtils.linkProgram(vertexSrc, fragmentSrc)
        uMvpMatrix = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
        uColor = GLES20.glGetUniformLocation(programId, "uColor")
        aPosition = GLES20.glGetAttribLocation(programId, "aPosition")
    }
}

object ShaderUtils {
    private fun compile(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }

    fun linkProgram(vertSrc: String, fragSrc: String): Int {
        val v = compile(GLES20.GL_VERTEX_SHADER, vertSrc)
        val f = compile(GLES20.GL_FRAGMENT_SHADER, fragSrc)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, v)
        GLES20.glAttachShader(prog, f)
        GLES20.glLinkProgram(prog)
        GLES20.glDeleteShader(v)
        GLES20.glDeleteShader(f)
        return prog
    }
}
