package com.winlaunch.winrender

/**
 * Entry point for WinRender's Android-side capability diagnostics.
 *
 * This is an initial scaffold. It does not create a Minecraft-compatible
 * rendering backend yet.
 */
object WinRender {
    const val VERSION = "0.1.0-dev"

    /**
     * Returns a concise description of the current Android OpenGL ES context.
     * Call this only after a valid EGL context has been made current.
     */
    fun describeCurrentGlContext(): GlDeviceInfo {
        val glVersion = android.opengl.GLES20.glGetString(android.opengl.GLES20.GL_VERSION)
            ?: "Unknown"
        val renderer = android.opengl.GLES20.glGetString(android.opengl.GLES20.GL_RENDERER)
            ?: "Unknown"
        val vendor = android.opengl.GLES20.glGetString(android.opengl.GLES20.GL_VENDOR)
            ?: "Unknown"

        return GlDeviceInfo(
            version = glVersion,
            renderer = renderer,
            vendor = vendor
        )
    }
}

data class GlDeviceInfo(
    val version: String,
    val renderer: String,
    val vendor: String
)
