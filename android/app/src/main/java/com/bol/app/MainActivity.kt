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
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Bol's one screen: the language pair, Start session / Stop, what is being heard right now,
 * a "Next speaker" button, and the earlier turns. Built in code with plain Android views.
 */
class MainActivity : Activity() {

    private val requestCode = 7
    private lateinit var listeningFor: TextView
    private lateinit var heard: TextView
    private lateinit var status: TextView
    private lateinit var button: Button
    private lateinit var nextButton: Button
    private lateinit var history: TextView
    private lateinit var translated: TextView
    private lateinit var translatedLabel: TextView
    private val onChange: (Snapshot) -> Unit = { render(it) }

    private val green = Color.parseColor("#176B4A")
    private val red = Color.parseColor("#BC3F37")
    private val ink = Color.parseColor("#17231F")
    private val quiet = Color.parseColor("#63736B")
    private var dp = 1f

    private fun px(v: Int) = (v * dp).toInt()

    private fun pill(color: Int) = GradientDrawable().apply {
        cornerRadius = px(100).toFloat()
        setColor(color)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dp = resources.displayMetrics.density

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(px(24), px(48), px(24), px(32))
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
            setPadding(0, px(16), 0, px(2))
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
            setPadding(px(32), px(14), px(32), px(14))
            setOnClickListener { onButton() }
        }
        root.addView(button, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = px(28) })

        listeningFor = TextView(this).apply {
            textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(green)
            gravity = Gravity.CENTER
            setPadding(0, px(20), 0, 0)
        }
        root.addView(listeningFor)

        heard = TextView(this).apply {
            textSize = 22f
            setTextColor(ink)
            gravity = Gravity.CENTER
            minHeight = px(96)
            setPadding(px(16), px(16), px(16), px(16))
            background = GradientDrawable().apply {
                cornerRadius = px(16).toFloat()
                setColor(Color.WHITE)
                setStroke(px(1), Color.parseColor("#E4E9E3"))
            }
        }
        root.addView(heard, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = px(10) })

        translatedLabel = TextView(this).apply {
            textSize = 13f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(quiet)
            gravity = Gravity.CENTER
            setPadding(0, px(18), 0, 0)
        }
        root.addView(translatedLabel)

        translated = TextView(this).apply {
            textSize = 22f
            setTextColor(ink)
            gravity = Gravity.CENTER
            setPadding(px(16), px(16), px(16), px(16))
            background = GradientDrawable().apply {
                cornerRadius = px(16).toFloat()
                setColor(Color.parseColor("#E8F0E9"))
            }
        }
        root.addView(translated, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = px(8) })

        nextButton = Button(this).apply {
            text = "Next speaker  ⇄"
            textSize = 15f
            setTextColor(green)
            isAllCaps = false
            background = pill(Color.parseColor("#E8F0E9"))
            setPadding(px(24), px(10), px(24), px(10))
            setOnClickListener { SessionService.nextSpeaker(this@MainActivity) }
        }
        root.addView(nextButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = px(12) })

        status = TextView(this).apply {
            textSize = 13f
            setTextColor(quiet)
            gravity = Gravity.CENTER
            setPadding(0, px(14), 0, 0)
        }
        root.addView(status)

        history = TextView(this).apply {
            textSize = 15f
            setTextColor(ink)
            setPadding(0, px(24), 0, 0)
            setLineSpacing(px(4).toFloat(), 1f)
        }
        root.addView(history, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        root.addView(TextView(this).apply {
            text = "Test build · step 3 of Milestone 1: listening + translation.\n" +
                "It shows the translation but does not speak it yet.\n" +
                "Listening uses Google's speech service (your voice is sent to Google). " +
                "Translation runs on this phone (ML Kit); the first time it downloads the Hindi and Telugu models."
            textSize = 12f
            setTextColor(quiet)
            gravity = Gravity.CENTER
            setPadding(0, px(32), 0, 0)
        })

        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#F5F6F2"))
            addView(root)
        })
    }

    override fun onStart() {
        super.onStart()
        SessionState.listen(onChange)
    }

    override fun onStop() {
        SessionState.unlisten(onChange)
        super.onStop()
    }

    private fun render(s: Snapshot) {
        button.text = if (s.running) "■  Stop" else "●  Start session"
        button.background = pill(if (s.running) red else green)

        listeningFor.visibility = if (s.running) View.VISIBLE else View.GONE
        listeningFor.text = "🎙  Listening for ${s.language}"
        nextButton.visibility = if (s.running) View.VISIBLE else View.GONE

        heard.text = when {
            s.current.isNotBlank() -> s.current
            s.running -> "Speak in ${s.language}…"
            else -> "What Bol hears will appear here."
        }
        heard.setTextColor(if (s.current.isNotBlank()) ink else quiet)

        status.text = when {
            s.status.isNotBlank() -> s.status
            s.running -> ""
            else -> "Ready. Tap Start session while Bol is open."
        }

        val latest = s.history.firstOrNull()
        translatedLabel.visibility = if (latest != null) View.VISIBLE else View.GONE
        translated.visibility = if (latest != null) View.VISIBLE else View.GONE
        if (latest != null) {
            translatedLabel.text = "LAST TURN IN ${latest.targetLanguage.uppercase()}"
            translated.text = latest.translation ?: "Translating…"
            translated.setTextColor(if (latest.translation == null) quiet else ink)
        }

        if (s.running && !s.modelsReady) {
            status.text = "⬇ Preparing Hindi and Telugu translation (first time only, needs internet)…\n" + status.text
        }

        history.text = if (s.history.isEmpty()) "" else
            "EARLIER\n" + s.history.joinToString("\n\n") {
                "${it.language}:  ${it.text}\n→ ${it.targetLanguage}:  ${it.translation ?: "translating…"}"
            }
    }

    private fun onButton() {
        if (SessionState.running) {
            SessionService.stop(this)
            return
        }
        val missing = neededPermissions().filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) SessionService.start(this) else requestPermissions(missing.toTypedArray(), requestCode)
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
        SessionService.start(this)
    }
}
