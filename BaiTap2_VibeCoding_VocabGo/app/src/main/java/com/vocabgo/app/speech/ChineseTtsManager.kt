package com.vocabgo.app.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class TtsUiState(
    val isReady: Boolean = false,
    val isChineseSupported: Boolean = false,
    val isSpeaking: Boolean = false,
    val statusMessage: String? = null
)

class ChineseTtsManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    @Volatile
    var soundEnabled: Boolean = true

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts
                    if (engine == null) {
                        _state.value = TtsUiState(
                            isReady = false,
                            isChineseSupported = false,
                            statusMessage = "Không thể khởi tạo bộ đọc giọng nói."
                        )
                        return@TextToSpeech
                    }
                    val zhResult = engine.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    val supported = zhResult != TextToSpeech.LANG_MISSING_DATA &&
                        zhResult != TextToSpeech.LANG_NOT_SUPPORTED

                    if (!supported) {
                        // Thử fallback sang Locale.CHINESE trước khi báo thiếu dữ liệu giọng nói
                        val fallback = engine.setLanguage(Locale.CHINESE)
                        val fallbackOk = fallback != TextToSpeech.LANG_MISSING_DATA &&
                            fallback != TextToSpeech.LANG_NOT_SUPPORTED
                        engine.setSpeechRate(0.92f)
                        attachListener(engine)
                        _state.value = TtsUiState(
                            isReady = true,
                            isChineseSupported = fallbackOk,
                            statusMessage = if (fallbackOk) null else
                                "Thiết bị chưa cài dữ liệu giọng nói tiếng Trung (Mandarin). Vào Cài đặt > Chuyển văn bản thành giọng nói để tải gói zh-CN."
                        )
                    } else {
                        engine.setSpeechRate(0.92f)
                        attachListener(engine)
                        _state.value = TtsUiState(
                            isReady = true,
                            isChineseSupported = true,
                            statusMessage = null
                        )
                    }
                } else {
                    _state.value = TtsUiState(
                        isReady = false,
                        isChineseSupported = false,
                        statusMessage = "TextToSpeech không khả dụng trên thiết bị này."
                    )
                }
            }
        } catch (_: Exception) {
            _state.value = TtsUiState(
                isReady = false,
                isChineseSupported = false,
                statusMessage = "Không thể khởi chạy TextToSpeech trên thiết bị này."
            )
        }
    }

    private fun attachListener(engine: TextToSpeech) {
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = true)
            }

            override fun onDone(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = false)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = false)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _state.value = _state.value.copy(isSpeaking = false)
            }
        })
    }

    fun speak(text: String): String? {
        if (!soundEnabled) {
            return "Âm thanh đang tắt trong Cài đặt."
        }
        val clean = text.trim()
        if (clean.isEmpty()) return null
        val engine = tts
        val current = _state.value
        if (engine == null || !current.isReady) {
            return current.statusMessage ?: "Bộ phát âm chưa sẵn sàng."
        }
        if (!current.isChineseSupported) {
            return current.statusMessage ?: "Thiết bị chưa cài giọng đọc tiếng Trung (zh-CN)."
        }
        return try {
            engine.stop()
            val utteranceId = UUID.randomUUID().toString()
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            _state.value = _state.value.copy(isSpeaking = true)
            null
        } catch (_: Exception) {
            _state.value = _state.value.copy(isSpeaking = false)
            "Không thể phát âm lúc này."
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(isSpeaking = false)
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        _state.value = TtsUiState()
    }
}
