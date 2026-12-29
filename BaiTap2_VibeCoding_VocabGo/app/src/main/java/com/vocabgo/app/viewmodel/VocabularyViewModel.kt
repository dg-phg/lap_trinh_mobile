package com.vocabgo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabgo.app.data.local.entity.Topic
import com.vocabgo.app.data.local.entity.TopicWithCount
import com.vocabgo.app.data.local.entity.Vocabulary
import com.vocabgo.app.data.local.entity.VocabularyWithProgress
import com.vocabgo.app.data.repository.VocabGoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VocabularyFilter(
    val query: String = "",
    val selectedHsk: Int? = null,
    val selectedTopicId: Long? = null,
    val favoritesOnly: Boolean = false
)

data class VocabularyUiState(
    val items: List<VocabularyWithProgress> = emptyList(),
    val topics: List<TopicWithCount> = emptyList(),
    val filter: VocabularyFilter = VocabularyFilter(),
    val totalCount: Int = 0
)

class VocabularyViewModel(
    private val repository: VocabGoRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(VocabularyFilter())

    val uiState: StateFlow<VocabularyUiState> = combine(
        repository.observeVocabulariesWithProgress(),
        repository.observeTopicsWithCount(),
        _filter
    ) { allVocabs, topics, filter ->
        val q = filter.query.trim().lowercase()
        val filtered = allVocabs.filter { item ->
            val v = item.vocabulary
            val matchesQuery = q.isEmpty() ||
                v.chineseWord.lowercase().contains(q) ||
                v.pinyin.lowercase().contains(q) ||
                v.vietnameseMeaning.lowercase().contains(q)
            val matchesHsk = filter.selectedHsk == null || v.hskLevel == filter.selectedHsk
            val matchesTopic = filter.selectedTopicId == null || v.topicId == filter.selectedTopicId
            val matchesFav = !filter.favoritesOnly || v.isFavorite
            matchesQuery && matchesHsk && matchesTopic && matchesFav
        }

        VocabularyUiState(
            items = filtered,
            topics = topics,
            filter = filter,
            totalCount = allVocabs.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VocabularyUiState()
    )

    fun updateSearchQuery(query: String) {
        _filter.value = _filter.value.copy(query = query)
    }

    fun selectHsk(level: Int?) {
        _filter.value = _filter.value.copy(selectedHsk = level)
    }

    fun selectTopic(topicId: Long?) {
        _filter.value = _filter.value.copy(selectedTopicId = topicId)
    }

    fun toggleFavoritesOnly() {
        _filter.value = _filter.value.copy(favoritesOnly = !_filter.value.favoritesOnly)
    }

    fun clearFilters() {
        _filter.value = VocabularyFilter()
    }

    fun saveVocabulary(vocabulary: Vocabulary) {
        viewModelScope.launch {
            if (vocabulary.vocabularyId == 0L) {
                repository.addVocabulary(vocabulary)
            } else {
                repository.updateVocabulary(vocabulary)
            }
        }
    }

    fun deleteVocabulary(vocabulary: Vocabulary) {
        viewModelScope.launch {
            repository.deleteVocabulary(vocabulary)
        }
    }

    fun toggleFavorite(vocabulary: Vocabulary) {
        viewModelScope.launch {
            repository.toggleVocabularyFavorite(vocabulary.vocabularyId, !vocabulary.isFavorite)
        }
    }

    fun addTopic(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addTopic(name, description)
        }
    }

    fun updateTopic(topic: Topic) {
        if (topic.topicName.isBlank()) return
        viewModelScope.launch {
            repository.updateTopic(topic)
        }
    }

    fun deleteTopic(topic: Topic) {
        viewModelScope.launch {
            if (_filter.value.selectedTopicId == topic.topicId) {
                _filter.value = _filter.value.copy(selectedTopicId = null)
            }
            repository.deleteTopic(topic)
        }
    }
}
