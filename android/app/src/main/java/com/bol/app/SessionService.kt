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
import android.os.IBinder

/**
 * The conversation session, running as a "microphone" foreground service.
 *
 * Step 1: it only proves the session can start from the app, stay alive with the screen
 * locked, and be stopped from the notification. Listening, translating and speaking are
 * added in the next steps, inside this same service.
 */
class SessionService : Service() {

    companion object {
        const val ACTION_START = "com.bol.app.START"
        const val ACTION_STOP = "com.bol.app.STOP"
        private const val CHANNEL_ID = "session"
        private const val NOTIFICATION_ID = 1

        fun start(context: Context) {
            val intent = Intent(context, SessionService::class.java).setAction(ACTION_START)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.startService(Intent(context, SessionService::class.java).setAction(ACTION_STOP))
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSession()
            return START_NOT_STICKY
        }

        createChannel()
        val notification = buildNotification()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            // Android refuses a microphone session if mic permission is missing or the app
            // isn't on screen. Don't crash: report "not running" so the screen can explain.
            SessionState.set(false)
            stopSelf()
            return START_NOT_STICKY
        }

        SessionState.set(true)
        // Not sticky: if Android kills the session, it should not silently restart listening.
        return START_NOT_STICKY
    }

    private fun stopSession() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        SessionState.set(false)
        stopSelf()
    }

    override fun onDestroy() {
        SessionState.set(false)
        super.onDestroy()
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Conversation session",
            NotificationManager.IMPORTANCE_LOW   // visible and persistent, but silent
        ).apply { description = "Shown while Bol is listening, with a Stop button." }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val immutable = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

        val openApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            immutable
        )
        val stop = PendingIntent.getService(
            this, 1,
            Intent(this, SessionService::class.java).setAction(ACTION_STOP),
            immutable
        )
        val stopAction = Notification.Action.Builder(
            null, "Stop", stop
        ).build()

        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("Bol is listening")
            .setContentText("Hindi ↔ Telugu · tap Stop to end the session")
            .setContentIntent(openApp)
            .setOngoing(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)   // Stop visible on the lock screen
            .addAction(stopAction)
            .build()
    }
}
