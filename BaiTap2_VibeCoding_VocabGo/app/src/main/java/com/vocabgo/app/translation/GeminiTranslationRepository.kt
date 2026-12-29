package com.vocabgo.app.translation

import com.vocabgo.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.UnknownHostException

/**
 * Triển khai TranslationRepository sử dụng Google Gemini API hoặc backend proxy cấu hình riêng.
 * - API key được đọc từ BuildConfig (nạp từ local.properties hoặc biến môi trường), KHÔNG ghi cứng trong mã nguồn.
 * - Nếu chưa cấu hình API key / Proxy URL, trả về TranslationResult.NotConfigured minh bạch.
 */
class GeminiTranslationRepository : TranslationRepository {

    override val providerName: String = "Google Gemini AI"

    private val apiKey: String get() = BuildConfig.GEMINI_API_KEY.trim()
    private val proxyUrl: String get() = BuildConfig.GEMINI_PROXY_URL.trim()

    override val isConfigured: Boolean
        get() = proxyUrl.isNotEmpty() || apiKey.isNotEmpty()

    override suspend fun translateAndAnalyze(
        inputText: String,
        direction: TranslationDirection
    ): TranslationResult = withContext(Dispatchers.IO) {
        val text = inputText.trim()
        if (text.isEmpty()) {
            return@withContext TranslationResult.Error("Vui lòng nhập nội dung cần dịch.")
        }

        if (!isConfigured) {
            return@withContext TranslationResult.NotConfigured(
                "Chưa cấu hình GEMINI_API_KEY hoặc GEMINI_PROXY_URL trong local.properties. " +
                    "Xem hướng dẫn trong README.md hoặc chuyển sang chế độ Demo Offline để trải nghiệm ngay."
            )
        }

        val endpoint = if (proxyUrl.isNotEmpty()) {
            proxyUrl
        } else {
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey"
        }

        val prompt = buildPrompt(text, direction)
        val payload = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.2)
                    put("responseMimeType", "application/json")
                }
            )
        }

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 25_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            } ?: ""

            if (code !in 200..299) {
                return@withContext TranslationResult.Error(
                    "Dịch vụ Gemini trả về lỗi HTTP $code. Vui lòng kiểm tra kết nối hoặc cấu hình API."
                )
            }

            val parsed = parseGeminiResponse(body)
            if (parsed != null) {
                TranslationResult.Success(
                    analysis = parsed,
                    providerLabel = if (proxyUrl.isNotEmpty()) "Gemini Proxy AI" else "Google Gemini AI"
                )
            } else {
                TranslationResult.Error("AI trả về dữ liệu không đúng định dạng phân tích. Vui lòng thử lại.")
            }
        } catch (_: UnknownHostException) {
            TranslationResult.Error("Không có kết nối Internet. Vui lòng kiểm tra mạng hoặc dùng chế độ Demo Offline.")
        } catch (e: Exception) {
            TranslationResult.Error("Lỗi khi kết nối dịch vụ AI: ${e.localizedMessage ?: "Không xác định"}")
        } finally {
            connection?.disconnect()
        }
    }

    private fun buildPrompt(text: String, direction: TranslationDirection): String {
        val dirDesc = when (direction) {
            TranslationDirection.ZH_TO_VI -> "tiếng Trung giản thể sang tiếng Việt tự nhiên"
            TranslationDirection.VI_TO_ZH -> "tiếng Việt sang tiếng Trung giản thể tự nhiên"
        }
        return """
            Bạn là giảng viên tiếng Trung cho người Việt. Hãy dịch câu sau từ $dirDesc và phân tích câu chính xác.
            Không bịa đặt ngữ pháp; nếu không đủ thông tin hãy ghi rõ.
            Trả về DUY NHẤT một JSON hợp lệ theo cấu trúc:
            {
              "chineseSentence": "câu tiếng Trung giản thể",
              "pinyin": "pinyin có dấu thanh đầy đủ",
              "vietnameseTranslation": "bản dịch tiếng Việt tự nhiên",
              "words": [
                {"word": "từ chữ Hán", "pinyin": "pinyin", "meaning": "nghĩa tiếng Việt", "wordType": "từ loại"}
              ],
              "grammarExplanation": "giải thích cấu trúc ngữ pháp bằng tiếng Việt",
              "similarExample": "một câu ví dụ tương tự kèm pinyin và nghĩa tiếng Việt"
            }
            Câu cần xử lý: "$text"
        """.trimIndent()
    }

    private fun parseGeminiResponse(rawResponse: String): SentenceAnalysis? {
        return try {
            val root = JSONObject(rawResponse)
            val candidates = root.optJSONArray("candidates") ?: return null
            if (candidates.length() == 0) return null
            val parts = candidates.getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
            val text = parts.getJSONObject(0).getString("text").trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val obj = JSONObject(text)
            val chinese = obj.optString("chineseSentence").trim()
            val pinyin = obj.optString("pinyin").trim()
            val vietnamese = obj.optString("vietnameseTranslation").trim()
            if (chinese.isEmpty() || vietnamese.isEmpty()) return null

            val wordsJson = obj.optJSONArray("words")
            val words = mutableListOf<WordToken>()
            if (wordsJson != null) {
                for (i in 0 until wordsJson.length()) {
                    val w = wordsJson.getJSONObject(i)
                    val wText = w.optString("word").trim()
                    if (wText.isNotEmpty()) {
                        words.add(
                            WordToken(
                                word = wText,
                                pinyin = w.optString("pinyin").trim(),
                                meaning = w.optString("meaning").trim(),
                                wordType = w.optString("wordType").trim()
                            )
                        )
                    }
                }
            }

            SentenceAnalysis(
                chineseSentence = chinese,
                pinyin = pinyin,
                vietnameseTranslation = vietnamese,
                words = words,
                grammarExplanation = obj.optString("grammarExplanation").trim(),
                similarExample = obj.optString("similarExample").trim()
            )
        } catch (_: Exception) {
            null
        }
    }
}
