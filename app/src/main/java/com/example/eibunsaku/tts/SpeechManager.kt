package com.example.eibunsaku.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Thin wrapper over Android's TextToSpeech for reading model answers aloud (spec 7).
 * Works offline; no WebView involved.
 */
class SpeechManager(context: Context) {

    private var tts: TextToSpeech? = null
    private var initialized = false
    private var englishAvailable = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.US)
                englishAvailable = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                initialized = true
            }
        }
    }

    /** True once the engine is ready and a US English voice is available. */
    val isReady: Boolean get() = initialized && englishAvailable

    fun speak(text: String, rate: Float = 1.0f, onComplete: () -> Unit = {}) {
        val engine = tts
        if (!isReady || engine == null || text.isBlank()) {
            onComplete()
            return
        }
        engine.setSpeechRate(rate)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) = onComplete()
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = onComplete()
        })
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utt_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
