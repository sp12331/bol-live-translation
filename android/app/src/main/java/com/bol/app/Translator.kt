package com.bol.app

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

/**
 * Translates on the phone with Google ML Kit. The first time, Android downloads a small
 * translation model per language (Hindi, Telugu); after that it works without internet.
 *
 * Kept behind this one class so a cloud translator can replace it later without touching
 * the rest of the app.
 */
class BolTranslator {
    private val clients = mutableMapOf<String, Translator>()

    private fun client(from: String, to: String): Translator =
        clients.getOrPut("$from>$to") {
            Translation.getClient(
                TranslatorOptions.Builder().setSourceLanguage(from).setTargetLanguage(to).build()
            )
        }

    /** Make sure the models for both directions are on the phone. */
    fun prepare(a: String, b: String, onReady: () -> Unit, onError: (String) -> Unit) {
        val conditions = DownloadConditions.Builder().build()   // allow mobile data, not just Wi-Fi
        client(a, b).downloadModelIfNeeded(conditions)
            .continueWithTask { task ->
                if (!task.isSuccessful) throw task.exception ?: Exception("download failed")
                client(b, a).downloadModelIfNeeded(conditions)
            }
            .addOnSuccessListener { onReady() }
            .addOnFailureListener { e -> onError(e.message ?: "download failed") }
    }

    fun translate(text: String, from: String, to: String, onResult: (String) -> Unit, onError: (String) -> Unit) {
        val c = client(from, to)
        c.downloadModelIfNeeded(DownloadConditions.Builder().build())
            .continueWithTask { task ->
                if (!task.isSuccessful) throw task.exception ?: Exception("model not ready")
                c.translate(text)
            }
            .addOnSuccessListener { result -> onResult(result.trim()) }
            .addOnFailureListener { e -> onError(e.message ?: "translation failed") }
    }

    fun close() {
        clients.values.forEach { it.close() }
        clients.clear()
    }
}
