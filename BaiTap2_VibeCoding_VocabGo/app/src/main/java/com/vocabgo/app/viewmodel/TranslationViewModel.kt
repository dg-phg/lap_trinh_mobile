package com.vocabgo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabgo.app.data.local.entity.SavedSentence
import com.vocabgo.app.data.local.entity.Vocabulary
import com.vocabgo.app.data.repository.VocabGoRepository
import com.vocabgo.app.translation.ChineseSentenceAnalyzer
import com.vocabgo.app.translation.GeminiTranslationRepository
import com.vocabgo.app.translation.OfflineDemoTranslationRepository
import com.vocabgo.app.translation.SentenceAnalysis
import com.vocabgo.app.translation.SmartOnlineTranslationRepository
import com.vocabgo.app.translation.TranslationDirection
import com.vocabgo.app.translation.TranslationMode
import com.vocabgo.app.translation.TranslationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TranslationUiState(
    val inputText: String = "",
    val direction: TranslationDirection = TranslationDirection.ZH_TO_VI,
    val mode: TranslationMode = TranslationMode.SMART_ONLINE,
    val isGeminiConfigured: Boolean = false,
    val isLoading: Boolean = false,
    val liveSuggestions: List<Vocabulary> = emptyList(),
    val resultAnalysis: SentenceAnalysis? = null,
    val providerLabel: String? = null,
    val showAnalysisPanel: Boolean = true,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isSavedCurrent: Boolean = false
)

