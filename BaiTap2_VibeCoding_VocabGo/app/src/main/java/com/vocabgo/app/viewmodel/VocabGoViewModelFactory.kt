package com.vocabgo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vocabgo.app.VocabGoApplication

class VocabGoViewModelFactory(
    private val app: VocabGoApplication
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(app.repository) as T
            modelClass.isAssignableFrom(VocabularyViewModel::class.java) ->
                VocabularyViewModel(app.repository) as T
            modelClass.isAssignableFrom(FlashcardViewModel::class.java) ->
                FlashcardViewModel(app.repository) as T
            modelClass.isAssignableFrom(QuizViewModel::class.java) ->
                QuizViewModel(app.repository) as T
            modelClass.isAssignableFrom(TranslationViewModel::class.java) ->
                TranslationViewModel(
                    vocabGoRepository = app.repository,
                    smartOnlineRepository = app.smartOnlineTranslationRepository,
                    offlineRepository = app.offlineTranslationRepository,
                    geminiRepository = app.geminiTranslationRepository
                ) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(app, app.repository, app.ttsManager) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
