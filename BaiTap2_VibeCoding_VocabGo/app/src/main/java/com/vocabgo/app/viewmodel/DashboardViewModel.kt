package com.vocabgo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabgo.app.data.local.entity.AppSettings
import com.vocabgo.app.data.local.entity.DailyGoal
import com.vocabgo.app.data.local.entity.QuizResult
import com.vocabgo.app.data.local.entity.StudyStatus
import com.vocabgo.app.data.local.entity.TopicWithCount
import com.vocabgo.app.data.local.entity.VocabularyWithProgress
import com.vocabgo.app.data.repository.VocabGoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

data class DailyChartPoint(
    val date: String,
    val dayLabel: String,
    val completedWords: Int,
    val targetWords: Int
)

data class HskLevelStat(
    val level: Int,
    val totalWords: Int,
    val masteredWords: Int
) {
    val progress: Float get() = if (totalWords == 0) 0f else masteredWords.toFloat() / totalWords
}

data class DashboardUiState(
    val userName: String = "Người học VocabGo",
    val totalWords: Int = 0,
    val masteredWords: Int = 0,
    val unmasteredWords: Int = 0,
    val dueTodayWords: Int = 0,
    val todayCompletedWords: Int = 0,
    val todayTargetWords: Int = 10,
    val weeklyChart: List<DailyChartPoint> = emptyList(),
    val topics: List<TopicWithCount> = emptyList(),
    val hskStats: List<HskLevelStat> = emptyList(),
    val quizResults: List<QuizResult> = emptyList(),
    val totalQuizzes: Int = 0,
    val averageQuizScore: Int = 0,
    val quizAccuracyPercent: Int = 0
) {
    val dailyProgress: Float
        get() = if (todayTargetWords <= 0) 0f
        else (todayCompletedWords.toFloat() / todayTargetWords).coerceIn(0f, 1f)
}

class DashboardViewModel(
    repository: VocabGoRepository
) : ViewModel() {

    private data class CoreSnapshot(
        val vocabs: List<VocabularyWithProgress>,
        val topics: List<TopicWithCount>,
        val todayGoal: DailyGoal,
        val recentGoals: List<DailyGoal>,
        val quizResults: List<QuizResult>
    )

    private val coreFlow = combine(
        repository.observeVocabulariesWithProgress(),
        repository.observeTopicsWithCount(),
        repository.observeTodayGoal(),
        repository.observeRecentDailyGoals(14),
        repository.observeQuizResults()
    ) { vocabs, topics, todayGoal, recentGoals, quizResults ->
        CoreSnapshot(vocabs, topics, todayGoal, recentGoals, quizResults)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        coreFlow,
        repository.observeSettings()
    ) { core, settings: AppSettings ->
        val now = System.currentTimeMillis()
        val total = core.vocabs.size
        val mastered = core.vocabs.count { it.status == StudyStatus.MASTERED }
        val unmastered = total - mastered
        val dueToday = core.vocabs.count { item ->
            item.status != StudyStatus.MASTERED || (item.nextReviewDate != null && item.nextReviewDate <= now)
        }

        val goalMap = core.recentGoals.associateBy { it.studyDate }
        val today = LocalDate.now()
        val weekly = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val key = date.toString()
            val record = goalMap[key]
            val shortLabel = when (date.dayOfWeek.value) {
                1 -> "T2"
                2 -> "T3"
                3 -> "T4"
                4 -> "T5"
                5 -> "T6"
                6 -> "T7"
                else -> "CN"
            }
            DailyChartPoint(
                date = key,
                dayLabel = shortLabel,
                completedWords = record?.completedWords ?: 0,
                targetWords = record?.targetWords ?: settings.dailyWordGoal
            )
        }

        val hskStats = (1..6).map { level ->
            val inLevel = core.vocabs.filter { it.vocabulary.hskLevel == level }
            HskLevelStat(
                level = level,
                totalWords = inLevel.size,
                masteredWords = inLevel.count { it.status == StudyStatus.MASTERED }
            )
        }

        val totalQ = core.quizResults.sumOf { it.totalQuestions }
        val totalCorrect = core.quizResults.sumOf { it.correctAnswers }
        val avgScore = if (core.quizResults.isEmpty()) 0
        else core.quizResults.map { it.score }.average().toInt()
        val accuracy = if (totalQ == 0) 0 else (totalCorrect * 100) / totalQ

        DashboardUiState(
            userName = settings.userName.ifBlank { "Người học VocabGo" },
            totalWords = total,
            masteredWords = mastered,
            unmasteredWords = unmastered,
            dueTodayWords = dueToday,
            todayCompletedWords = core.todayGoal.completedWords,
            todayTargetWords = settings.dailyWordGoal,
            weeklyChart = weekly,
            topics = core.topics,
            hskStats = hskStats,
            quizResults = core.quizResults,
            totalQuizzes = core.quizResults.size,
            averageQuizScore = avgScore,
            quizAccuracyPercent = accuracy
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )
}
