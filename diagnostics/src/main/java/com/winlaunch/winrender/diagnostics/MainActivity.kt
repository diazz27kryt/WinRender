package com.winlaunch.winrender.diagnostics

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.winlaunch.winrender.EglContextInfo\nimport com.winlaunch.winrender.GlCapabilities
import com.winlaunch.winrender.GlSmokeTest
import com.winlaunch.winrender.WinRender
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class MainActivity : Activity() {
    private lateinit var glView: GLSurfaceView
    private lateinit var reportView: TextView
    private var latestReport: String = "Ожидание создания OpenGL ES-контекста…"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 16)
            setBackgroundColor(Color.rgb(13, 17, 23))
        }

        val title = TextView(this).apply {
            text = "WinRender"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(title, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        val subtitle = TextView(this).apply {
            text = "Диагностика OpenGL ES для WinLaunch"
            textSize = 14f
            setTextColor(Color.LTGRAY)
        }
        root.addView(subtitle)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val retryButton = Button(this).apply {
            text = "Повторить"
            setOnClickListener {
                reportView.text = "Выполняется проверка…"
                glView.queueEvent { runDiagnostics() }
            }
        }
        actions.addView(retryButton, LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ))

        val shareButton = Button(this).apply {
            text = "Поделиться отчётом"
            setOnClickListener { shareReport() }
        }
        actions.addView(shareButton, LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ))
        root.addView(actions)

        reportView = TextView(this).apply {
            text = latestReport
            textSize = 12f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextColor(Color.rgb(220, 226, 232))
            setPadding(12, 12, 12, 12)
        }
        val scroll = ScrollView(this).apply {
            addView(reportView)
        }
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        glView = GLSurfaceView(this).apply {
            setEGLContextClientVersion(3)
            preserveEGLContextOnPause = true
            setRenderer(object : GLSurfaceView.Renderer {
                override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
                    runDiagnostics()
                }

                override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) = Unit
                override fun onDrawFrame(gl: GL10?) = Unit
            })
            renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
        }
        root.addView(glView, LinearLayout.LayoutParams(1, 1))
        setContentView(root)
    }

    private fun runDiagnostics() {
        val report = runCatching {
            val capabilities: GlCapabilities = WinRender.inspectCurrentContext()
            val smokeTest = GlSmokeTest.run()
            buildString {
                appendLine("WinRender ${WinRender.VERSION}")
                appendLine("================================")
                appendLine(capabilities.toReport())
                appendLine()
                append(smokeTest.toReport())
                appendLine()
                appendLine("Важно: это тест базового GLES-пайплайна, не тест Minecraft.")
            }
        }.getOrElse { failure ->
            "Проверка не завершилась.\n${failure.javaClass.simpleName}: ${failure.message ?: "нет подробностей"}"
        }

        latestReport = report
        runOnUiThread { reportView.text = report }
    }

    private fun shareReport() {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "WinRender GPU diagnostics")
            putExtra(Intent.EXTRA_TEXT, latestReport)
        }
        startActivity(Intent.createChooser(sendIntent, "Отправить отчёт"))
    }

    override fun onResume() {
        super.onResume()
        if (::glView.isInitialized) glView.onResume()
    }

    override fun onPause() {
        if (::glView.isInitialized) glView.onPause()
        super.onPause()
    }
}
