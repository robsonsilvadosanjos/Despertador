package com.example

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class SpeechHelper(
    context: Context,
    private val forAlarm: Boolean = false,
    private val onStart: (() -> Unit)? = null,
    private val onDone: (() -> Unit)? = null,
    private val onError: (() -> Unit)? = null
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var isShutdown = false
    private var pendingText: String? = null
    private var utteranceCounter = 0

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (isShutdown) return@TextToSpeech
                if (status == TextToSpeech.SUCCESS) {
                    configureEngine()
                    isReady = true
                    val queued = pendingText
                    pendingText = null
                    if (!queued.isNullOrBlank()) {
                        speakInternal(queued)
                    }
                } else {
                    mainHandler.post { onError?.invoke() }
                }
            }
        } catch (_: Exception) {
            mainHandler.post { onError?.invoke() }
        }
    }

    private fun configureEngine() {
        val engine = tts ?: return
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(if (forAlarm) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        engine.setAudioAttributes(audioAttributes)

        val ptBr = Locale.forLanguageTag("pt-BR")
        val langResult = engine.setLanguage(ptBr)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            val pt = Locale.forLanguageTag("pt")
            val ptResult = engine.setLanguage(pt)
            if (ptResult == TextToSpeech.LANG_MISSING_DATA || ptResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.getDefault()
            }
        }

        // Prefer a female Portuguese voice when available on the device
        try {
            val ptVoices = engine.voices.orEmpty().filter {
                it.locale.language.equals("pt", ignoreCase = true)
            }
            val femaleKeywords = listOf("female", "fem", "luciana", "maria", "afs", "sfb", "ptd", "pte")
            val preferredVoice = ptVoices.firstOrNull { voice ->
                val lowerName = voice.name.lowercase(Locale.ROOT)
                voice.locale.country.equals("BR", ignoreCase = true) &&
                    femaleKeywords.any { lowerName.contains(it) }
            } ?: ptVoices.firstOrNull { voice ->
                val lowerName = voice.name.lowercase(Locale.ROOT)
                femaleKeywords.any { lowerName.contains(it) }
            } ?: ptVoices.firstOrNull { voice ->
                voice.locale.country.equals("BR", ignoreCase = true) && !voice.isNetworkConnectionRequired
            }
            if (preferredVoice != null) {
                engine.voice = preferredVoice
            }
        } catch (_: Exception) {
        }

        engine.setSpeechRate(0.95f)
        engine.setPitch(1.06f)

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (!isShutdown) {
                    mainHandler.post { onStart?.invoke() }
                }
            }

            override fun onDone(utteranceId: String?) {
                if (!isShutdown) {
                    mainHandler.post { onDone?.invoke() }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (!isShutdown) {
                    mainHandler.post { onError?.invoke() }
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                if (!isShutdown) {
                    mainHandler.post { onError?.invoke() }
                }
            }
        })
    }

    fun speak(text: String) {
        if (isShutdown) return
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return
        if (!isReady) {
            pendingText = cleanText
            return
        }
        speakInternal(cleanText)
    }

    private fun speakInternal(text: String) {
        val engine = tts ?: return
        try {
            val id = "wake_speech_${++utteranceCounter}"
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
        } catch (_: Exception) {
            mainHandler.post { onError?.invoke() }
        }
    }

    fun stop() {
        pendingText = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        if (isShutdown) return
        isShutdown = true
        isReady = false
        pendingText = null
        mainHandler.removeCallbacksAndMessages(null)
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        } finally {
            tts = null
        }
    }
}
