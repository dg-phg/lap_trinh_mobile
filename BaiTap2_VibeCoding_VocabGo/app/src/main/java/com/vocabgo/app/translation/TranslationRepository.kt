package com.vocabgo.app.translation

/**
 * Giao diện độc lập cho dịch thuật và phân tích câu Trung - Việt.
 * Cho phép dễ dàng thay đổi giữa chế độ Demo Offline, Google Gemini API hoặc backend proxy.
 */
interface TranslationRepository {
    val providerName: String
    val isConfigured: Boolean

    suspend fun translateAndAnalyze(
        inputText: String,
        direction: TranslationDirection
    ): TranslationResult
}
