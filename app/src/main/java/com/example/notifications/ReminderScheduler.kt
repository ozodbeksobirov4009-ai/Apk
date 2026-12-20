package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.IntizomRepository
import com.example.domain.TaskStatus
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {
    const val ACTION_TASK_PRE_REMINDER = "com.example.intizom.ACTION_TASK_PRE_REMINDER"
    const val ACTION_TASK_START = "com.example.intizom.ACTION_TASK_START"
    const val ACTION_TASK_LATE_CHECK = "com.example.intizom.ACTION_TASK_LATE_CHECK"
    const val ACTION_DAILY_REPORT = "com.example.intizom.ACTION_DAILY_REPORT"
    const val ACTION_WATER_REMINDER = "com.example.intizom.ACTION_WATER_REMINDER"

    const val EXTRA_TASK_ID = "task_id"
    const val EXTRA_TASK_TITLE = "task_title"
    const val EXTRA_TASK_CATEGORY = "task_category"
    const val EXTRA_NOTIFICATION_ID = "notification_id"

    suspend fun scheduleTodayReminders(
        context: Context,
        repository: IntizomRepository,
        waterEnabled: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val today = LocalDate.now()
        val tasks = repository.observeTasksForDate(today.toString()).first()
        val nowMillis = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()

        tasks.filter { it.status == TaskStatus.PENDING.name }.forEach { task ->
            val startTime = if (task.startMinutes >= 1440) {
                LocalTime.of(23, 55)
            } else {
                LocalTime.of(task.startMinutes / 60, task.startMinutes % 60)
            }
            val startDateTime = LocalDateTime.of(today, startTime)
            val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()

            // 1. 5 minutes before
            val preMillis = startMillis - 5 * 60_000L
            if (preMillis > nowMillis) {
                scheduleAlarm(
                    alarmManager,
                    context,
                    requestCode = (task.id * 10 + 1).toInt(),
                    triggerAtMillis = preMillis,
                    action = ACTION_TASK_PRE_REMINDER,
                    taskId = task.id,
                    taskTitle = task.title,
                    taskCategory = task.category
                )
            }

            // 2. Exact start time
            if (startMillis > nowMillis) {
                scheduleAlarm(
                    alarmManager,
                    context,
                    requestCode = (task.id * 10 + 2).toInt(),
                    triggerAtMillis = startMillis,
                    action = ACTION_TASK_START,
                    taskId = task.id,
                    taskTitle = task.title,
                    taskCategory = task.category
                )
            }

            // 3. Late penalty check 10 min after deadline
            val deadlineMinutes = if (task.endMinutes > task.startMinutes) task.endMinutes else task.startMinutes
            if (deadlineMinutes < 1440) {
                val deadlineTime = LocalTime.of(deadlineMinutes / 60, deadlineMinutes % 60)
                val lateMillis = LocalDateTime.of(today, deadlineTime)
                    .plusMinutes(10)
                    .atZone(zone)
                    .toInstant()
                    .toEpochMilli()
                if (lateMillis > nowMillis) {
                    scheduleAlarm(
                        alarmManager,
                        context,
                        requestCode = (task.id * 10 + 3).toInt(),
                        triggerAtMillis = lateMillis,
                        action = ACTION_TASK_LATE_CHECK,
                        taskId = task.id,
                        taskTitle = task.title,
                        taskCategory = task.category
                    )
                }
            }
        }

        // Daily 24:00 (23:55) Report reminder
        val reportMillis = LocalDateTime.of(today, LocalTime.of(23, 55))
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
        if (reportMillis > nowMillis) {
            scheduleAlarm(
                alarmManager,
                context,
                requestCode = 9900,
                triggerAtMillis = reportMillis,
                action = ACTION_DAILY_REPORT,
                taskId = -1L,
                taskTitle = "Kunlik hisobot",
                taskCategory = "REPORT"
            )
        }

        // Water reminders every 2 hours between 09:00 and 21:00
        if (waterEnabled) {
            val waterHours = listOf(9, 11, 13, 15, 17, 19, 21)
            waterHours.forEachIndexed { idx, hour ->
                val waterMillis = LocalDateTime.of(today, LocalTime.of(hour, 0))
                    .atZone(zone)
                    .toInstant()
                    .toEpochMilli()
                if (waterMillis > nowMillis) {
                    scheduleAlarm(
                        alarmManager,
                        context,
                        requestCode = 9500 + idx,
                        triggerAtMillis = waterMillis,
                        action = ACTION_WATER_REMINDER,
                        taskId = -1L,
                        taskTitle = "Suv ichish",
                        taskCategory = "WATER"
                    )
                }
            }
        }
    }

    private fun scheduleAlarm(
        alarmManager: AlarmManager,
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        action: String,
        taskId: Long,
        taskTitle: String,
        taskCategory: String
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, taskTitle)
            putExtra(EXTRA_TASK_CATEGORY, taskCategory)
            putExtra(EXTRA_NOTIFICATION_ID, requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }
}
