package com.vocabgo.app.data.repository

import com.vocabgo.app.data.local.database.VocabGoDatabase
import com.vocabgo.app.data.local.entity.AppSettings
import com.vocabgo.app.data.local.entity.DailyGoal
import com.vocabgo.app.data.local.entity.QuizResult
import com.vocabgo.app.data.local.entity.SavedSentence
import com.vocabgo.app.data.local.entity.SentenceVocabulary
import com.vocabgo.app.data.local.entity.StudyProgress
import com.vocabgo.app.data.local.entity.StudyStatus
import com.vocabgo.app.data.local.entity.Topic
import com.vocabgo.app.data.local.entity.TopicWithCount
import com.vocabgo.app.data.local.entity.Vocabulary
import com.vocabgo.app.data.local.entity.VocabularyWithProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class VocabGoRepository(
    private val db: VocabGoDatabase
) {
    private val topicDao = db.topicDao()
    private val vocabularyDao = db.vocabularyDao()
    private val studyProgressDao = db.studyProgressDao()
    private val quizResultDao = db.quizResultDao()
    private val dailyGoalDao = db.dailyGoalDao()
    private val savedSentenceDao = db.savedSentenceDao()
    private val appSettingsDao = db.appSettingsDao()

    // --- Topics ---
    fun observeTopicsWithCount(): Flow<List<TopicWithCount>> = topicDao.observeTopicsWithCount()
    fun observeAllTopics(): Flow<List<Topic>> = topicDao.observeAllTopics()
    suspend fun addTopic(name: String, description: String): Long =
        topicDao.insertTopic(Topic(topicName = name.trim(), description = description.trim()))
    suspend fun updateTopic(topic: Topic) = topicDao.updateTopic(topic)
    suspend fun deleteTopic(topic: Topic) = topicDao.deleteTopic(topic)

    // --- Vocabularies ---
    fun observeVocabulariesWithProgress(): Flow<List<VocabularyWithProgress>> =
        vocabularyDao.observeAllVocabulariesWithProgress()

    suspend fun getAllVocabularies(): List<Vocabulary> = vocabularyDao.getAllVocabularies()
    suspend fun getVocabularyById(id: Long): Vocabulary? = vocabularyDao.getVocabularyById(id)
    suspend fun addVocabulary(vocabulary: Vocabulary): Long = vocabularyDao.insertVocabulary(vocabulary)
    suspend fun updateVocabulary(vocabulary: Vocabulary) = vocabularyDao.updateVocabulary(vocabulary)
    suspend fun deleteVocabulary(vocabulary: Vocabulary) = vocabularyDao.deleteVocabulary(vocabulary)
    suspend fun toggleVocabularyFavorite(id: Long, isFavorite: Boolean) =
        vocabularyDao.updateFavorite(id, isFavorite)

    // --- Study Progress & Daily Goal ---
    fun observeAllProgress(): Flow<List<StudyProgress>> = studyProgressDao.observeAllProgress()
    fun observeTodayGoal(): Flow<DailyGoal> {
        val today = LocalDate.now().toString()
        return dailyGoalDao.observeByDate(today).map { it ?: DailyGoal(studyDate = today) }
    }
    fun observeRecentDailyGoals(limit: Int = 7): Flow<List<DailyGoal>> =
        dailyGoalDao.observeRecentGoals(limit)

    suspend fun recordFlashcardReview(vocabularyId: Long, remembered: Boolean) {
        val now = System.currentTimeMillis()
        val existing = studyProgressDao.getByVocabularyId(vocabularyId)
        val oneDayMs = 24L * 60L * 60L * 1000L
        val nextReviewDelay = if (remembered) {
            val streak = (existing?.correctCount ?: 0) + 1
            when {
                streak >= 4 -> 7 * oneDayMs
                streak == 3 -> 3 * oneDayMs
                streak == 2 -> 2 * oneDayMs
                else -> oneDayMs
            }
        } else {
            // Chưa nhớ -> ưu tiên ôn lại ngay
            0L
        }

        val updated = StudyProgress(
            progressId = existing?.progressId ?: 0L,
            vocabularyId = vocabularyId,
            status = if (remembered) StudyStatus.MASTERED else StudyStatus.LEARNING,
            reviewCount = (existing?.reviewCount ?: 0) + 1,
            lastReviewDate = now,
            nextReviewDate = now + nextReviewDelay,
            correctCount = (existing?.correctCount ?: 0) + if (remembered) 1 else 0,
            incorrectCount = (existing?.incorrectCount ?: 0) + if (remembered) 0 else 1
        )
        studyProgressDao.insertOrReplace(updated)
        incrementTodayGoal(1)
    }

    suspend fun incrementTodayGoal(amount: Int) {
        val today = LocalDate.now().toString()
        val settings = appSettingsDao.getSettings() ?: AppSettings()
        val existing = dailyGoalDao.getByDate(today)
        val updated = if (existing != null) {
            existing.copy(
                targetWords = settings.dailyWordGoal,
                completedWords = existing.completedWords + amount
            )
        } else {
            DailyGoal(
                targetWords = settings.dailyWordGoal,
                completedWords = amount,
                studyDate = today
            )
        }
        dailyGoalDao.upsert(updated)
    }

    // --- Quiz Results ---
    fun observeQuizResults(): Flow<List<QuizResult>> = quizResultDao.observeAllResults()
    suspend fun saveQuizResult(result: QuizResult): Long {
        val id = quizResultDao.insertResult(result)
        if (result.correctAnswers > 0) {
            incrementTodayGoal(result.correctAnswers)
        }
        return id
    }

    // --- Saved Sentences ---
    fun observeSavedSentences(): Flow<List<SavedSentence>> = savedSentenceDao.observeAllSentences()
    suspend fun saveSentence(sentence: SavedSentence): Long {
        val sentenceId = savedSentenceDao.insertSentence(sentence)
        val allVocabs = vocabularyDao.getAllVocabularies()
        val links = allVocabs
            .filter { it.chineseWord.isNotBlank() && sentence.chineseSentence.contains(it.chineseWord) }
            .map { SentenceVocabulary(sentenceId = sentenceId, vocabularyId = it.vocabularyId) }
        if (links.isNotEmpty()) {
            savedSentenceDao.insertSentenceVocabularies(links)
        }
        return sentenceId
    }
    suspend fun toggleSentenceFavorite(sentenceId: Long, isFavorite: Boolean) =
        savedSentenceDao.updateFavorite(sentenceId, isFavorite)
    suspend fun deleteSentence(sentence: SavedSentence) = savedSentenceDao.deleteSentence(sentence)

    // --- App Settings ---
    fun observeSettings(): Flow<AppSettings> =
        appSettingsDao.observeSettings().map { it ?: AppSettings() }

    suspend fun getSettings(): AppSettings = appSettingsDao.getSettings() ?: AppSettings()

    suspend fun updateSettings(settings: AppSettings) {
        appSettingsDao.upsert(settings.copy(settingId = 1))
        val today = LocalDate.now().toString()
        val existingGoal = dailyGoalDao.getByDate(today)
        if (existingGoal != null) {
            dailyGoalDao.upsert(existingGoal.copy(targetWords = settings.dailyWordGoal))
        } else {
            dailyGoalDao.upsert(DailyGoal(targetWords = settings.dailyWordGoal, completedWords = 0, studyDate = today))
        }
    }
}
