package com.bol.app

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Bol's one screen (step 1): the language pair, a big Start session / Stop button,
 * and a status line. Built in code with plain Android views, so the first build needs
 * no extra libraries.
 */
class MainActivity : Activity() {

    private val requestCode = 7
    private lateinit var status: TextView
    private lateinit var button: Button
    private val onSessionChange: (Boolean) -> Unit = { running -> render(running) }

    private val green = Color.parseColor("#176B4A")
    private val red = Color.parseColor("#BC3F37")
    private val ink = Color.parseColor("#17231F")
    private val quiet = Color.parseColor("#63736B")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dp = resources.displayMetrics.density
        fun px(v: Int) = (v * dp).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(px(24), px(56), px(24), px(24))
            setBackgroundColor(Color.parseColor("#F5F6F2"))
        }

        root.addView(TextView(this).apply {
            text = "bol."
            textSize = 34f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ink)
        })
        root.addView(TextView(this).apply {
            text = "Hindi  ↔  Telugu"
            textSize = 20f
            setTextColor(ink)
            setPadding(0, px(24), 0, px(4))
        })
        root.addView(TextView(this).apply {
            text = "Conversation mode: languages flip after each turn"
            textSize = 13f
            setTextColor(quiet)
            gravity = Gravity.CENTER
        })

        button = Button(this).apply {
            textSize = 18f
            setTextColor(Color.WHITE)
            isAllCaps = false
            setPadding(px(32), px(16), px(32), px(16))
            setOnClickListener { onButton() }
        }
        root.addView(button, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = px(40) })

        status = TextView(this).apply {
            textSize = 15f
            setTextColor(quiet)
            gravity = Gravity.CENTER
            setPadding(0, px(20), 0, 0)
        }
        root.addView(status)

        root.addView(TextView(this).apply {
            text = "Test build · step 1 of Milestone 1.\n" +
                "This build only starts and stops the session. It does not listen, translate or speak yet."
            textSize = 12f
            setTextColor(quiet)
            gravity = Gravity.CENTER
            setPadding(0, px(48), 0, 0)
        })

        setContentView(root)
    }

    override fun onStart() {
        super.onStart()
        SessionState.listen(onSessionChange)
    }

    override fun onStop() {
        SessionState.unlisten(onSessionChange)
        super.onStop()
    }

    private fun render(running: Boolean) {
        button.text = if (running) "■  Stop" else "●  Start session"
        button.background = GradientDrawable().apply {
            cornerRadius = 100f * resources.displayMetrics.density
            setColor(if (running) red else green)
        }
        status.text = if (running)
            "Session running. You can lock the screen.\nStop from here or from the notification."
        else
            "Ready. Tap Start session while Bol is open."
    }

    private fun onButton() {
        if (SessionState.running) {
            SessionService.stop(this)
            return
        }
        val missing = neededPermissions().filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) startSession() else requestPermissions(missing.toTypedArray(), requestCode)
    }

    private fun neededPermissions(): List<String> {
        val list = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) list += Manifest.permission.POST_NOTIFICATIONS
        return list
    }

    override fun onRequestPermissionsResult(code: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(code, permissions, results)
        if (code != requestCode) return
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            status.text = "Bol needs the microphone to hear the conversation.\n" +
                "Allow it in Settings → Apps → Bol → Permissions, then try again."
            return
        }
        startSession()
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            status.text = "Session running, but notifications are off, so the Stop button won't show " +
                "on the lock screen. Use the Stop button here, or allow notifications in Settings."
        }
    }

    private fun startSession() {
        SessionService.start(this)
        // If Android refused the session, the service reports "not running" and render() resets the button.
        status.postDelayed({
            if (!SessionState.running) status.text = "Android didn't allow the session to start. Try again with Bol open."
        }, 1500)
    }
}
