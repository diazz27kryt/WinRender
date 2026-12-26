package com.winlaunch.winrender

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GlVersionTest {
    @Test
    fun parsesOpenGlesVersionWithVendorSuffix() {
        val version = GlVersion.parse("OpenGL ES 3.2 v1.r42p0-00xyz")

        assertEquals(3, version?.major)
        assertEquals(2, version?.minor)
        assertTrue(version?.isOpenGles == true)
        assertTrue(version?.isAtLeast(3, 1) == true)
        assertTrue(version?.isAtLeast(3, 2) == true)
        assertFalse(version?.isAtLeast(3, 3) == true)
    }

    @Test
    fun parsesDesktopOpenGlVersion() {
        val version = GlVersion.parse("4.6.0 NVIDIA 555.12")

        assertEquals(4, version?.major)
        assertEquals(6, version?.minor)
        assertFalse(version?.isOpenGles == true)
    }

    @Test
    fun desktopOpenGlVersionDoesNotCountAsOpenGles() {
        val version = GlVersion.parse("4.6.0 NVIDIA 555.12")
        assertFalse(version?.isOpenGles == true)
    }

    @Test
    fun rejectsUnknownVersion() {
        assertNull(GlVersion.parse("Unknown renderer"))
        assertNull(GlVersion.parse(null))
    }
}
