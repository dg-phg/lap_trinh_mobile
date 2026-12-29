package com.vocabgo.app.translation

import com.vocabgo.app.data.local.database.SampleData
import com.vocabgo.app.data.repository.VocabGoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Chế độ Từ điển & Phân tích Offline thông minh:
 * 1. Khớp câu mẫu chuẩn (kèm phân tích ngữ pháp đầy đủ).
 * 2. Tra cứu trực tiếp từ/câu ví dụ trong ~2.000 từ vựng Room (hỗ trợ cả tiếng Việt không dấu và Pinyin không dấu).
 * 3. Tách từ tự động (Maximum Forward Matching) cho mọi câu tiếng Trung tự do dựa trên kho từ vựng thật.
 * 4. Trung thực minh bạch: không bịa đặt nghĩa cho những từ không tồn tại trong cơ sở dữ liệu.
 */
class OfflineDemoTranslationRepository(
    private val vocabGoRepository: VocabGoRepository
) : TranslationRepository {

    override val providerName: String = "Từ điển Offline VocabGo"
    override val isConfigured: Boolean = true

    override suspend fun translateAndAnalyze(
        inputText: String,
        direction: TranslationDirection
    ): TranslationResult = withContext(Dispatchers.IO) {
        val query = inputText.trim()
        if (query.isEmpty()) {
            return@withContext TranslationResult.Error("Vui lòng nhập từ hoặc câu cần dịch.")
        }

        // Tự động nhận diện chiều nếu người dùng nhập chữ Hán nhưng đang để chiều Việt -> Trung (và ngược lại)
        val effectiveDirection = when {
            ChineseSentenceAnalyzer.containsChinese(query) -> TranslationDirection.ZH_TO_VI
            else -> direction
        }

        val normalizedQuery = normalize(query)
        val normalizedNoAccent = ChineseSentenceAnalyzer.stripAccents(normalizedQuery)

        // 1. Tìm trong kho câu mẫu chuẩn
        val matchedSample = SampleData.sampleSentences.firstOrNull { sample ->
            when (effectiveDirection) {
                TranslationDirection.ZH_TO_VI -> normalize(sample.chineseSentence) == normalizedQuery
                TranslationDirection.VI_TO_ZH ->
                    normalize(sample.vietnameseTranslation) == normalizedQuery ||
                        ChineseSentenceAnalyzer.stripAccents(normalize(sample.vietnameseTranslation)) == normalizedNoAccent
            }
        }
        if (matchedSample != null) {
            return@withContext TranslationResult.Success(
                analysis = matchedSample,
                providerLabel = "Offline (Kho câu mẫu chuẩn)"
            )
        }

        val allVocabs = vocabGoRepository.getAllVocabularies()
        val vocabByWord = allVocabs.associateBy { it.chineseWord }

        // 2. Tra cứu trực tiếp trong kho từ vựng & câu ví dụ
        val exactVocab = allVocabs.firstOrNull { v ->
            val vWordNorm = normalize(v.chineseWord)
            val vPinyinNoAccent = ChineseSentenceAnalyzer.stripAccents(v.pinyin).replace(" ", "")
            val vMeaningNorm = normalize(v.vietnameseMeaning)
            val vMeaningNoAccent = ChineseSentenceAnalyzer.stripAccents(vMeaningNorm)
            val vExZhNorm = normalize(v.exampleChinese)
            val vExViNoAccent = ChineseSentenceAnalyzer.stripAccents(normalize(v.exampleVietnamese))

            vWordNorm == normalizedQuery ||
                vExZhNorm == normalizedQuery ||
                vPinyinNoAccent == normalizedNoAccent.replace(" ", "") ||
                vMeaningNorm == normalizedQuery ||
                vMeaningNoAccent == normalizedNoAccent ||
                vExViNoAccent == normalizedNoAccent ||
                v.vietnameseMeaning.split(";", ",").any { part ->
                    ChineseSentenceAnalyzer.stripAccents(normalize(part)) == normalizedNoAccent
                }
        }

        if (exactVocab != null) {
            val isExampleMatch = normalize(exactVocab.exampleChinese) == normalizedQuery ||
                ChineseSentenceAnalyzer.stripAccents(normalize(exactVocab.exampleVietnamese)) == normalizedNoAccent

            val analysis = if (isExampleMatch) {
                val tokens = ChineseSentenceAnalyzer.segmentChinese(exactVocab.exampleChinese, vocabByWord)
                SentenceAnalysis(
                    chineseSentence = exactVocab.exampleChinese,
                    pinyin = exactVocab.examplePinyin,
                    vietnameseTranslation = exactVocab.exampleVietnamese,
                    words = tokens,
                    grammarExplanation = ChineseSentenceAnalyzer.detectGrammarNotes(exactVocab.exampleChinese),
                    similarExample = "Từ khóa chính: ${exactVocab.chineseWord} (${exactVocab.pinyin}) – ${exactVocab.vietnameseMeaning}"
                )
            } else {
                SentenceAnalysis(
                    chineseSentence = exactVocab.chineseWord,
                    pinyin = exactVocab.pinyin,
                    vietnameseTranslation = exactVocab.vietnameseMeaning,
                    words = listOf(
                        WordToken(
                            word = exactVocab.chineseWord,
                            pinyin = exactVocab.pinyin,
                            meaning = exactVocab.vietnameseMeaning,
                            wordType = exactVocab.wordType
                        )
                    ),
                    grammarExplanation = "Từ loại: ${exactVocab.wordType} • Cấp độ HSK ${exactVocab.hskLevel}.",
                    similarExample = if (exactVocab.exampleChinese.isNotBlank()) {
                        "${exactVocab.exampleChinese} (${exactVocab.examplePinyin} – ${exactVocab.exampleVietnamese})"
                    } else ""
                )
            }

            return@withContext TranslationResult.Success(
                analysis = analysis,
                providerLabel = "Offline (Từ điển VocabGo • HSK ${exactVocab.hskLevel})"
            )
        }

        // 3. Nếu người dùng nhập một câu / cụm từ tiếng Trung tự do -> Tách từ thông minh theo kho ~2.000 từ
        if (ChineseSentenceAnalyzer.containsChinese(query)) {
            val tokens = ChineseSentenceAnalyzer.segmentChinese(query, vocabByWord)
            val knownTokens = tokens.filter { it.pinyin.isNotBlank() }
            if (knownTokens.isNotEmpty()) {
                val pinyinFull = tokens.joinToString(" ") { it.pinyin.ifBlank { it.word } }
                val roughMeaning = tokens.joinToString(" ") { tok ->
                    if (tok.pinyin.isNotBlank()) {
                        tok.meaning.split(";", ",").first().trim()
                    } else {
                        "[${tok.word}]"
                    }
                }
                val unknownCount = tokens.size - knownTokens.size
                val notePrefix = if (unknownCount > 0) {
                    "Đã phân tích ${knownTokens.size}/${tokens.size} từ trong từ điển offline (còn $unknownCount ký tự chưa có trong kho). " +
                        "Chuyển sang chế độ 'Dịch nhanh (Online)' để dịch câu tự nhiên đầy đủ.\n"
                } else {
                    "Bản dịch tham khảo ghép theo từ điển offline. Chuyển sang 'Dịch nhanh (Online)' để xem bản dịch tự nhiên hơn.\n"
                }

                return@withContext TranslationResult.Success(
                    analysis = SentenceAnalysis(
                        chineseSentence = query,
                        pinyin = pinyinFull,
                        vietnameseTranslation = roughMeaning,
                        words = tokens,
                        grammarExplanation = notePrefix + ChineseSentenceAnalyzer.detectGrammarNotes(query),
                        similarExample = ""
                    ),
                    providerLabel = "Offline (Tách từ & Phân tích tự động)"
                )
            }
        }

        // 4. Nếu người dùng nhập tiếng Việt tự do -> Tìm các từ vựng liên quan nhất trong từ điển
        val viMatches = allVocabs.filter { v ->
            val mNoAccent = ChineseSentenceAnalyzer.stripAccents(v.vietnameseMeaning)
            val exNoAccent = ChineseSentenceAnalyzer.stripAccents(v.exampleVietnamese)
            mNoAccent.contains(normalizedNoAccent) ||
                normalizedNoAccent.contains(mNoAccent.split(";", ",").first().trim()).and(mNoAccent.length >= 2) ||
                exNoAccent.contains(normalizedNoAccent)
        }.sortedByDescending { v ->
            val firstMeaning = ChineseSentenceAnalyzer.stripAccents(v.vietnameseMeaning.split(";", ",").first().trim())
            if (normalizedNoAccent.contains(firstMeaning)) firstMeaning.length else 0
        }.take(6)

        if (viMatches.isNotEmpty()) {
            val best = viMatches.first()
            return@withContext TranslationResult.Success(
                analysis = SentenceAnalysis(
                    chineseSentence = best.chineseWord,
                    pinyin = best.pinyin,
                    vietnameseTranslation = best.vietnameseMeaning,
                    words = viMatches.map {
                        WordToken(it.chineseWord, it.pinyin, it.vietnameseMeaning, it.wordType)
                    },
                    grammarExplanation = "Tìm thấy ${viMatches.size} từ tiếng Trung phù hợp nhất trong từ điển offline. " +
                        "Để dịch trọn vẹn câu dài tiếng Việt tự nhiên, hãy dùng chế độ 'Dịch nhanh (Online)'.",
                    similarExample = if (best.exampleChinese.isNotBlank()) {
                        "${best.exampleChinese} (${best.examplePinyin} – ${best.exampleVietnamese})"
                    } else ""
                ),
                providerLabel = "Offline (Tra cứu từ điển VocabGo)"
            )
        }

        TranslationResult.NotFoundOffline(
            "Không tìm thấy từ/câu phù hợp trong từ điển offline. " +
                "Hãy chuyển sang chế độ 'Dịch nhanh (Online)' (khi có mạng) hoặc thử nhập từ tiếng Trung / chọn câu mẫu gợi ý."
        )
    }

    private fun normalize(text: String): String {
        return text
            .lowercase()
            .replace(Regex("[\\s.,!?。，！？、；;:\"'()（）]"), "")
    }
}
