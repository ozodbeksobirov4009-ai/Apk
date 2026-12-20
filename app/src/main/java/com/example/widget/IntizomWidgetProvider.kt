package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.IntizomApplication
import com.example.MainActivity
import com.example.R
import com.example.domain.TaskStatus
import com.example.domain.formatTimeRange
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class IntizomWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgetsNow(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, IntizomWidgetProvider::class.java))
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                updateWidgetsNow(context, manager, ids)
            }
        }

        private suspend fun updateWidgetsNow(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val app = context.applicationContext as IntizomApplication
            val todayIso = LocalDate.now().toString()
            app.repository.ensureTasksForDate(LocalDate.now())
            val summary = app.database.dailySummaryDao().getSummaryForDateOnce(todayIso)
            val tasks = app.database.dailyTaskDao().getTasksForDateOnce(todayIso)
            val nextPending = tasks.firstOrNull { it.status == TaskStatus.PENDING.name }

            val score = summary?.totalDayScore ?: 0
            val percent = summary?.disciplinePercent ?: 0
            val scorePrefix = if (score >= 0) "+" else ""
            val nextText = if (nextPending != null) {
                "Keyingi: ${formatTimeRange(nextPending.startMinutes, nextPending.endMinutes)} — ${nextPending.title}"
            } else {
                "Barcha vazifalar yakunlandi! Barakalla!"
            }

            val launchIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_intizom).apply {
                    setTextViewText(R.id.widget_points, "$scorePrefix$score ball")
                    setTextViewText(R.id.widget_progress_text, "Bugungi intizom: $percent%")
                    setProgressBar(R.id.widget_progress_bar, 100, percent, false)
                    setTextViewText(R.id.widget_next_task, nextText)
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                }
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
