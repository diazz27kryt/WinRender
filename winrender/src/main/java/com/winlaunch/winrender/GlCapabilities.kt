package com.winlaunch.winrender

import android.opengl.GLES20

/**
 * Parsed OpenGL ES version. This is intentionally separate from the driver string,
 * because vendors append build information after the version number.
 */
data class GlVersion(
    val major: Int,
    val minor: Int,
    val isOpenGles: Boolean
) {
    fun isAtLeast(requiredMajor: Int, requiredMinor: Int): Boolean =
        major > requiredMajor || (major == requiredMajor && minor >= requiredMinor)

    companion object {
        private val VERSION_PATTERN = Regex(
            """(?:(OpenGL ES)(?:-[A-Z]+)?\s*)?(\d+)\.(\d+)""",
            RegexOption.IGNORE_CASE
        )

        fun parse(value: String?): GlVersion? {
            val match = VERSION_PATTERN.find(value.orEmpty()) ?: return null
            return GlVersion(
                major = match.groupValues[2].toIntOrNull() ?: return null,
                minor = match.groupValues[3].toIntOrNull() ?: return null,
                isOpenGles = match.groupValues[1].isNotEmpty()
            )
        }
    }
}

/** Capabilities read from the currently bound OpenGL ES context. */
data class GlCapabilities(
    val device: GlDeviceInfo,
    val shadingLanguageVersion: String,
    val parsedVersion: GlVersion?,
    val maxTextureSize: Int,
    val maxRenderbufferSize: Int,
    val maxVertexAttributes: Int,
    val maxCombinedTextureUnits: Int,
    val extensions: Set<String>
) {
    val supportsEs31: Boolean
        get() = parsedVersion?.let { it.isOpenGles && it.isAtLeast(3, 1) } == true

    val supportsEs32: Boolean
        get() = parsedVersion?.let { it.isOpenGles && it.isAtLeast(3, 2) } == true

    val supportsComputeShaders: Boolean
        get() = supportsEs31 ||
            "GL_OES_compute_shader" in extensions ||
            "GL_ARB_compute_shader" in extensions

    val supportsShaderDrawParameters: Boolean
        get() = "GL_ARB_shader_draw_parameters" in extensions ||\n            "GL_EXT_shader_draw_parameters" in extensions

    val supportsMultiDrawIndirect: Boolean
        get() = "GL_ARB_multi_draw_indirect" in extensions ||
            "GL_EXT_multi_draw_indirect" in extensions

    val supportsBufferStorage: Boolean
        get() = "GL_EXT_buffer_storage" in extensions ||
            "GL_ARB_buffer_storage" in extensions

    val supportsTimerQueries: Boolean
        get() = "GL_EXT_disjoint_timer_query" in extensions ||
            "GL_ARB_timer_query" in extensions

    fun toReport(): String = buildString {
        appendLine("WinRender capability report")
        appendLine("OpenGL ES: ${device.version}")
        appendLine("Renderer: ${device.renderer}")
        appendLine("Vendor: ${device.vendor}")
        appendLine("GLSL: $shadingLanguageVersion")
        appendLine("Parsed version: ${parsedVersion?.let { "${if (it.isOpenGles) "ES " else ""}${it.major}.${it.minor}" } ?: "unknown"}")
        appendLine()
        appendLine("Limits")
        appendLine("  Max texture size: $maxTextureSize")
        appendLine("  Max renderbuffer size: $maxRenderbufferSize")
        appendLine("  Max vertex attributes: $maxVertexAttributes")
        appendLine("  Combined texture units: $maxCombinedTextureUnits")
        appendLine()
        appendLine("Feature flags")
        appendLine("  OpenGL ES 3.1+: $supportsEs31")
        appendLine("  OpenGL ES 3.2+: $supportsEs32")
        appendLine("  Compute shaders: $supportsComputeShaders")
        appendLine("  Shader draw parameters: $supportsShaderDrawParameters")
        appendLine("  Multi-draw indirect: $supportsMultiDrawIndirect")
        appendLine("  Buffer storage: $supportsBufferStorage")
        appendLine("  Timer queries: $supportsTimerQueries")
        appendLine()
        appendLine("Extensions (${extensions.size})")
        extensions.sorted().forEach { appendLine("  $it") }
    }

    companion object {
        /** Must be called on a thread where an EGL/OpenGL ES context is current. */
        fun readCurrent(): GlCapabilities {
            fun glString(name: Int): String =
                GLES20.glGetString(name)?.trim().takeUnless { it.isNullOrEmpty() } ?: "Unknown"

            fun glInt(name: Int): Int {
                val value = IntArray(1)
                GLES20.glGetIntegerv(name, value, 0)
                return value[0]
            }

            val version = glString(GLES20.GL_VERSION)
            val extensionString = GLES20.glGetString(GLES20.GL_EXTENSIONS).orEmpty()
            val extensions = extensionString
                .split(Regex("""\s+"""))
                .filter { it.isNotBlank() }
                .toSet()

            return GlCapabilities(
                device = GlDeviceInfo(
                    version = version,
                    renderer = glString(GLES20.GL_RENDERER),
                    vendor = glString(GLES20.GL_VENDOR)
                ),
                shadingLanguageVersion = glString(GLES20.GL_SHADING_LANGUAGE_VERSION),
                parsedVersion = GlVersion.parse(version),
                maxTextureSize = glInt(GLES20.GL_MAX_TEXTURE_SIZE),
                maxRenderbufferSize = glInt(GLES20.GL_MAX_RENDERBUFFER_SIZE),
                maxVertexAttributes = glInt(GLES20.GL_MAX_VERTEX_ATTRIBS),
                maxCombinedTextureUnits = glInt(GLES20.GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS),
                extensions = extensions
            )
        }
    }
}
