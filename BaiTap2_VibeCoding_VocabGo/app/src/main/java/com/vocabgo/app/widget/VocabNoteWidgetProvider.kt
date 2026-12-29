package com.vocabgo.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.vocabgo.app.MainActivity
import com.vocabgo.app.R
import com.vocabgo.app.data.local.database.DatabaseInitializer
import com.vocabgo.app.data.local.database.VocabGoDatabase
import com.vocabgo.app.data.local.entity.StudyStatus
import com.vocabgo.app.data.local.entity.Vocabulary
import com.vocabgo.app.data.repository.VocabGoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Tiện ích (App Widget) ghi chú từ mới tiếng Trung ngoài màn hình chính điện thoại.
 * - Tự động cập nhật ngầm theo chu kỳ 30 phút (updatePeriodMillis) ngay cả khi không mở app.
 * - Hỗ trợ thao tác trực tiếp trên màn hình chính: "Từ khác" và "Đã nhớ" (lưu vào Room Database).
 */
class VocabNoteWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val word = pickWordForWidget(context, forceNext = false)
                appWidgetIds.forEach { widgetId ->
                    updateWidgetView(context, appWidgetManager, widgetId, word)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_NEXT_WORD -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val word = pickWordForWidget(context, forceNext = true)
                        refreshAllWidgetsWithWord(context, word)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_MARK_REMEMBERED -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val currentId = getCurrentWordId(context)
                        if (currentId > 0L) {
                            val db = VocabGoDatabase.getInstance(context)
                            VocabGoRepository(db).recordFlashcardReview(currentId, remembered = true)
                        }
                        val nextWord = pickWordForWidget(context, forceNext = true)
                        refreshAllWidgetsWithWord(context, nextWord)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_NEXT_WORD = "com.vocabgo.app.widget.ACTION_NEXT_WORD"
        const val ACTION_MARK_REMEMBERED = "com.vocabgo.app.widget.ACTION_MARK_REMEMBERED"
        private const val PREF_WIDGET = "vocabgo_widget_prefs"
        private const val KEY_CURRENT_WORD_ID = "current_word_id"

        private fun getCurrentWordId(context: Context): Long {
            return context.getSharedPreferences(PREF_WIDGET, Context.MODE_PRIVATE)
                .getLong(KEY_CURRENT_WORD_ID, -1L)
        }

        private fun saveCurrentWordId(context: Context, vocabId: Long) {
            context.getSharedPreferences(PREF_WIDGET, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_CURRENT_WORD_ID, vocabId)
                .apply()
        }

        /**
         * Ghim một từ cụ thể lên tất cả Widget đang hiển thị trên màn hình chính.
         */
        fun pinSpecificWord(context: Context, vocabulary: Vocabulary) {
            saveCurrentWordId(context, vocabulary.vocabularyId)
            refreshAllWidgetsWithWord(context, vocabulary)
        }

        /**
         * Gọi hộp thoại hệ thống Android để ghim tiện ích VocabGo ra màn hình chính bằng 1 chạm.
         * Trả về true nếu thiết bị/launcher hỗ trợ ghim tự động.
         */
        fun requestPinWidget(context: Context): Boolean {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            if (!appWidgetManager.isRequestPinAppWidgetSupported) {
                return false
            }
            val provider = ComponentName(context, VocabNoteWidgetProvider::class.java)
            return try {
                appWidgetManager.requestPinAppWidget(provider, null, null)
            } catch (_: Exception) {
                false
            }
        }

        private suspend fun pickWordForWidget(context: Context, forceNext: Boolean): Vocabulary? {
            val db = VocabGoDatabase.getInstance(context)
            DatabaseInitializer.ensureInitialized(context, db)
            val allWithProgress = db.vocabularyDao().observeAllVocabulariesWithProgress().first()
            if (allWithProgress.isEmpty()) return null

            val currentId = getCurrentWordId(context)
            if (!forceNext && currentId > 0L) {
                val pinned = allWithProgress.firstOrNull { it.vocabulary.vocabularyId == currentId }?.vocabulary
                if (pinned != null) return pinned
            }

            // Ưu tiên chọn các từ chưa thuộc (LEARNING / NEW) và khác từ đang hiển thị
            val unmastered = allWithProgress
                .filter { it.status != StudyStatus.MASTERED && it.vocabulary.vocabularyId != currentId }
            val pool = if (unmastered.isNotEmpty()) unmastered else allWithProgress
            val chosen = pool.random().vocabulary
            saveCurrentWordId(context, chosen.vocabularyId)
            return chosen
        }

        private fun refreshAllWidgetsWithWord(context: Context, word: Vocabulary?) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, VocabNoteWidgetProvider::class.java))
            ids.forEach { id ->
                updateWidgetView(context, manager, id, word)
            }
        }

        private fun updateWidgetView(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            word: Vocabulary?
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_vocab_note)

            if (word != null) {
                views.setTextViewText(R.id.widget_hsk_badge, "HSK ${word.hskLevel}")
                views.setTextViewText(R.id.widget_hanzi, word.chineseWord)
                views.setTextViewText(R.id.widget_pinyin, word.pinyin)
                views.setTextViewText(R.id.widget_meaning, word.vietnameseMeaning)
                val exampleLine = if (word.exampleChinese.isNotBlank()) {
                    word.exampleChinese
                } else {
                    "Chạm để mở VocabGo ôn tập ngay"
                }
                views.setTextViewText(R.id.widget_example, exampleLine)
            } else {
                views.setTextViewText(R.id.widget_hsk_badge, "VocabGo")
                views.setTextViewText(R.id.widget_hanzi, "你好")
                views.setTextViewText(R.id.widget_pinyin, "nǐ hǎo")
                views.setTextViewText(R.id.widget_meaning, "Xin chào")
                views.setTextViewText(R.id.widget_example, "Mở VocabGo để học tiếng Trung mỗi ngày")
            }

            // Chạm nội dung -> mở ứng dụng VocabGo
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPending = PendingIntent.getActivity(
                context,
                1001,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_content_area, openAppPending)

            // Nút "Từ khác"
            val nextIntent = Intent(context, VocabNoteWidgetProvider::class.java).apply {
                action = ACTION_NEXT_WORD
            }
            val nextPending = PendingIntent.getBroadcast(
                context,
                1002,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_next, nextPending)

            // Nút "Đã nhớ"
            val rememberIntent = Intent(context, VocabNoteWidgetProvider::class.java).apply {
                action = ACTION_MARK_REMEMBERED
            }
            val rememberPending = PendingIntent.getBroadcast(
                context,
                1003,
                rememberIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_remember, rememberPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
