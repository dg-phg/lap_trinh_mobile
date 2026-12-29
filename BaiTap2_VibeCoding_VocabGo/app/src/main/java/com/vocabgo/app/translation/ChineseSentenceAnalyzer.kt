package com.vocabgo.app.translation

import com.vocabgo.app.data.local.entity.Vocabulary
import java.text.Normalizer

/**
 * Bộ phân tích câu tiếng Trung thông minh dựa trên kho từ vựng VocabGo (~2.000 từ HSK 1-6 & HSK 3.0).
 * Sử dụng thuật toán Maximum Forward Matching để tách từ chính xác và nhận diện các cấu trúc ngữ pháp phổ biến.
 */
object ChineseSentenceAnalyzer {

    private val punctuationSet = setOf(
        ' ', '\t', '\n', '.', ',', '!', '?', ';', ':', '"', '\'', '(', ')',
        '。', '，', '！', '？', '、', '；', '：', '“', '”', '（', '）', '《', '》', '—', '…'
    )

    fun containsChinese(text: String): Boolean {
        return text.any { ch ->
            val ub = Character.UnicodeBlock.of(ch)
            ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS ||
                ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
        }
    }

    fun stripAccents(input: String): String {
        val normalized = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
        return normalized
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace('đ', 'd')
            .trim()
    }

    /**
     * Tách một câu tiếng Trung thành danh sách WordToken bằng Maximum Forward Matching.
     */
    fun segmentChinese(sentence: String, vocabMap: Map<String, Vocabulary>): List<WordToken> {
        val tokens = mutableListOf<WordToken>()
        val maxLen = (vocabMap.keys.maxOfOrNull { it.length } ?: 4).coerceAtMost(8)
        var i = 0
        val n = sentence.length

        while (i < n) {
            val ch = sentence[i]
            if (ch in punctuationSet) {
                i++
                continue
            }

            var matched: Vocabulary? = null
            var matchedLen = 0
            val upper = minOf(maxLen, n - i)
            for (len in upper downTo 1) {
                val sub = sentence.substring(i, i + len)
                val found = vocabMap[sub]
                if (found != null) {
                    matched = found
                    matchedLen = len
                    break
                }
            }

            if (matched != null) {
                tokens.add(
                    WordToken(
                        word = matched.chineseWord,
                        pinyin = matched.pinyin,
                        meaning = matched.vietnameseMeaning,
                        wordType = matched.wordType
                    )
                )
                i += matchedLen
            } else {
                // Giữ lại ký tự chưa có trong từ điển một cách minh bạch (không bịa đặt nghĩa)
                tokens.add(
                    WordToken(
                        word = ch.toString(),
                        pinyin = "",
                        meaning = "Chưa có trong từ điển offline",
                        wordType = ""
                    )
                )
                i++
            }
        }
        return tokens
    }

    /**
     * Nhận diện các cấu trúc ngữ pháp phổ biến trong câu tiếng Trung.
     */
    fun detectGrammarNotes(sentence: String): String {
        val notes = mutableListOf<String>()

        if (sentence.contains("因为") && sentence.contains("所以")) {
            notes.add("• 因为...所以... (Bởi vì... cho nên...): Câu phức chỉ nguyên nhân – kết quả.")
        }
        if (sentence.contains("虽然") && (sentence.contains("但是") || sentence.contains("可是"))) {
            notes.add("• 虽然...但是/可是... (Tuy... nhưng...): Câu phức biểu thị quan hệ chuyển ngoặt.")
        }
        if (sentence.contains("不但") && (sentence.contains("而且") || sentence.contains("也"))) {
            notes.add("• 不但...而且... (Không những... mà còn...): Câu phức tăng tiến.")
        }
        if (sentence.contains("如果") && sentence.contains("就")) {
            notes.add("• 如果...就... (Nếu... thì...): Câu điều kiện giả thiết.")
        }
        if (sentence.contains("越来越")) {
            notes.add("• 越来越 + Tính từ/Động từ (Càng ngày càng...): Diễn tả sự biến đổi tăng dần theo thời gian.")
        }
        if (sentence.contains("又") && sentence.indexOf("又") != sentence.lastIndexOf("又")) {
            notes.add("• 又 + A + 又 + B (Vừa... vừa...): Diễn tả hai đặc điểm hoặc hành động cùng tồn tại.")
        }
        if (sentence.contains("每天") && sentence.contains("都")) {
            notes.add("• 每天 + 都 + Động từ (Mỗi ngày đều...): Nhấn mạnh thói quen lặp lại đều đặn.")
        }
        if (sentence.contains("喜欢")) {
            notes.add("• Chủ ngữ + 喜欢 + Động từ/Danh từ (Thích...): Diễn tả sở thích.")
        }
        if (sentence.contains("多少钱")) {
            notes.add("• ...多少钱？ (Bao nhiêu tiền?): Mẫu câu hỏi giá thông dụng khi mua sắm.")
        }
        if (sentence.contains("正在") || (sentence.contains("在") && sentence.contains("呢"))) {
            notes.add("• 正在 / 在 + Động từ (+ 呢): Diễn tả hành động đang diễn ra ở hiện tại.")
        }
        if (sentence.contains("把")) {
            notes.add("• Câu chữ 把 (Chủ ngữ + 把 + Tân ngữ + Động từ + Thành phần khác): Nhấn mạnh sự tác động làm thay đổi vị trí/trạng thái của đối tượng.")
        }
        if (sentence.contains("被")) {
            notes.add("• Câu bị động chữ 被 (Chủ ngữ + 被 + Tác nhân + Động từ): Diễn tả ý bị/được tác động.")
        }
        if (sentence.contains("比")) {
            notes.add("• Câu so sánh chữ 比 (A + 比 + B + Tính từ): So sánh A hơn B về một đặc điểm.")
        }
        if (sentence.endsWith("吗？") || sentence.endsWith("吗?") || sentence.endsWith("吗")) {
            notes.add("• ...吗？: Trợ từ nghi vấn đặt cuối câu trần thuật để tạo câu hỏi Có/Không.")
        }
        if (sentence.contains("了")) {
            notes.add("• Trợ từ 了: Biểu thị hành động đã hoàn thành hoặc sự thay đổi trạng thái mới.")
        }

        return if (notes.isNotEmpty()) {
            notes.joinToString("\n")
        } else {
            "Cấu trúc câu trần thuật cơ bản (Chủ ngữ + Trạng ngữ thời gian/địa điểm + Vị ngữ). Nhấn vào từng từ bên trên để nghe phát âm chi tiết."
        }
    }
}
