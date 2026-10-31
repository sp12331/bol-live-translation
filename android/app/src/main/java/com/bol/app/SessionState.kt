package com.bol.app

import android.os.Handler
import android.os.Looper

/**
 * One shared answer to "is a Bol session running right now?".
 * The background service changes it; the screen listens so its button always matches,
 * even when the session was stopped from the notification.
 */
object SessionState {
    private val main = Handler(Looper.getMainLooper())
    private val listeners = mutableSetOf<(Boolean) -> Unit>()

    @Volatile
    var running: Boolean = false
        private set

    fun set(value: Boolean) {
        running = value
        main.post { listeners.toList().forEach { it(value) } }
    }

    fun listen(listener: (Boolean) -> Unit) {
        listeners += listener
        listener(running)
    }

    fun unlisten(listener: (Boolean) -> Unit) {
        listeners -= listener
    }
}
