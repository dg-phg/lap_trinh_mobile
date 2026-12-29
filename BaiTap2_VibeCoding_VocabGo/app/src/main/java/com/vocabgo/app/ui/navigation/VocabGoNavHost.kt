package com.vocabgo.app.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vocabgo.app.speech.ChineseTtsManager
import com.vocabgo.app.widget.VocabNoteWidgetProvider
import com.vocabgo.app.ui.screens.DashboardScreen
import com.vocabgo.app.ui.screens.FlashcardScreen
import com.vocabgo.app.ui.screens.ProfileScreen
import com.vocabgo.app.ui.screens.QuizScreen
import com.vocabgo.app.ui.screens.SavedSentencesScreen
import com.vocabgo.app.ui.screens.SplashScreen
import com.vocabgo.app.ui.screens.StatisticsScreen
import com.vocabgo.app.ui.screens.TopicManagementScreen
import com.vocabgo.app.ui.screens.TranslationScreen
import com.vocabgo.app.ui.screens.VocabularyScreen
import com.vocabgo.app.viewmodel.DashboardViewModel
import com.vocabgo.app.viewmodel.FlashcardViewModel
import com.vocabgo.app.viewmodel.ProfileViewModel
import com.vocabgo.app.viewmodel.QuizViewModel
import com.vocabgo.app.viewmodel.TranslationViewModel
import com.vocabgo.app.viewmodel.VocabularyViewModel
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val DASHBOARD = "dashboard"
    const val VOCABULARY = "vocabulary"
    const val FLASHCARD = "flashcard"
    const val TRANSLATION = "translation"
    const val PROFILE = "profile"
    const val QUIZ = "quiz"
    const val TOPICS = "topics"
    const val SAVED_SENTENCES = "saved_sentences"
    const val STATISTICS = "statistics"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Routes.DASHBOARD, "Trang chủ", Icons.Rounded.Home),
    BottomTab(Routes.VOCABULARY, "Từ vựng", Icons.AutoMirrored.Rounded.MenuBook),
    BottomTab(Routes.FLASHCARD, "Flashcard", Icons.Rounded.Style),
    BottomTab(Routes.TRANSLATION, "Dịch câu", Icons.Rounded.Translate),
    BottomTab(Routes.PROFILE, "Cá nhân", Icons.Rounded.Person)
)

