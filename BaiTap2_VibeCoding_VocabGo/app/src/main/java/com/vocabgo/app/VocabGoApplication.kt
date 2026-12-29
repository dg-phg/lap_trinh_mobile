package com.vocabgo.app

import android.app.Application
import com.vocabgo.app.data.local.database.DatabaseInitializer
import com.vocabgo.app.data.local.database.VocabGoDatabase
import com.vocabgo.app.data.repository.VocabGoRepository
import com.vocabgo.app.notification.ReminderScheduler
import com.vocabgo.app.speech.ChineseTtsManager
import com.vocabgo.app.translation.GeminiTranslationRepository
import com.vocabgo.app.translation.OfflineDemoTranslationRepository
import com.vocabgo.app.translation.SmartOnlineTranslationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class VocabGoApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: VocabGoDatabase by lazy { VocabGoDatabase.getInstance(this) }
    val repository: VocabGoRepository by lazy { VocabGoRepository(database) }
    val ttsManager: ChineseTtsManager by lazy { ChineseTtsManager(this) }
    val offlineTranslationRepository: OfflineDemoTranslationRepository by lazy {
        OfflineDemoTranslationRepository(repository)
    }
    val smartOnlineTranslationRepository: SmartOnlineTranslationRepository by lazy {
        SmartOnlineTranslationRepository(repository, offlineTranslationRepository)
    }
    val geminiTranslationRepository: GeminiTranslationRepository by lazy {
        GeminiTranslationRepository()
    }

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.ensureNotificationChannel(this)
        applicationScope.launch {
            DatabaseInitializer.ensureInitialized(this@VocabGoApplication, database)
            val settings = repository.getSettings()
            ttsManager.soundEnabled = settings.soundEnabled
            if (settings.reminderEnabled) {
                ReminderScheduler.scheduleDailyReminder(
                    this@VocabGoApplication,
                    settings.reminderHour,
                    settings.reminderMinute
                )
            }
        }
    }
}
