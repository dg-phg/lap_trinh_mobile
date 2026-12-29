package com.vocabgo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabgo.app.data.local.entity.StudyStatus
import com.vocabgo.app.data.local.entity.TopicWithCount
import com.vocabgo.app.data.local.entity.VocabularyWithProgress
import com.vocabgo.app.data.repository.VocabGoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class FlashcardFilterMode(val label: String) {
    PRIORITY_UNMASTERED("Ưu tiên chưa nhớ"),
    ALL("Tất cả từ"),
    FAVORITES("Yêu thích")
}

data class FlashcardUiState(
    val cards: List<VocabularyWithProgress> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val filterMode: FlashcardFilterMode = FlashcardFilterMode.PRIORITY_UNMASTERED,
    val selectedTopicId: Long? = null,
    val selectedHsk: Int? = null,
    val topics: List<TopicWithCount> = emptyList(),
    val sessionRemembered: Int = 0,
    val sessionForgot: Int = 0,
    val sessionCompleted: Boolean = false
) {
    val currentCard: VocabularyWithProgress?
        get() = cards.getOrNull(currentIndex)
}

class FlashcardViewModel(
    private val repository: VocabGoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlashcardUiState())
    val uiState: StateFlow<FlashcardUiState> = _uiState.asStateFlow()

    private var allVocabs: List<VocabularyWithProgress> = emptyList()
    private var initializedDeck = false

    init {
        viewModelScope.launch {
            combine(
                repository.observeVocabulariesWithProgress(),
                repository.observeTopicsWithCount()
            ) { vocabs, topics -> vocabs to topics }.collect { (vocabs, topics) ->
                allVocabs = vocabs
                val current = _uiState.value
                if (!initializedDeck || current.cards.isEmpty()) {
                    initializedDeck = true
                    rebuildDeck(
                        filterMode = current.filterMode,
                        topicId = current.selectedTopicId,
                        hsk = current.selectedHsk,
                        topics = topics
                    )
                } else {
                    // Cập nhật trạng thái mới nhất của các thẻ hiện có mà không làm nhảy vị trí đang học
                    val updatedMap = vocabs.associateBy { it.vocabulary.vocabularyId }
                    val refreshedCards = current.cards.mapNotNull { updatedMap[it.vocabulary.vocabularyId] }
                    _uiState.value = current.copy(
                        cards = refreshedCards,
                        currentIndex = current.currentIndex.coerceAtMost((refreshedCards.size - 1).coerceAtLeast(0)),
                        topics = topics
                    )
                }
            }
        }
    }

    private fun rebuildDeck(
        filterMode: FlashcardFilterMode,
        topicId: Long?,
        hsk: Int?,
        topics: List<TopicWithCount> = _uiState.value.topics,
        shuffle: Boolean = false
    ) {
        var filtered = allVocabs.filter { item ->
            val matchTopic = topicId == null || item.vocabulary.topicId == topicId
            val matchHsk = hsk == null || item.vocabulary.hskLevel == hsk
            val matchMode = when (filterMode) {
                FlashcardFilterMode.FAVORITES -> item.vocabulary.isFavorite
                FlashcardFilterMode.PRIORITY_UNMASTERED, FlashcardFilterMode.ALL -> true
            }
            matchTopic && matchHsk && matchMode
        }

        filtered = if (shuffle) {
            filtered.shuffled()
        } else if (filterMode == FlashcardFilterMode.PRIORITY_UNMASTERED) {
            // Ưu tiên từ chưa nhớ (LEARNING / NEW) lên đầu, rồi tới số lần sai nhiều nhất
            filtered.sortedWith(
                compareBy<VocabularyWithProgress> {
                    when (it.status) {
                        StudyStatus.LEARNING -> 0
                        null, StudyStatus.NEW -> 1
                        else -> 2
                    }
                }.thenByDescending { it.incorrectCount ?: 0 }
            )
        } else {
            filtered
        }

        _uiState.value = FlashcardUiState(
            cards = filtered,
            currentIndex = 0,
            isFlipped = false,
            filterMode = filterMode,
            selectedTopicId = topicId,
            selectedHsk = hsk,
            topics = topics,
            sessionRemembered = 0,
            sessionForgot = 0,
            sessionCompleted = false
        )
    }

    fun setFilterMode(mode: FlashcardFilterMode) {
        rebuildDeck(mode, _uiState.value.selectedTopicId, _uiState.value.selectedHsk)
    }

    fun setTopicFilter(topicId: Long?) {
        rebuildDeck(_uiState.value.filterMode, topicId, _uiState.value.selectedHsk)
    }

    fun setHskFilter(hsk: Int?) {
        rebuildDeck(_uiState.value.filterMode, _uiState.value.selectedTopicId, hsk)
    }

    fun startForHskLevel(level: Int) {
        rebuildDeck(
            filterMode = FlashcardFilterMode.PRIORITY_UNMASTERED,
            topicId = null,
            hsk = level
        )
    }

    fun flipCard() {
        _uiState.value = _uiState.value.copy(isFlipped = !_uiState.value.isFlipped)
    }

    fun nextCard() {
        val current = _uiState.value
        if (current.cards.isEmpty()) return
        if (current.currentIndex < current.cards.lastIndex) {
            _uiState.value = current.copy(
                currentIndex = current.currentIndex + 1,
                isFlipped = false
            )
        } else {
            _uiState.value = current.copy(sessionCompleted = true)
        }
    }

    fun previousCard() {
        val current = _uiState.value
        if (current.cards.isEmpty() || current.currentIndex <= 0) return
        _uiState.value = current.copy(
            currentIndex = current.currentIndex - 1,
            isFlipped = false,
            sessionCompleted = false
        )
    }

    fun shuffleCards() {
        rebuildDeck(
            filterMode = _uiState.value.filterMode,
            topicId = _uiState.value.selectedTopicId,
            hsk = _uiState.value.selectedHsk,
            shuffle = true
        )
    }

    fun restartSession() {
        rebuildDeck(
            filterMode = _uiState.value.filterMode,
            topicId = _uiState.value.selectedTopicId,
            hsk = _uiState.value.selectedHsk
        )
    }

    fun markCurrentCard(remembered: Boolean) {
        val current = _uiState.value
        val card = current.currentCard ?: return
        viewModelScope.launch {
            repository.recordFlashcardReview(card.vocabulary.vocabularyId, remembered)
        }
        val nextRemembered = current.sessionRemembered + if (remembered) 1 else 0
        val nextForgot = current.sessionForgot + if (remembered) 0 else 1

        if (current.currentIndex < current.cards.lastIndex) {
            _uiState.value = current.copy(
                currentIndex = current.currentIndex + 1,
                isFlipped = false,
                sessionRemembered = nextRemembered,
                sessionForgot = nextForgot
            )
        } else {
            _uiState.value = current.copy(
                sessionRemembered = nextRemembered,
                sessionForgot = nextForgot,
                sessionCompleted = true
            )
        }
    }
}
