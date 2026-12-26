package com.winlaunch.winrender

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

/** Result of a minimal shader -> framebuffer -> draw -> readback test. */
data class GlSmokeTestResult(
    val shaderCompilationPassed: Boolean,
    val framebufferComplete: Boolean,
    val drawReadbackPassed: Boolean,
    val glError: Int,
    val details: String
) {
    val passed: Boolean
        get() = shaderCompilationPassed &&
            framebufferComplete &&
            drawReadbackPassed &&
            glError == GLES20.GL_NO_ERROR

    fun toReport(): String = buildString {
        appendLine("OpenGL ES smoke test: ${if (passed) "PASS" else "FAIL"}")
        appendLine("  Shader compile/link: ${if (shaderCompilationPassed) "PASS" else "FAIL"}")
        appendLine("  Framebuffer: ${if (framebufferComplete) "PASS" else "FAIL"}")
        appendLine("  Draw + pixel readback: ${if (drawReadbackPassed) "PASS" else "FAIL"}")
        appendLine("  glGetError: 0x${glError.toString(16).uppercase()}")
        if (details.isNotBlank()) appendLine("  Details: $details")
    }
}

/**
 * Small, deterministic test of the basic GLES pipeline. It does not touch the game's
 * framebuffer; it creates and deletes its own 16x16 off-screen target.
 *
 * Call only while a valid EGL context is current.
 */
object GlSmokeTest {
    private const val TARGET_SIZE = 16

    private const val VERTEX_SHADER = """
        attribute vec2 aPosition;
        void main() {
            gl_Position = vec4(aPosition, 0.0, 1.0);
        }
    """

    private const val FRAGMENT_SHADER = """
        precision mediump float;
        void main() {
            gl_FragColor = vec4(0.25, 0.75, 0.50, 1.0);
        }
    """

    fun run(): GlSmokeTestResult {
        var program = 0
        var framebuffer = 0
        var texture = 0
        var shaderPassed = false
        var framebufferPassed = false
        var readbackPassed = false
        var details = ""
        var error = GLES20.GL_NO_ERROR

        clearGlErrors()

        try {
            program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
            shaderPassed = program != 0
            check(shaderPassed) { "Shader program could not be created." }

            val framebuffers = IntArray(1)
            GLES20.glGenFramebuffers(1, framebuffers, 0)
            framebuffer = framebuffers[0]
            check(framebuffer != 0) { "glGenFramebuffers returned 0." }

            val textures = IntArray(1)
            GLES20.glGenTextures(1, textures, 0)
            texture = textures[0]
            check(texture != 0) { "glGenTextures returned 0." }

            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture)
            GLES20.glTexParameteri(
                GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MIN_FILTER,
                GLES20.GL_NEAREST
            )
            GLES20.glTexParameteri(
                GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MAG_FILTER,
                GLES20.GL_NEAREST
            )
            GLES20.glTexImage2D(
                GLES20.GL_TEXTURE_2D,
                0,
                GLES20.GL_RGBA,
                TARGET_SIZE,
                TARGET_SIZE,
                0,
                GLES20.GL_RGBA,
                GLES20.GL_UNSIGNED_BYTE,
                null
            )

            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, framebuffer)
            GLES20.glFramebufferTexture2D(
                GLES20.GL_FRAMEBUFFER,
                GLES20.GL_COLOR_ATTACHMENT0,
                GLES20.GL_TEXTURE_2D,
                texture,
                0
            )
            framebufferPassed =
                GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER) ==
                    GLES20.GL_FRAMEBUFFER_COMPLETE
            check(framebufferPassed) { "Off-screen framebuffer is incomplete." }

            GLES20.glViewport(0, 0, TARGET_SIZE, TARGET_SIZE)
            GLES20.glDisable(GLES20.GL_BLEND)
            GLES20.glDisable(GLES20.GL_DEPTH_TEST)
            GLES20.glClearColor(0f, 0f, 0f, 1f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

            GLES20.glUseProgram(program)
            val positionLocation = GLES20.glGetAttribLocation(program, "aPosition")
            check(positionLocation >= 0) { "aPosition attribute was not found." }

            val vertices = floatBufferOf(
                -1f, -1f,
                 1f, -1f,
                 0f,  1f
            )
            GLES20.glEnableVertexAttribArray(positionLocation)
            GLES20.glVertexAttribPointer(
                positionLocation,
                2,
                GLES20.GL_FLOAT,
                false,
                0,
                vertices
            )
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 3)

            val pixel = ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder())
            GLES20.glReadPixels(
                TARGET_SIZE / 2,
                TARGET_SIZE / 2,
                1,
                1,
                GLES20.GL_RGBA,
                GLES20.GL_UNSIGNED_BYTE,
                pixel
            )
            pixel.position(0)

            val red = pixel.get().toInt() and 0xFF
            val green = pixel.get().toInt() and 0xFF
            val blue = pixel.get().toInt() and 0xFF
            val alpha = pixel.get().toInt() and 0xFF

            readbackPassed =
                red in 45..85 &&
                green in 165..220 &&
                blue in 100..155 &&
                alpha >= 220

            if (!readbackPassed) {
                details = "Unexpected pixel RGBA=($red, $green, $blue, $alpha)."
            }
        } catch (failure: Throwable) {
            details = failure.message ?: failure.javaClass.simpleName
        } finally {
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0)
            GLES20.glUseProgram(0)
            if (texture != 0) GLES20.glDeleteTextures(1, intArrayOf(texture), 0)
            if (framebuffer != 0) GLES20.glDeleteFramebuffers(1, intArrayOf(framebuffer), 0)
            if (program != 0) GLES20.glDeleteProgram(program)
            error = readGlError()
        }

        return GlSmokeTestResult(
            shaderCompilationPassed = shaderPassed,
            framebufferComplete = framebufferPassed,
            drawReadbackPassed = readbackPassed,
            glError = error,
            details = details
        )
    }

    private fun createProgram(vertexSource: String, fragmentSource: String): Int {
        val vertex = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource)
        val fragment = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
        val program = GLES20.glCreateProgram()
        check(program != 0) { "glCreateProgram returned 0." }

        GLES20.glAttachShader(program, vertex)
        GLES20.glAttachShader(program, fragment)
        GLES20.glLinkProgram(program)

        val status = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0)
        val log = GLES20.glGetProgramInfoLog(program)

        GLES20.glDeleteShader(vertex)
        GLES20.glDeleteShader(fragment)

        check(status[0] == GLES20.GL_TRUE) {
            "Program link failed: ${log.ifBlank { "no driver log" }}"
        }
        return program
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        check(shader != 0) { "glCreateShader returned 0." }

        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)

        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        val log = GLES20.glGetShaderInfoLog(shader)

        if (status[0] != GLES20.GL_TRUE) {
            GLES20.glDeleteShader(shader)
            error("Shader compilation failed: ${log.ifBlank { "no driver log" }}")
        }
        return shader
    }

    private fun floatBufferOf(vararg values: Float): FloatBuffer {
        val buffer = ByteBuffer
            .allocateDirect(values.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
        buffer.put(values)
        buffer.position(0)
        return buffer
    }

    private fun clearGlErrors() {
        repeat(16) {
            if (GLES20.glGetError() == GLES20.GL_NO_ERROR) return
        }
    }

    private fun readGlError(): Int {
        var last = GLES20.GL_NO_ERROR
        repeat(16) {
            val current = GLES20.glGetError()
            if (current == GLES20.GL_NO_ERROR) return last
            last = current
        }
        return last
    }
}
