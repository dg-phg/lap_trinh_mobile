package com.vocabgo.app.translation

import com.vocabgo.app.data.repository.VocabGoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Chế độ Dịch nhanh trực tuyến + Phân tích từ điển thông minh:
 * - Dịch tự nhiên mọi từ, cụm từ hoặc câu dài hai chiều Trung <-> Việt (không cần API key).
 * - Lấy Pinyin chuẩn và kết hợp ChineseSentenceAnalyzer (~2.000 từ Room) để phân tích từng từ & cấu trúc ngữ pháp.
 * - Nếu mất mạng hoặc lỗi kết nối, tự động fallback sang OfflineDemoTranslationRepository để không gián đoạn việc học.
 */
class SmartOnlineTranslationRepository(
    private val vocabGoRepository: VocabGoRepository,
    private val offlineFallback: OfflineDemoTranslationRepository
) : TranslationRepository {

    override val providerName: String = "Dịch nhanh (Online + Từ điển)"
    override val isConfigured: Boolean = true

    override suspend fun translateAndAnalyze(
        inputText: String,
        direction: TranslationDirection
    ): TranslationResult = withContext(Dispatchers.IO) {
        val text = inputText.trim()
        if (text.isEmpty()) {
            return@withContext TranslationResult.Error("Vui lòng nhập từ hoặc câu cần dịch.")
        }

        // Nếu người dùng nhập chữ Hán khi đang chọn Việt -> Trung (hoặc ngược lại), vẫn tự động xử lý linh hoạt
        val isInputChinese = ChineseSentenceAnalyzer.containsChinese(text)
        val effectiveDir = when {
            isInputChinese -> TranslationDirection.ZH_TO_VI
            direction == TranslationDirection.ZH_TO_VI && !isInputChinese -> TranslationDirection.VI_TO_ZH
            else -> direction
        }

        val sl = if (effectiveDir == TranslationDirection.ZH_TO_VI) "zh-CN" else "vi"
        val tl = if (effectiveDir == TranslationDirection.ZH_TO_VI) "vi" else "zh-CN"

        try {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val endpoint = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=$sl&tl=$tl&dt=t&dt=rm&q=$encoded"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 12_000
                setRequestProperty("User-Agent", "Mozilla/5.0")
            }

            val code = conn.responseCode
            val body = if (code in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            } else {
                ""
            }
            conn.disconnect()

            if (code !in 200..299 || body.isBlank()) {
                return@withContext fallbackToOffline(text, effectiveDir)
            }

            val root = JSONArray(body)
            val sentencesArr = root.optJSONArray(0) ?: return@withContext fallbackToOffline(text, effectiveDir)

            val translatedBuilder = StringBuilder()
            var pinyinFromService = ""
            for (i in 0 until sentencesArr.length()) {
                val seg = sentencesArr.optJSONArray(i) ?: continue
                val segTranslated = seg.optString(0, "")
                if (segTranslated.isNotEmpty() && segTranslated != "null") {
                    translatedBuilder.append(segTranslated)
                }
                // Phần phiên âm (dt=rm) thường nằm ở phần tử cuối (index 2 cho target, index 3 cho source)
                val rmTarget = seg.optString(2, "")
                val rmSource = seg.optString(3, "")
                if (effectiveDir == TranslationDirection.VI_TO_ZH && rmTarget.isNotBlank() && rmTarget != "null") {
                    pinyinFromService = rmTarget
                } else if (effectiveDir == TranslationDirection.ZH_TO_VI && rmSource.isNotBlank() && rmSource != "null") {
                    pinyinFromService = rmSource
                }
            }

            val translatedText = translatedBuilder.toString().trim()
            if (translatedText.isEmpty()) {
                return@withContext fallbackToOffline(text, effectiveDir)
            }

            val chineseSentence = if (effectiveDir == TranslationDirection.ZH_TO_VI) text else translatedText
            val vietnameseTranslation = if (effectiveDir == TranslationDirection.ZH_TO_VI) translatedText else text

            val allVocabs = vocabGoRepository.getAllVocabularies()
            val vocabMap = allVocabs.associateBy { it.chineseWord }
            val tokens = ChineseSentenceAnalyzer.segmentChinese(chineseSentence, vocabMap)

            val finalPinyin = pinyinFromService.ifBlank {
                tokens.joinToString(" ") { it.pinyin.ifBlank { it.word } }
            }

            val grammarNote = ChineseSentenceAnalyzer.detectGrammarNotes(chineseSentence)
            val matchedSampleExample = allVocabs.firstOrNull {
                it.exampleChinese.isNotBlank() && chineseSentence.contains(it.chineseWord) && it.chineseWord.length >= 2
            }?.let { "${it.exampleChinese} (${it.examplePinyin} – ${it.exampleVietnamese})" } ?: ""

            TranslationResult.Success(
                analysis = SentenceAnalysis(
                    chineseSentence = chineseSentence,
                    pinyin = finalPinyin,
                    vietnameseTranslation = vietnameseTranslation,
                    words = tokens,
                    grammarExplanation = grammarNote,
                    similarExample = matchedSampleExample
                ),
                providerLabel = "Dịch trực tuyến + Phân tích từ điển VocabGo"
            )
        } catch (_: Exception) {
            fallbackToOffline(text, effectiveDir)
        }
    }

    private suspend fun fallbackToOffline(
        text: String,
        direction: TranslationDirection
    ): TranslationResult {
        return when (val off = offlineFallback.translateAndAnalyze(text, direction)) {
            is TranslationResult.Success -> off.copy(
                providerLabel = "${off.providerLabel} (Tự động Offline)"
            )
            else -> off
        }
    }
}
