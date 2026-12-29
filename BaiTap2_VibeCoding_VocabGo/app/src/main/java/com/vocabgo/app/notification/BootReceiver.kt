package com.vocabgo.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.vocabgo.app.data.local.database.VocabGoDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = VocabGoDatabase.getInstance(context)
                val settings = db.appSettingsDao().getSettings()
                if (settings != null && settings.reminderEnabled) {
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
