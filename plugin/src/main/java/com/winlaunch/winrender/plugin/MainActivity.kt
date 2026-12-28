package com.winlaunch.winrender.plugin

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content = TextView(this).apply {
            text = """
                WinRender 0.5.0-dev

                Renderer plugin for WinLaunch V2.

                Backend: MobileGlues 2.0.1
                Architecture: ARM64
                Target: OpenGL ES 3.x

                Open WinLaunch and select WinRender in the renderer list.

                This is an early compatibility build. Minecraft version support
                and performance still need real-device testing.
            """.trimIndent()
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(28, 32, 28, 32)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.rgb(15, 20, 28))
        }
        setContentView(content)
    }
}