class TranslationViewModel(
    private val vocabGoRepository: VocabGoRepository,
    private val smartOnlineRepository: SmartOnlineTranslationRepository,
    private val offlineRepository: OfflineDemoTranslationRepository,
    private val geminiRepository: GeminiTranslationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TranslationUiState(
            mode = if (geminiRepository.isConfigured) TranslationMode.GEMINI_AI else TranslationMode.SMART_ONLINE,
            isGeminiConfigured = geminiRepository.isConfigured
        )
    )
    val uiState: StateFlow<TranslationUiState> = _uiState.asStateFlow()

    val savedSentences: StateFlow<List<SavedSentence>> = vocabGoRepository
        .observeSavedSentences()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private var cachedVocabs: List<Vocabulary> = emptyList()

    init {
        viewModelScope.launch {
            vocabGoRepository.observeVocabulariesWithProgress().collect { list ->
                cachedVocabs = list.map { it.vocabulary }
            }
        }
    }

    fun updateInput(text: String) {
        val trimmed = text.trim()
        // Tự động nhận diện chiều dịch khi người dùng nhập chữ Hán
        val autoDir = if (trimmed.isNotEmpty() && ChineseSentenceAnalyzer.containsChinese(trimmed)) {
            TranslationDirection.ZH_TO_VI
        } else {
            _uiState.value.direction
        }

        val suggestions = if (trimmed.length in 1..20 && cachedVocabs.isNotEmpty()) {
            val qLower = trimmed.lowercase()
            val qNoAccent = ChineseSentenceAnalyzer.stripAccents(qLower)
            cachedVocabs.asSequence()
                .filter { v ->
                    v.chineseWord.contains(trimmed) ||
                        ChineseSentenceAnalyzer.stripAccents(v.pinyin).replace(" ", "").contains(qNoAccent.replace(" ", "")) ||
                        ChineseSentenceAnalyzer.stripAccents(v.vietnameseMeaning).contains(qNoAccent)
                }
                .take(5)
                .toList()
        } else {
            emptyList()
        }

        _uiState.value = _uiState.value.copy(
            inputText = text,
            direction = autoDir,
            liveSuggestions = suggestions,
            errorMessage = null,
            infoMessage = null
        )
    }

    fun clearInput() {
        _uiState.value = _uiState.value.copy(
            inputText = "",
            liveSuggestions = emptyList(),
            resultAnalysis = null,
            errorMessage = null,
            infoMessage = null,
            isSavedCurrent = false
        )
    }

    fun swapDirection() {
        val current = _uiState.value
        val newDir = current.direction.toggle()
        _uiState.value = current.copy(
            direction = newDir,
            resultAnalysis = null,
            errorMessage = null,
            infoMessage = null,
            isSavedCurrent = false
        )
    }

    fun selectMode(mode: TranslationMode) {
        _uiState.value = _uiState.value.copy(
            mode = mode,
            errorMessage = null,
            infoMessage = null
        )
    }

    fun pickSuggestion(vocab: Vocabulary) {
        _uiState.value = _uiState.value.copy(
            inputText = vocab.chineseWord,
            direction = TranslationDirection.ZH_TO_VI,
            liveSuggestions = emptyList(),
            errorMessage = null
        )
        translate()
    }

    fun fillSampleAndTranslate(text: String, direction: TranslationDirection) {
        _uiState.value = _uiState.value.copy(
            inputText = text,
            direction = direction,
            liveSuggestions = emptyList(),
            errorMessage = null,
            infoMessage = null
        )
        translate()
    }

    fun translate() {
        val current = _uiState.value
        val trimmed = current.inputText.trim()
        if (trimmed.isEmpty()) {
            _uiState.value = current.copy(
                errorMessage = "Vui lòng nhập từ hoặc câu tiếng Trung / tiếng Việt trước khi dịch."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = current.copy(
                isLoading = true,
                liveSuggestions = emptyList(),
                errorMessage = null,
                infoMessage = null,
                isSavedCurrent = false
            )

            val repo = when (current.mode) {
                TranslationMode.SMART_ONLINE -> smartOnlineRepository
                TranslationMode.OFFLINE_DEMO -> offlineRepository
                TranslationMode.GEMINI_AI -> geminiRepository
            }

            when (val res = repo.translateAndAnalyze(trimmed, current.direction)) {
                is TranslationResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        resultAnalysis = res.analysis,
                        providerLabel = res.providerLabel,
                        showAnalysisPanel = true,
                        errorMessage = null
                    )
                }

                is TranslationResult.NotConfigured -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        resultAnalysis = null,
                        errorMessage = res.message
                    )
                }

                is TranslationResult.NotFoundOffline -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        resultAnalysis = null,
                        errorMessage = res.message
                    )
                }

                is TranslationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        resultAnalysis = null,
                        errorMessage = res.message
                    )
                }
            }
        }
    }

    fun toggleAnalysisPanel() {
        if (_uiState.value.resultAnalysis == null) return
        _uiState.value = _uiState.value.copy(
            showAnalysisPanel = !_uiState.value.showAnalysisPanel
        )
    }

    fun saveCurrentSentence() {
        val current = _uiState.value
        val analysis = current.resultAnalysis ?: return
        viewModelScope.launch {
            val grammarSummary = buildString {
                if (analysis.grammarExplanation.isNotBlank()) {
                    append(analysis.grammarExplanation)
                }
                if (analysis.words.isNotEmpty()) {
                    if (isNotEmpty()) append("\n\nTừ vựng trong câu:\n")
                    append(
                        analysis.words.joinToString("\n") { w ->
                            val typeSuffix = if (w.wordType.isNotBlank()) " (${w.wordType})" else ""
                            "• ${w.word} (${w.pinyin}): ${w.meaning}$typeSuffix"
                        }
                    )
                }
                if (analysis.similarExample.isNotBlank()) {
                    if (isNotEmpty()) append("\n\nVí dụ tương tự: ")
                    append(analysis.similarExample)
                }
            }

            vocabGoRepository.saveSentence(
                SavedSentence(
                    sourceText = current.inputText.trim(),
                    sourceLanguage = current.direction.sourceCode,
                    targetLanguage = current.direction.targetCode,
                    chineseSentence = analysis.chineseSentence,
                    pinyin = analysis.pinyin,
                    vietnameseTranslation = analysis.vietnameseTranslation,
                    grammarNote = grammarSummary,
                    isFavorite = true
                )
            )
            _uiState.value = _uiState.value.copy(
                isSavedCurrent = true,
                infoMessage = "Đã lưu câu dịch vào bộ sưu tập cá nhân."
            )
        }
    }

    fun toggleSavedSentenceFavorite(sentence: SavedSentence) {
        viewModelScope.launch {
            vocabGoRepository.toggleSentenceFavorite(sentence.sentenceId, !sentence.isFavorite)
        }
    }

    fun deleteSavedSentence(sentence: SavedSentence) {
        viewModelScope.launch {
            vocabGoRepository.deleteSentence(sentence)
        }
    }
}
