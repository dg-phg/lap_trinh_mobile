package com.vocabgo.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.vocabgo.app.data.local.dao.AppSettingsDao
import com.vocabgo.app.data.local.dao.DailyGoalDao
import com.vocabgo.app.data.local.dao.QuizResultDao
import com.vocabgo.app.data.local.dao.SavedSentenceDao
import com.vocabgo.app.data.local.dao.StudyProgressDao
import com.vocabgo.app.data.local.dao.TopicDao
import com.vocabgo.app.data.local.dao.VocabularyDao
import com.vocabgo.app.data.local.entity.AppSettings
import com.vocabgo.app.data.local.entity.DailyGoal
import com.vocabgo.app.data.local.entity.QuizResult
import com.vocabgo.app.data.local.entity.SavedSentence
import com.vocabgo.app.data.local.entity.SentenceVocabulary
import com.vocabgo.app.data.local.entity.StudyProgress
import com.vocabgo.app.data.local.entity.Topic
import com.vocabgo.app.data.local.entity.Vocabulary
import java.time.LocalDate

@Database(
    entities = [
        Vocabulary::class,
        Topic::class,
        StudyProgress::class,
        QuizResult::class,
        DailyGoal::class,
        SavedSentence::class,
        SentenceVocabulary::class,
        AppSettings::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VocabGoDatabase : RoomDatabase() {
    abstract fun topicDao(): TopicDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun studyProgressDao(): StudyProgressDao
    abstract fun quizResultDao(): QuizResultDao
    abstract fun dailyGoalDao(): DailyGoalDao
    abstract fun savedSentenceDao(): SavedSentenceDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        private const val DB_NAME = "vocabgo_database.db"

        @Volatile
        private var INSTANCE: VocabGoDatabase? = null

        /**
         * Mẫu Migration sẵn sàng cho các phiên bản nâng cấp schema sau này
         * nhằm đảm bảo dữ liệu học tập của người dùng không bị xóa khi nâng cấp ứng dụng.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN lastBackupAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): VocabGoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VocabGoDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

/**
 * Khởi tạo dữ liệu mẫu đúng 1 lần duy nhất khi mở ứng dụng lần đầu.
 * Không thêm trùng lặp khi mở lại ứng dụng.
 */
object DatabaseInitializer {
    private const val PREF_NAME = "vocabgo_init_prefs"
    private const val KEY_SEEDED_V4 = "is_sample_data_seeded_v4_hsk30_5400"

    suspend fun ensureInitialized(context: Context, db: VocabGoDatabase) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_SEEDED_V4, false)) {
            ensureTodayGoalAndSettings(db)
            return
        }

        val assetVocabs = loadVocabulariesFromAssets(context)
        val seedList = if (assetVocabs.isNotEmpty()) assetVocabs else SampleData.createSampleVocabularies()

        db.withTransaction {
            if (db.topicDao().getTopicCount() == 0) {
                db.topicDao().insertTopics(SampleData.defaultTopics)
            }

            val existing = db.vocabularyDao().getAllVocabularies()
            val existingKeys = existing.map { it.hskLevel to it.chineseWord }.toHashSet()
            val toInsert = seedList.filter { (it.hskLevel to it.chineseWord) !in existingKeys }
            if (toInsert.isNotEmpty()) {
                db.vocabularyDao().insertVocabularies(toInsert)
            }

            if (db.savedSentenceDao().getSentenceCount() == 0) {
                val allVocabs = db.vocabularyDao().getAllVocabularies()
                SampleData.createInitialSavedSentences().forEach { sentence ->
                    val sentenceId = db.savedSentenceDao().insertSentence(sentence)
                    val links = allVocabs
                        .filter { sentence.chineseSentence.contains(it.chineseWord) }
                        .distinctBy { it.vocabularyId }
                        .take(12)
                        .map { SentenceVocabulary(sentenceId = sentenceId, vocabularyId = it.vocabularyId) }
                    if (links.isNotEmpty()) {
                        db.savedSentenceDao().insertSentenceVocabularies(links)
                    }
                }
            }
        }

        ensureTodayGoalAndSettings(db)
        prefs.edit().putBoolean(KEY_SEEDED_V4, true).apply()
    }

    private fun loadVocabulariesFromAssets(context: Context): List<Vocabulary> {
        return try {
            val jsonText = context.assets.open("vocab_seed.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val array = org.json.JSONArray(jsonText)
            val now = System.currentTimeMillis()
            val list = ArrayList<Vocabulary>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val chinese = obj.optString("chineseWord").trim()
                val meaning = obj.optString("vietnameseMeaning").trim()
                if (chinese.isEmpty() || meaning.isEmpty()) continue
                list.add(
                    Vocabulary(
                        chineseWord = chinese,
                        pinyin = obj.optString("pinyin").trim(),
                        vietnameseMeaning = meaning,
                        wordType = obj.optString("wordType").trim().ifBlank { "Từ vựng" },
                        exampleChinese = obj.optString("exampleChinese").trim(),
                        examplePinyin = obj.optString("examplePinyin").trim(),
                        exampleVietnamese = obj.optString("exampleVietnamese").trim(),
                        hskLevel = obj.optInt("hskLevel", 1).coerceIn(1, 6),
                        topicId = obj.optLong("topicId", 3L),
                        isFavorite = false,
                        createdAt = now - (array.length() - i) * 1000L
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun ensureTodayGoalAndSettings(db: VocabGoDatabase) {
        val settings = db.appSettingsDao().getSettings() ?: AppSettings().also {
            db.appSettingsDao().upsert(it)
        }
        val today = LocalDate.now().toString()
        if (db.dailyGoalDao().getByDate(today) == null) {
            db.dailyGoalDao().upsert(
                DailyGoal(
                    targetWords = settings.dailyWordGoal,
                    completedWords = 0,
                    studyDate = today
                )
            )
        }
    }
}
