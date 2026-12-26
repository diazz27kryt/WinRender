package com.winlaunch.winrender

/**
 * WinRender's Android-side inspection API.
 *
 * All methods that query GLES require a current EGL/OpenGL ES context. The
 * diagnostics app creates that context through GLSurfaceView.
 */
object WinRender {
    const val VERSION = "0.2.0-dev"

    /** Reads the current device and driver information. */
    fun describeCurrentGlContext(): GlDeviceInfo =
        inspectCurrentContext().device

    /** Reads limits and extension support from the current GLES context. */
    fun inspectCurrentContext(): GlCapabilities =
        GlCapabilities.readCurrent()

    /** Runs a small off-screen shader/render/readback test. */
    fun runSmokeTest(): GlSmokeTestResult =
        GlSmokeTest.run()
}

data class GlDeviceInfo(
    val version: String,
    val renderer: String,
    val vendor: String
)
