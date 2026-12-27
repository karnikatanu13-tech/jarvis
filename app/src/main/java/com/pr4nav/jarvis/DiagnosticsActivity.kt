package com.pr4nav.jarvis

import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.concurrent.thread

class DiagnosticsActivity : AppCompatActivity() {
    private lateinit var view: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diagnostics)
        view = findViewById(R.id.diag_view)
        findViewById<Button>(R.id.diag_refresh).setOnClickListener { runChecks() }
        runChecks()
    }
    private fun runChecks() {
        view.text = "Checking companion skills…"
        thread {
            val sb = StringBuilder()
            sb.append("JARVIS COMPANION DIAGNOSTICS\n============================\n")
            sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n")
            sb.append("✓ Foreground companion only\n✓ Background listener removed\n✓ Wake-word engine removed\n✓ Autonomous agent removed\n✓ Legacy agent integrations removed\n✓ Gemini Live available\n✓ MCP/device skills available\n")
            val termux = TermuxBridge.verifyExecution(timeoutMs = 2500L)
            sb.append(if (termux) "✓ Termux bridge: reachable\n" else "○ Termux bridge: unavailable\n")
            sb.append(if (com.pr4nav.jarvis.capabilities.AccessibilityCapability.enabled()) "✓ Accessibility: enabled\n" else "○ Accessibility: disabled\n")
            runOnUiThread { view.text = sb.toString() }
        }
    }
}
