package com.vocabgo.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.vocabgo.app.data.local.database.VocabGoDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = VocabGoDatabase.getInstance(context)
                val settings = db.appSettingsDao().getSettings()
                if (settings != null && settings.reminderEnabled) {
                    ReminderScheduler.showReminderNotification(context, settings.dailyWordGoal)
                    // Đặt lại cho ngày hôm sau
                    ReminderScheduler.scheduleDailyReminder(
                        context = context,
                        hour = settings.reminderHour,
                        minute = settings.reminderMinute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
