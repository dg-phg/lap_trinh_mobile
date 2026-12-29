package com.vocabgo.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabgo.app.data.local.entity.AppSettings
import com.vocabgo.app.data.repository.VocabGoRepository
import com.vocabgo.app.notification.ReminderScheduler
import com.vocabgo.app.speech.ChineseTtsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val appContext: Context,
    private val repository: VocabGoRepository,
    private val ttsManager: ChineseTtsManager
) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.observeSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    fun updateUserName(name: String) {
        val clean = name.trim().ifBlank { "Người học VocabGo" }
        saveSettings(settings.value.copy(userName = clean))
    }

    fun updateDailyWordGoal(goal: Int) {
        val bounded = goal.coerceIn(5, 100)
        saveSettings(settings.value.copy(dailyWordGoal = bounded))
    }

    fun updateSelectedHskLevel(level: Int) {
        val bounded = level.coerceIn(1, 6)
        saveSettings(settings.value.copy(selectedHskLevel = bounded))
    }

    fun updateSoundEnabled(enabled: Boolean) {
        ttsManager.soundEnabled = enabled
        if (!enabled) ttsManager.stop()
        saveSettings(settings.value.copy(soundEnabled = enabled))
    }

    fun updateDarkMode(enabled: Boolean) {
        saveSettings(settings.value.copy(darkModeEnabled = enabled))
    }

    fun updateReminder(enabled: Boolean, hour: Int = settings.value.reminderHour, minute: Int = settings.value.reminderMinute) {
        val updated = settings.value.copy(
            reminderEnabled = enabled,
            reminderHour = hour,
            reminderMinute = minute
        )
        saveSettings(updated)
        if (enabled) {
            ReminderScheduler.scheduleDailyReminder(appContext, hour, minute)
        } else {
            ReminderScheduler.cancelDailyReminder(appContext)
        }
    }

    fun sendTestNotification(): Boolean {
        return ReminderScheduler.showReminderNotification(appContext, settings.value.dailyWordGoal)
    }

    private fun saveSettings(updated: AppSettings) {
        viewModelScope.launch {
            repository.updateSettings(updated)
        }
    }
}
