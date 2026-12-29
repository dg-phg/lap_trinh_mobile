package com.vocabgo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vocabgo.app.ui.navigation.VocabGoAppScaffold
import com.vocabgo.app.ui.theme.VocabGoTheme
import com.vocabgo.app.viewmodel.DashboardViewModel
import com.vocabgo.app.viewmodel.FlashcardViewModel
import com.vocabgo.app.viewmodel.ProfileViewModel
import com.vocabgo.app.viewmodel.QuizViewModel
import com.vocabgo.app.viewmodel.TranslationViewModel
import com.vocabgo.app.viewmodel.VocabGoViewModelFactory
import com.vocabgo.app.viewmodel.VocabularyViewModel

class MainActivity : ComponentActivity() {

    private val vocabGoApp: VocabGoApplication
        get() = application as VocabGoApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = VocabGoViewModelFactory(vocabGoApp)
        val dashboardViewModel = ViewModelProvider(this, factory)[DashboardViewModel::class.java]
        val vocabularyViewModel = ViewModelProvider(this, factory)[VocabularyViewModel::class.java]
        val flashcardViewModel = ViewModelProvider(this, factory)[FlashcardViewModel::class.java]
        val quizViewModel = ViewModelProvider(this, factory)[QuizViewModel::class.java]
        val translationViewModel = ViewModelProvider(this, factory)[TranslationViewModel::class.java]
        val profileViewModel = ViewModelProvider(this, factory)[ProfileViewModel::class.java]

        setContent {
            val settings by profileViewModel.settings.collectAsStateWithLifecycle()
            VocabGoTheme(darkTheme = settings.darkModeEnabled) {
                VocabGoAppScaffold(
                    dashboardViewModel = dashboardViewModel,
                    vocabularyViewModel = vocabularyViewModel,
                    flashcardViewModel = flashcardViewModel,
                    quizViewModel = quizViewModel,
                    translationViewModel = translationViewModel,
                    profileViewModel = profileViewModel,
                    ttsManager = vocabGoApp.ttsManager
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        vocabGoApp.ttsManager.stop()
    }
}
