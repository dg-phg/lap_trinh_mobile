package com.vocabgo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabgo.app.data.local.entity.QuizResult
import com.vocabgo.app.data.local.entity.Vocabulary
import com.vocabgo.app.data.repository.VocabGoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class QuizQuestionType(val label: String) {
    MIXED("Tổng hợp 4 dạng"),
    HANZI_TO_MEANING("Chữ Hán → Nghĩa Việt"),
    MEANING_TO_HANZI("Nghĩa Việt → Chữ Hán"),
    PINYIN_TO_HANZI("Pinyin → Chữ Hán"),
    FILL_IN_BLANK("Điền từ vào câu")
}

data class QuizQuestion(
    val type: QuizQuestionType,
    val promptTitle: String,
    val promptContent: String,
    val promptSubtext: String? = null,
    val options: List<String>,
    val correctOption: String,
    val vocabulary: Vocabulary
)

data class WrongAnswerItem(
    val question: QuizQuestion,
    val selectedOption: String
)

data class QuizUiState(
    val isStarted: Boolean = false,
    val isFinished: Boolean = false,
    val selectedType: QuizQuestionType = QuizQuestionType.MIXED,
    val selectedHskLevel: Int? = null, // null = Trộn lẫn HSK 1-6
    val questionCount: Int = 10,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val correctCount: Int = 0,
    val wrongAnswers: List<WrongAnswerItem> = emptyList(),
    val errorMessage: String? = null
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)
    val totalQuestions: Int get() = questions.size
    val incorrectCount: Int get() = wrongAnswers.size
    val accuracyPercent: Int
        get() = if (totalQuestions == 0) 0 else (correctCount * 100) / totalQuestions
    val score: Int get() = accuracyPercent
}

