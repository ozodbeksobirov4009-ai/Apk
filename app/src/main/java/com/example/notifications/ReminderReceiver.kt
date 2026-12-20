package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.IntizomApplication
import com.example.domain.TaskCategory
import com.example.domain.TaskStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as IntizomApplication
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.prefs.settingsFlow.first()
                if (!settings.notificationsEnabled) return@launch

                val action = intent.action ?: return@launch
                val taskId = intent.getLongExtra(ReminderScheduler.EXTRA_TASK_ID, -1L)
                val taskTitle = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_TITLE) ?: "Vazifa"
                val categoryStr = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_CATEGORY) ?: TaskCategory.CUSTOM.name
                val category = runCatching { TaskCategory.valueOf(categoryStr) }.getOrDefault(TaskCategory.CUSTOM)
                val notifId = intent.getIntExtra(ReminderScheduler.EXTRA_NOTIFICATION_ID, 1001)

                when (action) {
                    ReminderScheduler.ACTION_TASK_PRE_REMINDER -> {
                        val task = if (taskId > 0) app.database.dailyTaskDao().getTaskById(taskId) else null
                        if (task == null || task.status == TaskStatus.PENDING.name) {
                            NotificationHelper.showTaskReminder(
                                context = context,
                                prefs = app.prefs,
                                notificationId = notifId,
                                taskTitle = taskTitle,
                                category = category,
                                isFiveMinutesBefore = true
                            )
                        }
                    }
                    ReminderScheduler.ACTION_TASK_START -> {
                        val task = if (taskId > 0) app.database.dailyTaskDao().getTaskById(taskId) else null
                        if (task == null || task.status == TaskStatus.PENDING.name) {
                            NotificationHelper.showTaskReminder(
                                context = context,
                                prefs = app.prefs,
                                notificationId = notifId,
                                taskTitle = taskTitle,
                                category = category,
                                isFiveMinutesBefore = false
                            )
                        }
                    }
                    ReminderScheduler.ACTION_TASK_LATE_CHECK -> {
                        val task = if (taskId > 0) app.database.dailyTaskDao().getTaskById(taskId) else null
                        if (task != null && task.status == TaskStatus.PENDING.name) {
                            NotificationHelper.showPenaltyWarning(
                                context = context,
                                prefs = app.prefs,
                                notificationId = notifId,
                                taskTitle = task.title,
                                penaltyPoints = 10
                            )
                        }
                    }
                    ReminderScheduler.ACTION_DAILY_REPORT -> {
                        NotificationHelper.showReportReminder(context, app.prefs)
                    }
                    ReminderScheduler.ACTION_WATER_REMINDER -> {
                        if (settings.waterRemindersEnabled) {
                            NotificationHelper.showWaterReminder(context, app.prefs, notifId)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
