package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.UserPreferencesDataStore
import com.example.domain.QuotesAndMessages
import com.example.domain.TaskCategory
import kotlinx.coroutines.runBlocking
import java.time.DayOfWeek
import java.time.LocalDate

object NotificationHelper {
    const val CHANNEL_TASKS = "intizom_tasks"
    const val CHANNEL_PENALTIES = "intizom_penalties"
    const val CHANNEL_WATER = "intizom_water"
    const val CHANNEL_REPORT = "intizom_report"

    const val EXTRA_OPEN_TAB = "open_tab"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_TASKS,
                    "Kunlik vazifalar eslatmasi",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Vazifadan 5 daqiqa oldin va o'z vaqtida eslatmalar" },
                NotificationChannel(
                    CHANNEL_PENALTIES,
                    "Kechikish va jarimalar",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Vazifa kechiktirilganda ogohlantirish" },
                NotificationChannel(
                    CHANNEL_WATER,
                    "Suv ichish eslatmasi",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Kun davomida suv ichish eslatmalari" },
                NotificationChannel(
                    CHANNEL_REPORT,
                    "Kunlik hisobot",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "24:00 da kunlik hisobot eslatmasi" }
            )
            nm.createNotificationChannels(channels)
        }
    }

    private fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun showTaskReminder(
        context: Context,
        prefs: UserPreferencesDataStore,
        notificationId: Int,
        taskTitle: String,
        category: TaskCategory,
        isFiveMinutesBefore: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        val isSunday = LocalDate.now().dayOfWeek == DayOfWeek.SUNDAY
        val pool = QuotesAndMessages.messagesForCategory(category, isSunday)
        val key = "task_${category.name}_${if (isSunday) "sun" else "wk"}"
        val body = runBlocking {
            val lastIdx = prefs.getLastMessageIndex(key)
            val (msg, newIdx) = QuotesAndMessages.pickNonRepeatingMessage(pool, lastIdx)
            prefs.saveLastMessageIndex(key, newIdx)
            msg
        }

        val title = if (isFiveMinutesBefore) {
            "⏰ 5 daqiqadan so'ng: $taskTitle"
        } else {
            "🔔 Hozir boshlang: $taskTitle"
        }

        val openTab = if (category == TaskCategory.REPORT) "report" else "home"
        val channel = if (category == TaskCategory.REPORT) CHANNEL_REPORT else CHANNEL_TASKS

        postNotification(context, notificationId, channel, title, body, openTab)
    }

    fun showPenaltyWarning(
        context: Context,
        prefs: UserPreferencesDataStore,
        notificationId: Int,
        taskTitle: String,
        penaltyPoints: Int
    ) {
        if (!hasNotificationPermission(context)) return
        val body = runBlocking {
            val lastIdx = prefs.getLastMessageIndex("penalty")
            val (msg, newIdx) = QuotesAndMessages.pickPenaltyMessage(penaltyPoints, lastIdx)
            prefs.saveLastMessageIndex("penalty", newIdx)
            msg
        }
        val title = "⚠️ Kechikdingiz ($taskTitle)! Jarima: -$penaltyPoints ball"
        postNotification(context, notificationId, CHANNEL_PENALTIES, title, body, "home")
    }

    fun showReportReminder(context: Context, prefs: UserPreferencesDataStore) {
        if (!hasNotificationPermission(context)) return
        val pool = QuotesAndMessages.messagesForCategory(TaskCategory.REPORT, false)
        val body = runBlocking {
            val lastIdx = prefs.getLastMessageIndex("report_24")
            val (msg, newIdx) = QuotesAndMessages.pickNonRepeatingMessage(pool, lastIdx)
            prefs.saveLastMessageIndex("report_24", newIdx)
            msg
        }
        postNotification(
            context,
            9900,
            CHANNEL_REPORT,
            "📝 Kunlik hisobot vaqti keldi",
            body,
            "report"
        )
    }

    fun showWaterReminder(context: Context, prefs: UserPreferencesDataStore, id: Int) {
        if (!hasNotificationPermission(context)) return
        val body = runBlocking {
            val lastIdx = prefs.getLastMessageIndex("water")
            val (msg, newIdx) = QuotesAndMessages.pickWaterMessage(lastIdx)
            prefs.saveLastMessageIndex("water", newIdx)
            msg
        }
        postNotification(
            context,
            id,
            CHANNEL_WATER,
            "💧 Suv ichish eslatmasi",
            body,
            "home"
        )
    }

    fun showYouTubeBlockedWarning(
        context: Context,
        reason: String,
        penaltyPoints: Int,
        isAdultSite: Boolean = false
    ) {
        if (!hasNotificationPermission(context)) return
        val title = if (isAdultSite) {
            "🔞 18+ sayt bloklandi! Jarima: -$penaltyPoints ball"
        } else {
            "🚫 YouTube bloklandi! Jarima: -$penaltyPoints ball"
        }
        val body = if (isAdultSite) {
            "$reason. 18+ saytlarga himoya doimiy yoqilgan: sahifa yopildi va -$penaltyPoints ball chegirildi. O'zingizni va vaqtingizni asrang!"
        } else {
            "$reason. Intizom uchun YouTube yopildi va -$penaltyPoints ball chegirildi. Vazifangizga qayting!"
        }
        postNotification(
            context = context,
            notificationId = if (isAdultSite) 9951 else 9950,
            channelId = CHANNEL_PENALTIES,
            title = title,
            body = body,
            openTab = "home"
        )
    }

    private fun postNotification(
        context: Context,
        notificationId: Int,
        channelId: String,
        title: String,
        body: String,
        openTab: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, openTab)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
