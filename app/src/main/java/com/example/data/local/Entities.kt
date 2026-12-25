package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "schedule_templates")
data class ScheduleTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: Int, // 1 = Monday .. 7 = Sunday
    val title: String,
    val startMinutes: Int, // 0..1440
    val endMinutes: Int,   // 0..1440 (== startMinutes for single time point)
    val basePoints: Int,
    val category: String,
    val isEnabled: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(tableName = "day_notes")
data class DayNoteEntity(
    @PrimaryKey val dayOfWeek: Int, // 1..7
    val note: String
)

@Entity(
    tableName = "daily_task_records",
    indices = [Index(value = ["dateIso"])]
)
data class DailyTaskRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String, // yyyy-MM-dd
    val templateId: Long,
    val title: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val basePoints: Int,
    val category: String,
    val status: String, // TaskStatus name
    val completedAtMinutes: Int? = null,
    val pointsEarned: Int = 0,
    val penaltyPoints: Int = 0,
    val delayMinutes: Int = 0
)

@Entity(tableName = "daily_summaries")
data class DailySummaryEntity(
    @PrimaryKey val dateIso: String,
    val morningGoal: String = "",
    val totalTasks: Int = 0,
    val completedOnTime: Int = 0,
    val completedLate: Int = 0,
    val skipped: Int = 0,
    val baseEarned: Int = 0,
    val penalties: Int = 0,
    val dailyBonusAwarded: Int = 0,
    val totalDayScore: Int = 0,
    val disciplinePercent: Int = 0,
    val waterGlasses: Int = 0
)

@Entity(tableName = "daily_reports")
data class DailyReportEntity(
    @PrimaryKey val dateIso: String,
    val qHowWasDay: String,
    val qWhatWentWell: String,
    val qWhatToImprove: String,
    val qTomorrowGoal: String,
    val mood: String, // MoodType name
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "earned_badges")
data class EarnedBadgeEntity(
    @PrimaryKey val badgeId: String,
    val unlockedAtMillis: Long = System.currentTimeMillis(),
    val unlockedDateIso: String
)

@Entity(tableName = "bonus_history")
data class BonusHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bonusType: String, // WEEKLY_100, MONTHLY_90
    val periodKey: String, // e.g. 2026-W47 or 2026-11
    val points: Int,
    val awardedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "self_control_logs",
    indices = [Index(value = ["dateIso"])]
)
data class SelfControlLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val type: String, // SelfControlType name
    val note: String,
    val pointsDelta: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)
