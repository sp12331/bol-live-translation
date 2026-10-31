package com.bol.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper

/**
 * The conversation session, running as a "microphone" foreground service so it keeps
 * going with the screen locked.
 *
 * Step 3: listens, shows what it heard, and translates each finished turn on the phone (ML Kit). A turn ends after 4 seconds of silence (or the
 * "Next speaker" button); then the language flips, like the website's conversation mode.
 * Speaking the translation aloud comes in step 4.
 */
class SessionService : Service() {

    companion object {
        const val ACTION_START = "com.bol.app.START"
        const val ACTION_STOP = "com.bol.app.STOP"
        const val ACTION_NEXT = "com.bol.app.NEXT"
        private const val CHANNEL_ID = "session"
        private const val NOTIFICATION_ID = 1
        private const val TURN_PAUSE_MS = 4000L

        /** The two languages of the conversation: speech tag, display name, translation code. */
        data class Lang(val tag: String, val name: String, val code: String)
        val LANGUAGES = listOf(Lang("hi-IN", "Hindi", "hi"), Lang("te-IN", "Telugu", "te"))

        fun start(context: Context) {
            context.startForegroundService(Intent(context, SessionService::class.java).setAction(ACTION_START))
        }

        fun stop(context: Context) = send(context, ACTION_STOP)
        fun nextSpeaker(context: Context) = send(context, ACTION_NEXT)

        private fun send(context: Context, action: String) {
            if (!SessionState.running) return
            context.startService(Intent(context, SessionService::class.java).setAction(action))
        }
    }

    private val main = Handler(Looper.getMainLooper())
    private var listener: Listener? = null
    private var speakerIndex = 0              // which of LANGUAGES is speaking now
    private var turnText = ""                  // phrases heard so far this turn
    private val endTurn = Runnable { finishTurn() }
    private var translator: BolTranslator? = null
    private var nextTurnId = 1L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { stopSession(); return START_NOT_STICKY }
            ACTION_NEXT -> { finishTurn(); return START_NOT_STICKY }
        }
        createChannel()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                startForeground(NOTIFICATION_ID, buildNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
            } else {
                startForeground(NOTIFICATION_ID, buildNotification())
            }
        } catch (e: Exception) {
            // Android refuses a microphone session if mic permission is missing or the app
            // isn't on screen. Don't crash: report it so the screen can explain.
            SessionState.update { it.copy(running = false, status = "Android didn't allow the session to start. Try again with Bol open.") }
            stopSelf()
            return START_NOT_STICKY
        }
        if (listener != null) return START_NOT_STICKY   // already running; startForeground above kept Android happy

        speakerIndex = 0
        turnText = ""
        SessionState.update { Snapshot(running = true, language = currentName(), status = listeningStatus()) }

        val l = Listener(this,
            onPartial = { partial -> showHeard(partial) },
            onPhrase = { phrase -> addPhrase(phrase) },
            onProblem = { message, fatal ->
                SessionState.update { it.copy(status = message) }
                if (fatal) stopSession()
            }
        )
        if (!l.available()) {
            SessionState.update { it.copy(status = "This phone has no speech recognition service. Install or update the Google app.") }
        }
        listener = l
        l.start(currentTag())

        // Translation models: downloaded once per language, then they work offline.
        val t = BolTranslator()
        translator = t
        t.prepare(LANGUAGES[0].code, LANGUAGES[1].code,
            onReady = { SessionState.update { it.copy(modelsReady = true) } },
            onError = { msg -> SessionState.update { it.copy(status = "Couldn't download translation models ($msg). Check internet; Bol will retry on the next turn.") } }
        )
        // Not sticky: if Android kills the session, it should not silently restart listening.
        return START_NOT_STICKY
    }

    // ---------- turns ----------

    private fun currentTag() = LANGUAGES[speakerIndex].tag
    private fun currentName() = LANGUAGES[speakerIndex].name
    private fun listeningStatus() = "Listening for ${currentName()}… a 4-second pause ends the turn."

    /** Words still being spoken: show them, and the 4-second pause starts over. */
    private fun showHeard(partial: String) {
        main.removeCallbacks(endTurn)
        // If this turn already has words, the pause clock restarts from now.
        if (turnText.isNotBlank()) main.postDelayed(endTurn, TURN_PAUSE_MS)
        SessionState.update { it.copy(current = join(turnText, partial)) }
    }

    /** A phrase is complete: add it to this turn and wait for the pause. */
    private fun addPhrase(phrase: String) {
        turnText = join(turnText, phrase)
        SessionState.update { it.copy(current = turnText, status = "Heard you. Turn ends after a 4-second pause (keep talking to add more).") }
        main.removeCallbacks(endTurn)
        main.postDelayed(endTurn, TURN_PAUSE_MS)
    }

    /** End the turn: save it to history, translate it, and flip to the other language. */
    private fun finishTurn() {
        main.removeCallbacks(endTurn)
        val finished = turnText
        val from = LANGUAGES[speakerIndex]
        val to = LANGUAGES[1 - speakerIndex]
        turnText = ""
        speakerIndex = 1 - speakerIndex

        val turn = if (finished.isBlank()) null else Turn(nextTurnId++, from.name, finished, to.name)
        SessionState.update {
            it.copy(
                language = currentName(),
                current = "",
                status = listeningStatus(),
                history = if (turn == null) it.history else (listOf(turn) + it.history).take(20)
            )
        }
        listener?.switchTo(currentTag())
        refreshNotification()

        if (turn != null) translateTurn(turn, from.code, to.code)
    }

    private fun translateTurn(turn: Turn, fromCode: String, toCode: String) {
        val t = translator ?: return
        t.translate(turn.text, fromCode, toCode,
            onResult = { result -> setTranslation(turn.id, result.ifBlank { "(no translation)" }) },
            onError = { msg -> setTranslation(turn.id, "⚠ Couldn't translate: $msg") }
        )
    }

    private fun setTranslation(id: Long, text: String) {
        SessionState.update { s ->
            s.copy(history = s.history.map { if (it.id == id) it.copy(translation = text) else it })
        }
    }

    private fun join(a: String, b: String) = listOf(a, b).filter { it.isNotBlank() }.joinToString(" ")

    // ---------- stopping ----------

    private fun stopSession() {
        main.removeCallbacks(endTurn)
        listener?.stop()
        listener = null
        translator?.close()
        translator = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        SessionState.update { it.copy(running = false, current = "", status = "Session stopped.") }
        stopSelf()
    }

    override fun onDestroy() {
        main.removeCallbacks(endTurn)
        listener?.stop()
        listener = null
        translator?.close()
        translator = null
        if (SessionState.running) SessionState.update { it.copy(running = false, current = "") }
        super.onDestroy()
    }

    // ---------- notification ----------

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Conversation session",
            NotificationManager.IMPORTANCE_LOW   // visible and persistent, but silent
        ).apply { description = "Shown while Bol is listening, with Stop and Next speaker buttons." }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun refreshNotification() {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), flags
        )
        val stop = PendingIntent.getService(this, 1, Intent(this, SessionService::class.java).setAction(ACTION_STOP), flags)
        val next = PendingIntent.getService(this, 2, Intent(this, SessionService::class.java).setAction(ACTION_NEXT), flags)

        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("Bol is listening · ${currentName()}")
            .setContentText("Hindi ↔ Telugu · Stop ends the session")
            .setContentIntent(openApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)   // buttons visible on the lock screen
            .addAction(Notification.Action.Builder(null, "Stop", stop).build())
            .addAction(Notification.Action.Builder(null, "Next speaker", next).build())
            .build()
    }
}
