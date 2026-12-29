package com.vocabgo.app.translation

enum class TranslationDirection(
    val sourceCode: String,
    val targetCode: String,
    val sourceLabel: String,
    val targetLabel: String
) {
    ZH_TO_VI("ZH", "VI", "Tiếng Trung", "Tiếng Việt"),
    VI_TO_ZH("VI", "ZH", "Tiếng Việt", "Tiếng Trung");

    fun toggle(): TranslationDirection = when (this) {
        ZH_TO_VI -> VI_TO_ZH
        VI_TO_ZH -> ZH_TO_VI
    }
}

enum class TranslationMode(val displayName: String) {
    SMART_ONLINE("Dịch nhanh (Online + Từ điển)"),
    OFFLINE_DEMO("Từ điển Offline"),
    GEMINI_AI("Google Gemini AI")
}

data class WordToken(
    val word: String,
    val pinyin: String,
    val meaning: String,
    val wordType: String = ""
)

data class SentenceAnalysis(
    val chineseSentence: String,
    val pinyin: String,
    val vietnameseTranslation: String,
    val words: List<WordToken>,
    val grammarExplanation: String,
    val similarExample: String = ""
)

sealed class TranslationResult {
    data class Success(
        val analysis: SentenceAnalysis,
        val providerLabel: String
    ) : TranslationResult()

    data class NotConfigured(val message: String) : TranslationResult()
    data class NotFoundOffline(val message: String) : TranslationResult()
    data class Error(val message: String) : TranslationResult()
}
