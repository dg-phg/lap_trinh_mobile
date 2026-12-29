package com.vocabgo.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey
    val settingId: Int = 1,
    val userName: String = "Người học VocabGo",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val dailyWordGoal: Int = 10,
    val selectedHskLevel: Int = 1,
    val soundEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false
)
