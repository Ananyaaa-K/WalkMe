package com.example.ananya.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceAlertHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    var isEnabled = true

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                isReady = true
            }
        }
    }

    fun speak(message: String) {
        if (isReady && isEnabled) {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "safety_alert")
        }
    }

    fun alertLowSafety(score: Int) {
        when {
            score < 25 -> speak("Warning! You are in a high risk area. Please stay alert and consider changing your route.")
            score < 40 -> speak("Caution. You are entering a low safety area.")
            score < 55 -> speak("Heads up. Safety level is moderate in this area.")
        }
    }

    fun shutdown() {
        tts?.apply {
            stop()
            shutdown()
        }
        tts = null
        isReady = false
    }
}