class QuizViewModel(
    private val repository: VocabGoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    fun selectType(type: QuizQuestionType) {
        _uiState.value = _uiState.value.copy(selectedType = type, errorMessage = null)
    }

    fun selectHskLevel(level: Int?) {
        _uiState.value = _uiState.value.copy(selectedHskLevel = level, errorMessage = null)
    }

    fun selectQuestionCount(count: Int) {
        _uiState.value = _uiState.value.copy(questionCount = count, errorMessage = null)
    }

    fun startQuiz() {
        viewModelScope.launch {
            val allVocabs = repository.getAllVocabularies()
            val config = _uiState.value
            val levelPool = if (config.selectedHskLevel == null) {
                allVocabs
            } else {
                allVocabs.filter { it.hskLevel == config.selectedHskLevel }
            }

            if (levelPool.size < 4) {
                val levelLabel = config.selectedHskLevel?.let { "HSK $it" } ?: "kho từ vựng"
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Cần tối thiểu 4 từ vựng trong $levelLabel để tạo bài kiểm tra trắc nghiệm."
                )
                return@launch
            }

            val targetCount = config.questionCount.coerceAtMost(levelPool.size)
            val chosenVocabs = levelPool.shuffled().take(targetCount)
            val singleTypes = listOf(
                QuizQuestionType.HANZI_TO_MEANING,
                QuizQuestionType.MEANING_TO_HANZI,
                QuizQuestionType.PINYIN_TO_HANZI,
                QuizQuestionType.FILL_IN_BLANK
            )

            val generated = chosenVocabs.mapIndexed { idx, vocab ->
                val rawType = if (config.selectedType == QuizQuestionType.MIXED) {
                    singleTypes[idx % singleTypes.size]
                } else {
                    config.selectedType
                }
                // Nếu câu ví dụ không chứa đúng từ chữ Hán để đục lỗ -> chuyển sang Dạng 1
                val actualType = if (
                    rawType == QuizQuestionType.FILL_IN_BLANK &&
                    !vocab.exampleChinese.contains(vocab.chineseWord)
                ) {
                    QuizQuestionType.HANZI_TO_MEANING
                } else {
                    rawType
                }
                buildQuestion(vocab, levelPool, allVocabs, actualType)
            }

            _uiState.value = QuizUiState(
                isStarted = true,
                isFinished = false,
                selectedType = config.selectedType,
                selectedHskLevel = config.selectedHskLevel,
                questionCount = config.questionCount,
                questions = generated,
                currentIndex = 0,
                selectedOption = null,
                correctCount = 0,
                wrongAnswers = emptyList(),
                errorMessage = null
            )
        }
    }

    private fun buildQuestion(
        target: Vocabulary,
        levelPool: List<Vocabulary>,
        fullPool: List<Vocabulary>,
        type: QuizQuestionType
    ): QuizQuestion {
        val preferredOthers = levelPool.filter { it.vocabularyId != target.vocabularyId }.shuffled()
        val fallbackOthers = fullPool.filter { it.vocabularyId != target.vocabularyId }.shuffled()
        val others = (preferredOthers + fallbackOthers).distinctBy { it.vocabularyId }

        return when (type) {
            QuizQuestionType.HANZI_TO_MEANING -> {
                val distractors = others
                    .map { it.vietnameseMeaning }
                    .filter { it.isNotBlank() && it != target.vietnameseMeaning }
                    .distinct()
                    .take(3)
                val options = (distractors + target.vietnameseMeaning).shuffled()
                QuizQuestion(
                    type = type,
                    promptTitle = "Chọn nghĩa tiếng Việt đúng cho từ sau:",
                    promptContent = target.chineseWord,
                    promptSubtext = "HSK ${target.hskLevel} • ${target.wordType}",
                    options = options,
                    correctOption = target.vietnameseMeaning,
                    vocabulary = target
                )
            }

            QuizQuestionType.MEANING_TO_HANZI -> {
                val distractors = others
                    .map { it.chineseWord }
                    .filter { it.isNotBlank() && it != target.chineseWord }
                    .distinct()
                    .take(3)
                val options = (distractors + target.chineseWord).shuffled()
                QuizQuestion(
                    type = type,
                    promptTitle = "Chọn chữ Hán đúng cho nghĩa tiếng Việt:",
                    promptContent = target.vietnameseMeaning,
                    promptSubtext = target.wordType,
                    options = options,
                    correctOption = target.chineseWord,
                    vocabulary = target
                )
            }

            QuizQuestionType.PINYIN_TO_HANZI -> {
                val distractors = others
                    .map { it.chineseWord }
                    .filter { it.isNotBlank() && it != target.chineseWord }
                    .distinct()
                    .take(3)
                val options = (distractors + target.chineseWord).shuffled()
                QuizQuestion(
                    type = type,
                    promptTitle = "Chọn chữ Hán tương ứng với Pinyin:",
                    promptContent = target.pinyin,
                    promptSubtext = target.wordType,
                    options = options,
                    correctOption = target.chineseWord,
                    vocabulary = target
                )
            }

            QuizQuestionType.FILL_IN_BLANK, QuizQuestionType.MIXED -> {
                val blanked = target.exampleChinese.replaceFirst(target.chineseWord, " ____ ")
                val distractors = others
                    .map { it.chineseWord }
                    .filter { it.isNotBlank() && it != target.chineseWord }
                    .distinct()
                    .take(3)
                val options = (distractors + target.chineseWord).shuffled()
                QuizQuestion(
                    type = QuizQuestionType.FILL_IN_BLANK,
                    promptTitle = "Điền từ thích hợp vào chỗ trống:",
                    promptContent = blanked,
                    promptSubtext = "Gợi ý nghĩa câu: ${target.exampleVietnamese}",
                    options = options,
                    correctOption = target.chineseWord,
                    vocabulary = target
                )
            }
        }
    }

    fun selectAnswer(option: String) {
        val current = _uiState.value
        val question = current.currentQuestion ?: return
        if (current.selectedOption != null) return

        val isCorrect = option == question.correctOption
        val updatedCorrect = current.correctCount + if (isCorrect) 1 else 0
        val updatedWrong = if (isCorrect) {
            current.wrongAnswers
        } else {
            current.wrongAnswers + WrongAnswerItem(question, option)
        }

        _uiState.value = current.copy(
            selectedOption = option,
            correctCount = updatedCorrect,
            wrongAnswers = updatedWrong
        )
    }

    fun nextQuestion() {
        val current = _uiState.value
        if (current.currentIndex < current.questions.lastIndex) {
            _uiState.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOption = null
            )
        } else {
            finishQuiz()
        }
    }

    private fun finishQuiz() {
        val current = _uiState.value
        val total = current.totalQuestions
        val correct = current.correctCount
        val incorrect = total - correct
        val score = if (total == 0) 0 else (correct * 100) / total

        _uiState.value = current.copy(isFinished = true)

        viewModelScope.launch {
            repository.saveQuizResult(
                QuizResult(
                    totalQuestions = total,
                    correctAnswers = correct,
                    incorrectAnswers = incorrect,
                    score = score
                )
            )
        }
    }

    fun resetToSetup() {
        val current = _uiState.value
        _uiState.value = QuizUiState(
            selectedType = current.selectedType,
            selectedHskLevel = current.selectedHskLevel,
            questionCount = current.questionCount
        )
    }
}
