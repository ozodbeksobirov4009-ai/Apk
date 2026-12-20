package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.IntizomApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as IntizomApplication
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.repository.initializeIfNeeded()
                val settings = app.prefs.settingsFlow.first()
                if (settings.notificationsEnabled) {
                    ReminderScheduler.scheduleTodayReminders(
                        context = context,
                        repository = app.repository,
                        waterEnabled = settings.waterRemindersEnabled
                    )
                }
            } finally {
                pending.finish()
            }
        }
    }
}