@Composable
fun VocabGoAppScaffold(
    dashboardViewModel: DashboardViewModel,
    vocabularyViewModel: VocabularyViewModel,
    flashcardViewModel: FlashcardViewModel,
    quizViewModel: QuizViewModel,
    translationViewModel: TranslationViewModel,
    profileViewModel: ProfileViewModel,
    ttsManager: ChineseTtsManager
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val ttsState by ttsManager.state.collectAsStateWithLifecycle()

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    val speakText: (String) -> Unit = { text ->
        val err = ttsManager.speak(text)
        if (err != null) showMessage(err)
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.DASHBOARD) {
                val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()
                DashboardScreen(
                    state = state,
                    onStartFlashcard = { navigateToTab(Routes.FLASHCARD) },
                    onStartFlashcardByHsk = { level ->
                        flashcardViewModel.startForHskLevel(level)
                        navigateToTab(Routes.FLASHCARD)
                    },
                    onStartQuiz = { navController.navigate(Routes.QUIZ) },
                    onOpenTranslation = { navigateToTab(Routes.TRANSLATION) },
                    onOpenStatistics = { navController.navigate(Routes.STATISTICS) },
                    onOpenTopics = { navController.navigate(Routes.TOPICS) },
                    onTopicClick = { topicId ->
                        vocabularyViewModel.selectTopic(topicId)
                        navigateToTab(Routes.VOCABULARY)
                    }
                )
            }

            composable(Routes.VOCABULARY) {
                val state by vocabularyViewModel.uiState.collectAsStateWithLifecycle()
                VocabularyScreen(
                    state = state,
                    isSpeaking = ttsState.isSpeaking,
                    onSearchChange = vocabularyViewModel::updateSearchQuery,
                    onSelectHsk = vocabularyViewModel::selectHsk,
                    onSelectTopic = vocabularyViewModel::selectTopic,
                    onToggleFavoritesOnly = vocabularyViewModel::toggleFavoritesOnly,
                    onClearFilters = vocabularyViewModel::clearFilters,
                    onSaveVocabulary = { vocab ->
                        vocabularyViewModel.saveVocabulary(vocab)
                        showMessage("Đã lưu từ vựng \"${vocab.chineseWord}\".")
                    },
                    onDeleteVocabulary = { vocab ->
                        vocabularyViewModel.deleteVocabulary(vocab)
                        showMessage("Đã xóa từ vựng \"${vocab.chineseWord}\".")
                    },
                    onToggleFavorite = vocabularyViewModel::toggleFavorite,
                    onSpeak = speakText,
                    onStopSpeak = ttsManager::stop,
                    onPinWordToWidget = { vocab ->
                        VocabNoteWidgetProvider.pinSpecificWord(context, vocab)
                        val pinned = VocabNoteWidgetProvider.requestPinWidget(context)
                        showMessage(
                            if (pinned) "Đã chọn \"${vocab.chineseWord}\" lên ghi chú màn hình chính!"
                            else "Đã ghim \"${vocab.chineseWord}\". Hãy chạm giữ màn hình chính > Tiện ích > VocabGo để hiển thị."
                        )
                    },
                    onOpenTopics = { navController.navigate(Routes.TOPICS) },
                    onOpenQuiz = { navController.navigate(Routes.QUIZ) }
                )
            }

            composable(Routes.FLASHCARD) {
                val state by flashcardViewModel.uiState.collectAsStateWithLifecycle()
                FlashcardScreen(
                    state = state,
                    isSpeaking = ttsState.isSpeaking,
                    onFlip = flashcardViewModel::flipCard,
                    onNext = flashcardViewModel::nextCard,
                    onPrevious = flashcardViewModel::previousCard,
                    onShuffle = flashcardViewModel::shuffleCards,
                    onMarkRemembered = { flashcardViewModel.markCurrentCard(true) },
                    onMarkForgot = { flashcardViewModel.markCurrentCard(false) },
                    onSelectFilterMode = flashcardViewModel::setFilterMode,
                    onSelectTopic = flashcardViewModel::setTopicFilter,
                    onSelectHsk = flashcardViewModel::setHskFilter,
                    onRestart = flashcardViewModel::restartSession,
                    onSpeak = speakText,
                    onStopSpeak = ttsManager::stop
                )
            }

            composable(Routes.TRANSLATION) {
                val state by translationViewModel.uiState.collectAsStateWithLifecycle()
                val saved by translationViewModel.savedSentences.collectAsStateWithLifecycle()
                TranslationScreen(
                    state = state,
                    savedCount = saved.size,
                    isSpeaking = ttsState.isSpeaking,
                    onInputChange = translationViewModel::updateInput,
                    onClearInput = translationViewModel::clearInput,
                    onPickSuggestion = translationViewModel::pickSuggestion,
                    onSwapDirection = translationViewModel::swapDirection,
                    onSelectMode = translationViewModel::selectMode,
                    onTranslate = translationViewModel::translate,
                    onPickSample = translationViewModel::fillSampleAndTranslate,
                    onToggleAnalysis = translationViewModel::toggleAnalysisPanel,
                    onSaveSentence = {
                        translationViewModel.saveCurrentSentence()
                        showMessage("Đã lưu câu dịch vào bộ sưu tập.")
                    },
                    onSpeak = speakText,
                    onStopSpeak = ttsManager::stop,
                    onCopied = { showMessage("Đã sao chép bản dịch.") },
                    onVoiceError = { err -> showMessage(err) },
                    onOpenSavedSentences = { navController.navigate(Routes.SAVED_SENTENCES) }
                )
            }

            composable(Routes.PROFILE) {
                val settings by profileViewModel.settings.collectAsStateWithLifecycle()
                val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
                val saved by translationViewModel.savedSentences.collectAsStateWithLifecycle()
                ProfileScreen(
                    settings = settings,
                    totalWords = dashboardState.totalWords,
                    masteredWords = dashboardState.masteredWords,
                    savedSentencesCount = saved.size,
                    onUpdateUserName = {
                        profileViewModel.updateUserName(it)
                        showMessage("Đã cập nhật tên người học.")
                    },
                    onUpdateDailyGoal = profileViewModel::updateDailyWordGoal,
                    onUpdateHskLevel = profileViewModel::updateSelectedHskLevel,
                    onUpdateSound = profileViewModel::updateSoundEnabled,
                    onUpdateDarkMode = profileViewModel::updateDarkMode,
                    onUpdateReminder = { enabled, hour, minute ->
                        profileViewModel.updateReminder(enabled, hour, minute)
                        val msg = if (enabled) {
                            "Đã bật nhắc học lúc %02d:%02d mỗi ngày.".format(hour, minute)
                        } else {
                            "Đã tắt thông báo nhắc học."
                        }
                        showMessage(msg)
                    },
                    onSendTestNotification = {
                        val ok = profileViewModel.sendTestNotification()
                        showMessage(
                            if (ok) "Đã gửi thông báo nhắc học thử nghiệm."
                            else "Vui lòng cấp quyền Thông báo để nhận nhắc nhở."
                        )
                    },
                    onPinHomeWidget = {
                        val pinned = VocabNoteWidgetProvider.requestPinWidget(context)
                        showMessage(
                            if (pinned) "Chọn 'Thêm vào màn hình chính' để ghim ghi chú từ mới VocabGo."
                            else "Hãy chạm giữ màn hình chính > Tiện ích > chọn 'VocabGo – Ghi chú từ mới'."
                        )
                    },
                    onOpenStatistics = { navController.navigate(Routes.STATISTICS) },
                    onOpenSavedSentences = { navController.navigate(Routes.SAVED_SENTENCES) },
                    onOpenTopics = { navController.navigate(Routes.TOPICS) }
                )
            }

            composable(Routes.QUIZ) {
                val state by quizViewModel.uiState.collectAsStateWithLifecycle()
                QuizScreen(
                    state = state,
                    isSpeaking = ttsState.isSpeaking,
                    onSelectType = quizViewModel::selectType,
                    onSelectHskLevel = quizViewModel::selectHskLevel,
                    onSelectCount = quizViewModel::selectQuestionCount,
                    onStart = quizViewModel::startQuiz,
                    onSelectAnswer = quizViewModel::selectAnswer,
                    onNext = quizViewModel::nextQuestion,
                    onRestart = quizViewModel::startQuiz,
                    onBackToSetup = quizViewModel::resetToSetup,
                    onSpeak = speakText,
                    onStopSpeak = ttsManager::stop,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.TOPICS) {
                val state by vocabularyViewModel.uiState.collectAsStateWithLifecycle()
                TopicManagementScreen(
                    topics = state.topics,
                    onAddTopic = { name, desc ->
                        vocabularyViewModel.addTopic(name, desc)
                        showMessage("Đã thêm chủ đề \"$name\".")
                    },
                    onUpdateTopic = { topic ->
                        vocabularyViewModel.updateTopic(topic)
                        showMessage("Đã cập nhật chủ đề \"${topic.topicName}\".")
                    },
                    onDeleteTopic = { topic ->
                        vocabularyViewModel.deleteTopic(topic)
                        showMessage("Đã xóa chủ đề \"${topic.topicName}\".")
                    },
                    onOpenTopicVocabs = { topicId ->
                        vocabularyViewModel.selectTopic(topicId)
                        navigateToTab(Routes.VOCABULARY)
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SAVED_SENTENCES) {
                val saved by translationViewModel.savedSentences.collectAsStateWithLifecycle()
                SavedSentencesScreen(
                    sentences = saved,
                    isSpeaking = ttsState.isSpeaking,
                    onToggleFavorite = translationViewModel::toggleSavedSentenceFavorite,
                    onDelete = {
                        translationViewModel.deleteSavedSentence(it)
                        showMessage("Đã xóa câu đã lưu.")
                    },
                    onSpeak = speakText,
                    onStopSpeak = ttsManager::stop,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.STATISTICS) {
                val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()
                StatisticsScreen(
                    state = state,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
