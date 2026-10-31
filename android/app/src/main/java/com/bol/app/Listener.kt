package com.bol.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

/**
 * Hears one phrase at a time with Android's built-in speech recognizer, then starts
 * listening again — the same "one phrase, restart" pattern the website uses on Android.
 * Must be used from the main thread (Android's rule for SpeechRecognizer).
 */
class Listener(
    private val context: Context,
    private val onPartial: (String) -> Unit,
    private val onPhrase: (String) -> Unit,
    private val onProblem: (message: String, fatal: Boolean) -> Unit
) {
    private val main = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var active = false
    private var languageTag = "hi-IN"

    fun available(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun start(tag: String) {
        languageTag = tag
        active = true
        listenSoon(0)
    }

    /** Switch language for the next phrase (used when the conversation flips). */
    fun switchTo(tag: String) {
        languageTag = tag
        if (active) {
            recognizer?.cancel()
            listenSoon(150)
        }
    }

    fun stop() {
        active = false
        main.removeCallbacksAndMessages(null)
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
    }

    private fun listenSoon(delayMs: Long) {
        main.removeCallbacksAndMessages(null)
        main.postDelayed({ listenNow() }, delayMs)
    }

    private fun listenNow() {
        if (!active) return
        val r = recognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also {
            it.setRecognitionListener(callbacks)
            recognizer = it
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        }
        try {
            r.startListening(intent)
        } catch (e: Exception) {
            restartFresh(500)
        }
    }

    /** Throw the recognizer away and make a new one (fixes the "busy" state some phones get stuck in). */
    private fun restartFresh(delayMs: Long) {
        recognizer?.destroy()
        recognizer = null
        listenSoon(delayMs)
    }

    private fun best(bundle: Bundle?): String =
        bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim().orEmpty()

    private val callbacks = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onPartialResults(partialResults: Bundle?) {
            val text = best(partialResults)
            if (text.isNotEmpty()) onPartial(text)
        }

        override fun onResults(results: Bundle?) {
            val text = best(results)
            if (text.isNotEmpty()) onPhrase(text)
            if (active) listenSoon(100)   // ready for the next phrase
        }

        override fun onError(error: Int) {
            if (!active) return
            when (error) {
                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> listenSoon(100)          // silence: just listen again

                SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                SpeechRecognizer.ERROR_CLIENT -> restartFresh(400)

                SpeechRecognizer.ERROR_NETWORK,
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
                SpeechRecognizer.ERROR_SERVER -> {
                    onProblem("Listening needs internet. Retrying…", false)
                    restartFresh(2000)
                }

                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                    onProblem("Bol doesn't have microphone permission.", true)
                }

                12, 13 -> {   // language not supported / language pack unavailable (Android 12+)
                    onProblem("This phone can't recognise this language yet. " +
                        "Check Settings → Google → Voice → Offline speech / languages.", false)
                    restartFresh(3000)
                }

                else -> {
                    onProblem("Listening hiccup (code $error). Retrying…", false)
                    restartFresh(1000)
                }
            }
        }
    }
}
