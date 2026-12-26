package com.winlaunch.winrender

import android.opengl.EGL14
import android.opengl.EGLDisplay

/**
 * Information about the EGL display that owns the current GL context.
 * This is useful for distinguishing the EGL implementation from the GLES
 * renderer selected by the launcher.
 */
data class EglContextInfo(
    val displayAvailable: Boolean,
    val vendor: String,
    val version: String,
    val clientApis: String,
    val extensions: Set<String>,
    val errorCode: Int
) {
    fun toReport(): String = buildString {
        appendLine("EGL")
        appendLine("  Current display: ${if (displayAvailable) "available" else "not available"}")
        appendLine("  Vendor: ${vendor.ifBlank { "Unknown" }}")
        appendLine("  Version: ${version.ifBlank { "Unknown" }}")
        appendLine("  Client APIs: ${clientApis.ifBlank { "Unknown" }}")
        appendLine("  EGL extensions: ${extensions.size}")
        appendLine("  eglGetError: 0x${errorCode.toString(16).uppercase()}")
    }

    companion object {
        /** Must be called on a thread where the EGL context is current. */
        fun readCurrent(): EglContextInfo {
            val display: EGLDisplay = EGL14.eglGetCurrentDisplay()
            if (display == EGL14.EGL_NO_DISPLAY) {
                return EglContextInfo(
                    displayAvailable = false,
                    vendor = "",
                    version = "",
                    clientApis = "",
                    extensions = emptySet(),
                    errorCode = EGL14.eglGetError()
                )
            }

            fun query(name: Int): String =
                EGL14.eglQueryString(display, name)?.trim().orEmpty()

            val extensionSet = query(EGL14.EGL_EXTENSIONS)
                .split(Regex("""\\s+"""))
                .filter(String::isNotBlank)
                .toSet()

            return EglContextInfo(
                displayAvailable = true,
                vendor = query(EGL14.EGL_VENDOR),
                version = query(EGL14.EGL_VERSION),
                clientApis = query(EGL14.EGL_CLIENT_APIS),
                extensions = extensionSet,
                errorCode = EGL14.eglGetError()
            )
        }
    }
}
