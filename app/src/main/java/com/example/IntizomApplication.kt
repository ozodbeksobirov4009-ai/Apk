package com.example

import android.app.Application
import com.example.data.IntizomRepository
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class IntizomApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { AppDatabase.getInstance(this) }
    val prefs by lazy { UserPreferencesDataStore(this) }
    val repository by lazy { IntizomRepository(database, prefs) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannels(this)
        applicationScope.launch {
            repository.initializeIfNeeded()
            val settings = prefs.settingsFlow.first()
            if (settings.notificationsEnabled) {
                ReminderScheduler.scheduleTodayReminders(
                    context = this@IntizomApplication,
                    repository = repository,
                    waterEnabled = settings.waterRemindersEnabled
                )
            }
        }
    }
}
