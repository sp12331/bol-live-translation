package com.bol.app

import android.os.Handler
import android.os.Looper

/**
 * One finished turn: who spoke (language name), what was heard, and its translation.
 * [translation] is null while it is still being translated.
 */
data class Turn(
    val id: Long,
    val language: String,
    val text: String,
    val targetLanguage: String,
    val translation: String? = null
)

/** Everything the screen needs to show about the current session. */
data class Snapshot(
    val running: Boolean = false,
    val language: String = "Hindi",   // the language Bol is listening for right now
    val status: String = "",
    val current: String = "",         // what has been heard so far in this turn
    val history: List<Turn> = emptyList(),   // newest first
    val modelsReady: Boolean = false
)

/**
 * The single shared picture of the session. The background service updates it;
 * the screen listens, so it always matches — even when Stop was tapped on the notification.
 */
object SessionState {
    private val main = Handler(Looper.getMainLooper())
    private val listeners = mutableSetOf<(Snapshot) -> Unit>()

    @Volatile
    var snapshot = Snapshot()
        private set

    val running: Boolean get() = snapshot.running

    fun update(change: (Snapshot) -> Snapshot) {
        snapshot = change(snapshot)
        val s = snapshot
        main.post { listeners.toList().forEach { it(s) } }
    }

    fun listen(listener: (Snapshot) -> Unit) {
        listeners += listener
        listener(snapshot)
    }

    fun unlisten(listener: (Snapshot) -> Unit) {
        listeners -= listener
    }
}
