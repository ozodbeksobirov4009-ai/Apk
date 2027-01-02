package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.AppSettingsPrefs
import com.example.data.local.BonusHistoryEntity
import com.example.data.local.DailyReportEntity
import com.example.data.local.DailySummaryEntity
import com.example.data.local.DailyTaskRecordEntity
import com.example.data.local.DayNoteEntity
import com.example.data.local.EarnedBadgeEntity
import com.example.data.local.ScheduleTemplateEntity
import com.example.data.local.SeedScheduleFactory
import com.example.data.local.SelfControlLogEntity
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.UserProfilePrefs
import com.example.domain.AppBadges
import com.example.domain.CompletionResult
import com.example.domain.MonthlyReportSummary
import com.example.domain.MoodType
import com.example.domain.ScoringEngine
import com.example.domain.SelfControlType
import com.example.domain.SoundPreference
import com.example.domain.TaskCategory
import com.example.domain.TaskStatus
import com.example.domain.ThemePreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

class IntizomRepository(
    private val db: AppDatabase,
    val prefs: UserPreferencesDataStore
) {
    private val templateDao = db.scheduleTemplateDao()
    private val dayNoteDao = db.dayNoteDao()
    private val dailyTaskDao = db.dailyTaskDao()
    private val dailySummaryDao = db.dailySummaryDao()
    private val dailyReportDao = db.dailyReportDao()
    private val badgeAndBonusDao = db.badgeAndBonusDao()
    private val selfControlDao = db.selfControlDao()

    val profileFlow: Flow<UserProfilePrefs> = prefs.profileFlow
    val settingsFlow: Flow<AppSettingsPrefs> = prefs.settingsFlow
    val allSummariesFlow: Flow<List<DailySummaryEntity>> = dailySummaryDao.observeAllSummaries()
    val allReportsFlow: Flow<List<DailyReportEntity>> = dailyReportDao.observeAllReports()
    val earnedBadgesFlow: Flow<List<EarnedBadgeEntity>> = badgeAndBonusDao.observeBadges()
    val bonusHistoryFlow: Flow<List<BonusHistoryEntity>> = badgeAndBonusDao.observeBonuses()
    val allSelfControlLogsFlow: Flow<List<SelfControlLogEntity>> = selfControlDao.observeAllLogs()

    fun observeSelfControlLogsForDate(dateIso: String): Flow<List<SelfControlLogEntity>> =
        selfControlDao.observeLogsForDate(dateIso)

    val totalPointsFlow: Flow<Int> = combine(
        dailySummaryDao.observeAllSummaries(),
        badgeAndBonusDao.observeTotalBonusPoints(),
        selfControlDao.observeTotalDelta()
    ) { summaries, bonusPoints, selfControlDelta ->
        (summaries.sumOf { it.totalDayScore } + bonusPoints + selfControlDelta).coerceAtLeast(0)
    }

    fun observeTemplatesForDay(dayOfWeek: Int): Flow<List<ScheduleTemplateEntity>> =
        templateDao.observeTemplatesForDay(dayOfWeek)

    fun observeNoteForDay(dayOfWeek: Int): Flow<DayNoteEntity?> =
        dayNoteDao.observeNoteForDay(dayOfWeek)

    fun observeTasksForDate(dateIso: String): Flow<List<DailyTaskRecordEntity>> =
        dailyTaskDao.observeTasksForDate(dateIso)

    fun observeSummaryForDate(dateIso: String): Flow<DailySummaryEntity?> =
        dailySummaryDao.observeSummaryForDate(dateIso)

    fun observeReportForDate(dateIso: String): Flow<DailyReportEntity?> =
        dailyReportDao.observeReportForDate(dateIso)

    suspend fun initializeIfNeeded() = withContext(Dispatchers.IO) {
        prefs.ensureInitialDatesSet()
        if (templateDao.getCount() == 0) {
            templateDao.insertAll(SeedScheduleFactory.buildDefaultTemplates())
            dayNoteDao.insertAll(SeedScheduleFactory.buildDefaultDayNotes())
        }
        ensureTasksForDate(LocalDate.now())
    }

    suspend fun ensureTasksForDate(date: LocalDate) = withContext(Dispatchers.IO) {
        val dateIso = date.toString()
        val existing = dailyTaskDao.getTasksForDateOnce(dateIso)
        if (existing.isEmpty()) {
            val templates = templateDao.getEnabledTemplatesForDay(date.dayOfWeek.value)
            if (templates.isNotEmpty()) {
                val records = templates.map { t ->
                    DailyTaskRecordEntity(
                        dateIso = dateIso,
                        templateId = t.id,
                        title = t.title,
                        startMinutes = t.startMinutes,
                        endMinutes = t.endMinutes,
                        basePoints = t.basePoints,
                        category = t.category,
                        status = TaskStatus.PENDING.name
                    )
                }
                dailyTaskDao.insertAll(records)
            }
        }
        recomputeDailySummary(dateIso)
    }

    suspend fun completeTask(taskId: Long): CompletionResult = withContext(Dispatchers.IO) {
        val task = dailyTaskDao.getTaskById(taskId) ?: return@withContext ScoringEngine.evaluateSkip()
        val now = LocalTime.now()
        val nowMinutes = now.hour * 60 + now.minute
        val result = ScoringEngine.evaluateCompletion(
            startMinutes = task.startMinutes,
            endMinutes = task.endMinutes,
            basePoints = task.basePoints,
            currentMinutesOfDay = nowMinutes
        )
        dailyTaskDao.update(
            task.copy(
                status = result.status.name,
                completedAtMinutes = nowMinutes,
                pointsEarned = result.pointsEarned,
                penaltyPoints = result.penaltyPoints,
                delayMinutes = result.delayMinutes
            )
        )
        recomputeDailySummary(task.dateIso)
        evaluateBadgesAndPeriodBonuses(LocalDate.parse(task.dateIso))
        result
    }

    suspend fun undoTaskToPending(taskId: Long) = withContext(Dispatchers.IO) {
        val task = dailyTaskDao.getTaskById(taskId) ?: return@withContext
        dailyTaskDao.update(
            task.copy(
                status = TaskStatus.PENDING.name,
                completedAtMinutes = null,
                pointsEarned = 0,
                penaltyPoints = 0,
                delayMinutes = 0
            )
        )
        recomputeDailySummary(task.dateIso)
    }

    suspend fun skipTask(taskId: Long, reason: String = ""): CompletionResult = withContext(Dispatchers.IO) {
        val task = dailyTaskDao.getTaskById(taskId) ?: return@withContext ScoringEngine.evaluateSkip()
        val result = ScoringEngine.evaluateSkip()
        val now = LocalTime.now()
        dailyTaskDao.update(
            task.copy(
                status = result.status.name,
                completedAtMinutes = now.hour * 60 + now.minute,
                pointsEarned = 0,
                penaltyPoints = result.penaltyPoints,
                delayMinutes = result.delayMinutes
            )
        )
        if (reason.isNotBlank()) {
            selfControlDao.insert(
                SelfControlLogEntity(
                    dateIso = task.dateIso,
                    type = SelfControlType.SKIP_REASON.name,
                    note = "${task.title}: ${reason.trim()}",
                    pointsDelta = 0
                )
            )
        }
        recomputeDailySummary(task.dateIso)
        result
    }

    suspend fun logSelfControl(
        dateIso: String,
        type: SelfControlType,
        note: String = ""
    ): Int = withContext(Dispatchers.IO) {
        selfControlDao.insert(
            SelfControlLogEntity(
                dateIso = dateIso,
                type = type.name,
                note = note.trim().ifBlank { type.titleUz },
                pointsDelta = type.pointsDelta
            )
        )
        val allLogs = selfControlDao.getAllLogsOnce()
        val positiveCount = allLogs.count {
            it.type == SelfControlType.PHONE_AWAY.name || it.type == SelfControlType.BEAT_LAZINESS.name
        }
        if (positiveCount >= 10) {
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.SELF_CONTROL.id, System.currentTimeMillis(), dateIso)
            )
        }
        evaluateBadgesAndPeriodBonuses(LocalDate.parse(dateIso))
        type.pointsDelta
    }

    suspend fun recordFocusSessionCompleted(taskTitle: String): Int = withContext(Dispatchers.IO) {
        val totalSessions = prefs.incrementFocusSessions()
        val todayIso = LocalDate.now().toString()
        val bonusPoints = 10
        selfControlDao.insert(
            SelfControlLogEntity(
                dateIso = todayIso,
                type = SelfControlType.BEAT_LAZINESS.name,
                note = "Fokus sessiyasi: ${taskTitle.trim().ifBlank { "Chuqur diqqat" }} (+10)",
                pointsDelta = bonusPoints
            )
        )
        if (totalSessions >= 5) {
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.IRON_FOCUS.id, System.currentTimeMillis(), todayIso)
            )
        }
        evaluateBadgesAndPeriodBonuses(LocalDate.now())
        totalSessions
    }

    suspend fun recordYouTubeViolation(reason: String, penaltyPoints: Int) = withContext(Dispatchers.IO) {
        val todayIso = LocalDate.now().toString()
        val safePenalty = kotlin.math.abs(penaltyPoints).coerceIn(5, 200)
        selfControlDao.insert(
            SelfControlLogEntity(
                dateIso = todayIso,
                type = SelfControlType.YOUTUBE_VIOLATION.name,
                note = reason.trim().ifBlank { "YouTube bloklandi" },
                pointsDelta = -safePenalty
            )
        )
        evaluateBadgesAndPeriodBonuses(LocalDate.now())
    }

    suspend fun recordAdultSiteViolation(reason: String, penaltyPoints: Int) = withContext(Dispatchers.IO) {
        val todayIso = LocalDate.now().toString()
        val safePenalty = kotlin.math.abs(penaltyPoints).coerceIn(50, 200)
        selfControlDao.insert(
            SelfControlLogEntity(
                dateIso = todayIso,
                type = SelfControlType.ADULT_SITE_VIOLATION.name,
                note = reason.trim().ifBlank { "18+ sayt bloklandi" },
                pointsDelta = -safePenalty
            )
        )
        evaluateBadgesAndPeriodBonuses(LocalDate.now())
    }

    suspend fun updateMorningGoal(dateIso: String, goal: String) = withContext(Dispatchers.IO) {
        val existing = dailySummaryDao.getSummaryForDateOnce(dateIso) ?: DailySummaryEntity(dateIso = dateIso)
        dailySummaryDao.upsert(existing.copy(morningGoal = goal.trim()))
    }

    suspend fun addWaterGlass(dateIso: String, delta: Int) = withContext(Dispatchers.IO) {
        val existing = dailySummaryDao.getSummaryForDateOnce(dateIso) ?: DailySummaryEntity(dateIso = dateIso)
        val updated = (existing.waterGlasses + delta).coerceIn(0, 16)
        dailySummaryDao.upsert(existing.copy(waterGlasses = updated))
    }

    suspend fun saveDailyReport(
        dateIso: String,
        qHowWasDay: String,
        qWhatWentWell: String,
        qWhatToImprove: String,
        qTomorrowGoal: String,
        mood: MoodType
    ) = withContext(Dispatchers.IO) {
        dailyReportDao.upsert(
            DailyReportEntity(
                dateIso = dateIso,
                qHowWasDay = qHowWasDay.trim(),
                qWhatWentWell = qWhatWentWell.trim(),
                qWhatToImprove = qWhatToImprove.trim(),
                qTomorrowGoal = qTomorrowGoal.trim(),
                mood = mood.name,
                createdAtMillis = System.currentTimeMillis()
            )
        )
        // Automatically complete today's REPORT task if still pending!
        val tasks = dailyTaskDao.getTasksForDateOnce(dateIso)
        val reportTask = tasks.firstOrNull {
            it.category == TaskCategory.REPORT.name && it.status == TaskStatus.PENDING.name
        }
        if (reportTask != null) {
            completeTask(reportTask.id)
        }
    }

    suspend fun upsertTemplate(template: ScheduleTemplateEntity) = withContext(Dispatchers.IO) {
        val id = if (template.id == 0L) {
            templateDao.insert(template)
        } else {
            templateDao.update(template)
            template.id
        }
        syncTodayPendingWithTemplate(template.copy(id = id))
    }

    suspend fun deleteTemplate(template: ScheduleTemplateEntity) = withContext(Dispatchers.IO) {
        templateDao.deleteById(template.id)
        val today = LocalDate.now()
        if (today.dayOfWeek.value == template.dayOfWeek) {
            dailyTaskDao.deletePendingByTemplate(today.toString(), template.id)
            recomputeDailySummary(today.toString())
        }
    }

    suspend fun saveDayNote(dayOfWeek: Int, note: String) = withContext(Dispatchers.IO) {
        dayNoteDao.upsert(DayNoteEntity(dayOfWeek = dayOfWeek, note = note.trim()))
    }

    suspend fun resetDefaultSchedules() = withContext(Dispatchers.IO) {
        templateDao.clearAll()
        templateDao.insertAll(SeedScheduleFactory.buildDefaultTemplates())
        dayNoteDao.clearAll()
        dayNoteDao.insertAll(SeedScheduleFactory.buildDefaultDayNotes())
        val today = LocalDate.now()
        val todayIso = today.toString()
        val existingToday = dailyTaskDao.getTasksForDateOnce(todayIso)
        // Replace only pending tasks with fresh default templates
        existingToday.filter { it.status == TaskStatus.PENDING.name }.forEach {
            dailyTaskDao.deletePendingByTemplate(todayIso, it.templateId)
        }
        val templates = templateDao.getEnabledTemplatesForDay(today.dayOfWeek.value)
        val remaining = dailyTaskDao.getTasksForDateOnce(todayIso)
        val remainingTitles = remaining.map { it.title }.toSet()
        val toInsert = templates.filter { it.title !in remainingTitles }.map { t ->
            DailyTaskRecordEntity(
                dateIso = todayIso,
                templateId = t.id,
                title = t.title,
                startMinutes = t.startMinutes,
                endMinutes = t.endMinutes,
                basePoints = t.basePoints,
                category = t.category,
                status = TaskStatus.PENDING.name
            )
        }
        if (toInsert.isNotEmpty()) dailyTaskDao.insertAll(toInsert)
        recomputeDailySummary(todayIso)
    }

    private suspend fun syncTodayPendingWithTemplate(template: ScheduleTemplateEntity) {
        val today = LocalDate.now()
        if (today.dayOfWeek.value != template.dayOfWeek) return
        val todayIso = today.toString()
        val existing = dailyTaskDao.getTasksForDateOnce(todayIso)
        val matching = existing.firstOrNull { it.templateId == template.id }
        if (matching != null && matching.status == TaskStatus.PENDING.name) {
            if (!template.isEnabled) {
                dailyTaskDao.deletePendingByTemplate(todayIso, template.id)
            } else {
                dailyTaskDao.update(
                    matching.copy(
                        title = template.title,
                        startMinutes = template.startMinutes,
                        endMinutes = template.endMinutes,
                        basePoints = template.basePoints,
                        category = template.category
                    )
                )
            }
        } else if (matching == null && template.isEnabled) {
            dailyTaskDao.insert(
                DailyTaskRecordEntity(
                    dateIso = todayIso,
                    templateId = template.id,
                    title = template.title,
                    startMinutes = template.startMinutes,
                    endMinutes = template.endMinutes,
                    basePoints = template.basePoints,
                    category = template.category,
                    status = TaskStatus.PENDING.name
                )
            )
        }
        recomputeDailySummary(todayIso)
    }

    suspend fun recomputeDailySummary(dateIso: String) {
        val tasks = dailyTaskDao.getTasksForDateOnce(dateIso)
        val existing = dailySummaryDao.getSummaryForDateOnce(dateIso) ?: DailySummaryEntity(dateIso = dateIso)
        val total = tasks.size
        val onTime = tasks.count { it.status == TaskStatus.COMPLETED_ON_TIME.name }
        val late = tasks.count { it.status == TaskStatus.COMPLETED_LATE.name }
        val skipped = tasks.count { it.status == TaskStatus.SKIPPED.name }
        val baseEarned = tasks.sumOf { it.pointsEarned }
        val penalties = tasks.sumOf { it.penaltyPoints }
        val allDoneWithoutSkip = total > 0 && (onTime + late == total) && skipped == 0
        val dailyBonus = if (allDoneWithoutSkip) ScoringEngine.DAILY_ALL_TASKS_BONUS else 0
        val dayScore = baseEarned - penalties + dailyBonus
        val percent = if (total == 0) 0 else (((onTime + late * 0.5) / total.toDouble()) * 100.0).toInt().coerceIn(0, 100)

        dailySummaryDao.upsert(
            existing.copy(
                totalTasks = total,
                completedOnTime = onTime,
                completedLate = late,
                skipped = skipped,
                baseEarned = baseEarned,
                penalties = penalties,
                dailyBonusAwarded = dailyBonus,
                totalDayScore = dayScore,
                disciplinePercent = percent
            )
        )
    }

    private suspend fun evaluateBadgesAndPeriodBonuses(date: LocalDate) {
        val dateIso = date.toString()
        val summaries = dailySummaryDao.getAllSummariesOnce().sortedBy { it.dateIso }
        val allTasks = dailyTaskDao.getAllTasksOnce()
        val summaryMap = summaries.associateBy { it.dateIso }

        // 1. First perfect day
        val todaySummary = summaryMap[dateIso]
        if (todaySummary != null && todaySummary.totalTasks > 0 &&
            todaySummary.completedOnTime + todaySummary.completedLate == todaySummary.totalTasks &&
            todaySummary.skipped == 0
        ) {
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.FIRST_DAY.id, System.currentTimeMillis(), dateIso)
            )
        }

        // 2. Streak calculation & 7-day Golden Badge
        val streak = calculateCurrentStreak(summaries, date)
        if (streak >= 7) {
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.GOLDEN_BADGE.id, System.currentTimeMillis(), dateIso)
            )
        }
        if (streak >= 30) {
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.CHALLENGE_30.id, System.currentTimeMillis(), dateIso)
            )
        }

        // 3. Prayer guardian (7 on-time prayers)
        val onTimePrayers = allTasks.count {
            it.category == TaskCategory.PRAYER.name && it.status == TaskStatus.COMPLETED_ON_TIME.name
        }
        if (onTimePrayers >= 7) {
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.PRAYER_GUARDIAN.id, System.currentTimeMillis(), dateIso)
            )
        }

        // 4. Early bird (7 on-time wake ups)
        val onTimeWakeups = allTasks.count {
            it.category == TaskCategory.WAKE_UP.name && it.status == TaskStatus.COMPLETED_ON_TIME.name
        }
        if (onTimeWakeups >= 7) {
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.EARLY_BIRD.id, System.currentTimeMillis(), dateIso)
            )
        }

        // 5. Weekly 100% bonus (+150)
        val weekFields = WeekFields.ISO
        val weekNum = date.get(weekFields.weekOfWeekBasedYear())
        val weekYear = date.get(weekFields.weekBasedYear())
        val weekKey = "$weekYear-W$weekNum"
        val weekStart = date.with(weekFields.dayOfWeek(), 1)
        val weekDates = (0..6).map { weekStart.plusDays(it.toLong()).toString() }
        val weekAllPerfect = weekDates.all { d ->
            val s = summaryMap[d]
            s != null && s.totalTasks > 0 && s.dailyBonusAwarded > 0
        }
        if (weekAllPerfect && badgeAndBonusDao.getBonusForPeriod("WEEKLY_100", weekKey) == null) {
            badgeAndBonusDao.insertBonus(
                BonusHistoryEntity(
                    bonusType = "WEEKLY_100",
                    periodKey = weekKey,
                    points = ScoringEngine.WEEKLY_100_BONUS
                )
            )
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.WEEKLY_MASTER.id, System.currentTimeMillis(), dateIso)
            )
        }

        // 6. Monthly 90%+ bonus (+500)
        val ym = YearMonth.from(date)
        val monthKey = ym.toString()
        val monthSummaries = summaries.filter { it.dateIso.startsWith(monthKey) }
        if (monthSummaries.size >= 20) {
            val avgDiscipline = monthSummaries.map { it.disciplinePercent }.average()
            if (avgDiscipline >= 90.0 && badgeAndBonusDao.getBonusForPeriod("MONTHLY_90", monthKey) == null) {
                badgeAndBonusDao.insertBonus(
                    BonusHistoryEntity(
                        bonusType = "MONTHLY_90",
                        periodKey = monthKey,
                        points = ScoringEngine.MONTHLY_90_BONUS
                    )
                )
            }
        }

        // 7. Level badges (including self-control delta)
        val selfControlDelta = selfControlDao.getTotalDeltaOnce()
        val totalPts = summaries.sumOf { it.totalDayScore } +
            badgeAndBonusDao.getTotalBonusPointsOnce() +
            selfControlDelta
        if (totalPts >= 3000) {
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.LEVEL_CHAMPION.id, System.currentTimeMillis(), dateIso)
            )
        }
        if (totalPts >= 5000) {
            badgeAndBonusDao.insertBadge(
                EarnedBadgeEntity(AppBadges.LEVEL_LEGEND.id, System.currentTimeMillis(), dateIso)
            )
        }
    }

    fun calculateCurrentStreak(summaries: List<DailySummaryEntity>, referenceDate: LocalDate = LocalDate.now()): Int {
        val map = summaries.associateBy { it.dateIso }
        var streak = 0
        var cursor = referenceDate
        // If today isn't 100% yet, start counting from yesterday so active streaks don't vanish mid-day
        val todaySummary = map[cursor.toString()]
        val todayPerfect = todaySummary != null && todaySummary.totalTasks > 0 && todaySummary.disciplinePercent >= 80
        if (!todayPerfect) {
            cursor = cursor.minusDays(1)
        }
        while (true) {
            val s = map[cursor.toString()] ?: break
            if (s.totalTasks > 0 && s.disciplinePercent >= 80) {
                streak++
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }
        return streak
    }

    suspend fun buildMonthlyReportSummary(yearMonth: YearMonth): MonthlyReportSummary = withContext(Dispatchers.IO) {
        val prefix = yearMonth.toString()
        val summaries = dailySummaryDao.getAllSummariesOnce()
            .filter { it.dateIso.startsWith(prefix) }
            .sortedBy { it.dateIso }
        val tasks = dailyTaskDao.getTasksInRangeOnce(
            yearMonth.atDay(1).toString(),
            yearMonth.atEndOfMonth().toString()
        )
        val allSummaries = dailySummaryDao.getAllSummariesOnce().sortedBy { it.dateIso }
        val bonusTotal = badgeAndBonusDao.getTotalBonusPointsOnce()
        val selfControlTotal = selfControlDao.getTotalDeltaOnce()

        val totalPoints = summaries.sumOf { it.totalDayScore }
        val avgDaily = if (summaries.isEmpty()) 0.0 else totalPoints.toDouble() / summaries.size
        val disciplinePercent = if (summaries.isEmpty()) 0 else summaries.map { it.disciplinePercent }.average().toInt()
        val best = summaries.maxByOrNull { it.totalDayScore }
        val worst = summaries.minByOrNull { it.totalDayScore }

        val skippedGroups = tasks.filter { it.status == TaskStatus.SKIPPED.name || it.status == TaskStatus.COMPLETED_LATE.name }
            .groupingBy { it.title }.eachCount()
        val mostSkipped = skippedGroups.maxByOrNull { it.value }?.key ?: "Yo'q"

        val completedGroups = tasks.filter { it.status == TaskStatus.COMPLETED_ON_TIME.name }
            .groupingBy { it.title }.eachCount()
        val bestTask = completedGroups.maxByOrNull { it.value }?.key ?: "Hali yo'q"

        val pointsBeforeMonth = allSummaries.filter { it.dateIso < yearMonth.atDay(1).toString() }.sumOf { it.totalDayScore }
        val pointsEndOfMonth = (pointsBeforeMonth + totalPoints + bonusTotal + selfControlTotal).coerceAtLeast(0)

        val uzLocale = Locale("uz", "UZ")
        val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, uzLocale).replaceFirstChar { it.uppercase() }

        MonthlyReportSummary(
            monthLabel = "$monthName ${yearMonth.year}",
            totalPoints = totalPoints,
            averageDailyPoints = avgDaily,
            disciplinePercent = disciplinePercent,
            bestDayLabel = best?.dateIso ?: "—",
            bestDayPoints = best?.totalDayScore ?: 0,
            worstDayLabel = worst?.dateIso ?: "—",
            worstDayPoints = worst?.totalDayScore ?: 0,
            mostSkippedTask = mostSkipped,
            bestCompletedTask = bestTask,
            currentStreak = calculateCurrentStreak(allSummaries),
            levelStart = ScoringEngine.getLevelForPoints(pointsBeforeMonth),
            levelEnd = ScoringEngine.getLevelForPoints(pointsEndOfMonth),
            completedCount = tasks.count { it.status == TaskStatus.COMPLETED_ON_TIME.name },
            lateCount = tasks.count { it.status == TaskStatus.COMPLETED_LATE.name },
            skippedCount = tasks.count { it.status == TaskStatus.SKIPPED.name }
        )
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val profile = prefs.profileFlow.first()
        val settings = prefs.settingsFlow.first()
        val templates = templateDao.getAllTemplatesOnce()
        val notes = dayNoteDao.getAllNotesOnce()
        val tasks = dailyTaskDao.getAllTasksOnce()
        val summaries = dailySummaryDao.getAllSummariesOnce()
        val reports = dailyReportDao.getAllReportsOnce()
        val badges = badgeAndBonusDao.getBadgesOnce()
        val bonuses = badgeAndBonusDao.getAllBonusesOnce()
        val selfControlLogs = selfControlDao.getAllLogsOnce()

        JSONObject().apply {
            put("version", 2)
            put("exportedAt", System.currentTimeMillis())
            put("profile", JSONObject().apply {
                put("name", profile.name)
                put("age", profile.age)
                put("mainGoal", profile.mainGoal)
                put("disciplineOath", profile.disciplineOath)
                put("avatarUri", profile.avatarUri)
                put("startDateIso", profile.startDateIso)
                put("challengeStartDateIso", profile.challengeStartDateIso)
                put("focusSessionsCompleted", profile.focusSessionsCompleted)
            })
            put("settings", JSONObject().apply {
                put("themePreference", settings.themePreference.name)
                put("notificationsEnabled", settings.notificationsEnabled)
                put("waterRemindersEnabled", settings.waterRemindersEnabled)
                put("soundPreference", settings.soundPreference.name)
                put("hapticsEnabled", settings.hapticsEnabled)
                put("snowfallEnabled", settings.snowfallEnabled)
                put("strictModeEnabled", settings.strictModeEnabled)
                put("youtubeBlockerEnabled", settings.youtubeBlockerEnabled)
                put("youtubePenaltyPoints", settings.youtubePenaltyPoints)
            })
            put("templates", JSONArray().apply {
                templates.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("dayOfWeek", t.dayOfWeek)
                        put("title", t.title)
                        put("startMinutes", t.startMinutes)
                        put("endMinutes", t.endMinutes)
                        put("basePoints", t.basePoints)
                        put("category", t.category)
                        put("isEnabled", t.isEnabled)
                        put("sortOrder", t.sortOrder)
                    })
                }
            })
            put("dayNotes", JSONArray().apply {
                notes.forEach { n ->
                    put(JSONObject().apply {
                        put("dayOfWeek", n.dayOfWeek)
                        put("note", n.note)
                    })
                }
            })
            put("dailyTasks", JSONArray().apply {
                tasks.forEach { r ->
                    put(JSONObject().apply {
                        put("dateIso", r.dateIso)
                        put("templateId", r.templateId)
                        put("title", r.title)
                        put("startMinutes", r.startMinutes)
                        put("endMinutes", r.endMinutes)
                        put("basePoints", r.basePoints)
                        put("category", r.category)
                        put("status", r.status)
                        put("completedAtMinutes", r.completedAtMinutes ?: JSONObject.NULL)
                        put("pointsEarned", r.pointsEarned)
                        put("penaltyPoints", r.penaltyPoints)
                        put("delayMinutes", r.delayMinutes)
                    })
                }
            })
            put("summaries", JSONArray().apply {
                summaries.forEach { s ->
                    put(JSONObject().apply {
                        put("dateIso", s.dateIso)
                        put("morningGoal", s.morningGoal)
                        put("totalTasks", s.totalTasks)
                        put("completedOnTime", s.completedOnTime)
                        put("completedLate", s.completedLate)
                        put("skipped", s.skipped)
                        put("baseEarned", s.baseEarned)
                        put("penalties", s.penalties)
                        put("dailyBonusAwarded", s.dailyBonusAwarded)
                        put("totalDayScore", s.totalDayScore)
                        put("disciplinePercent", s.disciplinePercent)
                        put("waterGlasses", s.waterGlasses)
                    })
                }
            })
            put("reports", JSONArray().apply {
                reports.forEach { rp ->
                    put(JSONObject().apply {
                        put("dateIso", rp.dateIso)
                        put("qHowWasDay", rp.qHowWasDay)
                        put("qWhatWentWell", rp.qWhatWentWell)
                        put("qWhatToImprove", rp.qWhatToImprove)
                        put("qTomorrowGoal", rp.qTomorrowGoal)
                        put("mood", rp.mood)
                        put("createdAtMillis", rp.createdAtMillis)
                    })
                }
            })
            put("badges", JSONArray().apply {
                badges.forEach { b ->
                    put(JSONObject().apply {
                        put("badgeId", b.badgeId)
                        put("unlockedAtMillis", b.unlockedAtMillis)
                        put("unlockedDateIso", b.unlockedDateIso)
                    })
                }
            })
            put("bonuses", JSONArray().apply {
                bonuses.forEach { bn ->
                    put(JSONObject().apply {
                        put("bonusType", bn.bonusType)
                        put("periodKey", bn.periodKey)
                        put("points", bn.points)
                        put("awardedAtMillis", bn.awardedAtMillis)
                    })
                }
            })
            put("selfControlLogs", JSONArray().apply {
                selfControlLogs.forEach { lg ->
                    put(JSONObject().apply {
                        put("dateIso", lg.dateIso)
                        put("type", lg.type)
                        put("note", lg.note)
                        put("pointsDelta", lg.pointsDelta)
                        put("createdAtMillis", lg.createdAtMillis)
                    })
                }
            })
        }.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(rawJson)
            val pObj = root.getJSONObject("profile")
            val sObj = root.getJSONObject("settings")

            val profile = UserProfilePrefs(
                name = pObj.optString("name", "Foydalanuvchi"),
                age = pObj.optInt("age", 18),
                mainGoal = pObj.optString("mainGoal", ""),
                disciplineOath = pObj.optString(
                    "disciplineOath",
                    "Bugun bahona emas, natija yarataman. Vaqtim — eng qimmat boyligim."
                ),
                avatarUri = pObj.optString("avatarUri", ""),
                startDateIso = pObj.optString("startDateIso", LocalDate.now().toString()),
                challengeStartDateIso = pObj.optString("challengeStartDateIso", LocalDate.now().toString()),
                focusSessionsCompleted = pObj.optInt("focusSessionsCompleted", 0)
            )
            val themePref = runCatching {
                ThemePreference.valueOf(sObj.optString("themePreference", ThemePreference.WINTER_DARK.name))
            }.getOrDefault(ThemePreference.WINTER_DARK)
            val soundPref = runCatching {
                SoundPreference.valueOf(sObj.optString("soundPreference", SoundPreference.CHIME.name))
            }.getOrDefault(SoundPreference.CHIME)
            val settings = AppSettingsPrefs(
                themePreference = themePref,
                notificationsEnabled = sObj.optBoolean("notificationsEnabled", true),
                waterRemindersEnabled = sObj.optBoolean("waterRemindersEnabled", true),
                soundPreference = soundPref,
                hapticsEnabled = sObj.optBoolean("hapticsEnabled", true),
                snowfallEnabled = sObj.optBoolean("snowfallEnabled", true),
                strictModeEnabled = sObj.optBoolean("strictModeEnabled", true),
                youtubeBlockerEnabled = sObj.optBoolean("youtubeBlockerEnabled", true),
                youtubePenaltyPoints = sObj.optInt("youtubePenaltyPoints", 30).coerceIn(5, 200)
            )
            prefs.setAllFromBackup(profile, settings)

            val templatesArr = root.optJSONArray("templates") ?: JSONArray()
            val templates = (0 until templatesArr.length()).map { i ->
                val o = templatesArr.getJSONObject(i)
                ScheduleTemplateEntity(
                    dayOfWeek = o.getInt("dayOfWeek"),
                    title = o.getString("title"),
                    startMinutes = o.getInt("startMinutes"),
                    endMinutes = o.getInt("endMinutes"),
                    basePoints = o.getInt("basePoints"),
                    category = o.getString("category"),
                    isEnabled = o.optBoolean("isEnabled", true),
                    sortOrder = o.optInt("sortOrder", i)
                )
            }
            if (templates.isNotEmpty()) {
                templateDao.clearAll()
                templateDao.insertAll(templates)
            }

            val notesArr = root.optJSONArray("dayNotes") ?: JSONArray()
            val notes = (0 until notesArr.length()).map { i ->
                val o = notesArr.getJSONObject(i)
                DayNoteEntity(o.getInt("dayOfWeek"), o.getString("note"))
            }
            if (notes.isNotEmpty()) {
                dayNoteDao.clearAll()
                dayNoteDao.insertAll(notes)
            }

            val tasksArr = root.optJSONArray("dailyTasks") ?: JSONArray()
            val tasks = (0 until tasksArr.length()).map { i ->
                val o = tasksArr.getJSONObject(i)
                DailyTaskRecordEntity(
                    dateIso = o.getString("dateIso"),
                    templateId = o.optLong("templateId", 0L),
                    title = o.getString("title"),
                    startMinutes = o.getInt("startMinutes"),
                    endMinutes = o.getInt("endMinutes"),
                    basePoints = o.getInt("basePoints"),
                    category = o.getString("category"),
                    status = o.getString("status"),
                    completedAtMinutes = if (o.isNull("completedAtMinutes")) null else o.getInt("completedAtMinutes"),
                    pointsEarned = o.optInt("pointsEarned", 0),
                    penaltyPoints = o.optInt("penaltyPoints", 0),
                    delayMinutes = o.optInt("delayMinutes", 0)
                )
            }
            dailyTaskDao.clearAll()
            if (tasks.isNotEmpty()) dailyTaskDao.insertAll(tasks)

            val sumArr = root.optJSONArray("summaries") ?: JSONArray()
            val sums = (0 until sumArr.length()).map { i ->
                val o = sumArr.getJSONObject(i)
                DailySummaryEntity(
                    dateIso = o.getString("dateIso"),
                    morningGoal = o.optString("morningGoal", ""),
                    totalTasks = o.optInt("totalTasks", 0),
                    completedOnTime = o.optInt("completedOnTime", 0),
                    completedLate = o.optInt("completedLate", 0),
                    skipped = o.optInt("skipped", 0),
                    baseEarned = o.optInt("baseEarned", 0),
                    penalties = o.optInt("penalties", 0),
                    dailyBonusAwarded = o.optInt("dailyBonusAwarded", 0),
                    totalDayScore = o.optInt("totalDayScore", 0),
                    disciplinePercent = o.optInt("disciplinePercent", 0),
                    waterGlasses = o.optInt("waterGlasses", 0)
                )
            }
            dailySummaryDao.clearAll()
            if (sums.isNotEmpty()) dailySummaryDao.insertAll(sums)

            val repArr = root.optJSONArray("reports") ?: JSONArray()
            val reps = (0 until repArr.length()).map { i ->
                val o = repArr.getJSONObject(i)
                DailyReportEntity(
                    dateIso = o.getString("dateIso"),
                    qHowWasDay = o.optString("qHowWasDay", ""),
                    qWhatWentWell = o.optString("qWhatWentWell", ""),
                    qWhatToImprove = o.optString("qWhatToImprove", ""),
                    qTomorrowGoal = o.optString("qTomorrowGoal", ""),
                    mood = o.optString("mood", MoodType.GOOD.name),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
            dailyReportDao.clearAll()
            if (reps.isNotEmpty()) dailyReportDao.insertAll(reps)

            val badgeArr = root.optJSONArray("badges") ?: JSONArray()
            val badges = (0 until badgeArr.length()).map { i ->
                val o = badgeArr.getJSONObject(i)
                EarnedBadgeEntity(
                    badgeId = o.getString("badgeId"),
                    unlockedAtMillis = o.optLong("unlockedAtMillis", System.currentTimeMillis()),
                    unlockedDateIso = o.getString("unlockedDateIso")
                )
            }
            badgeAndBonusDao.clearBadges()
            if (badges.isNotEmpty()) badgeAndBonusDao.insertAllBadges(badges)

            val bonusArr = root.optJSONArray("bonuses") ?: JSONArray()
            val bonuses = (0 until bonusArr.length()).map { i ->
                val o = bonusArr.getJSONObject(i)
                BonusHistoryEntity(
                    bonusType = o.getString("bonusType"),
                    periodKey = o.getString("periodKey"),
                    points = o.getInt("points"),
                    awardedAtMillis = o.optLong("awardedAtMillis", System.currentTimeMillis())
                )
            }
            badgeAndBonusDao.clearBonuses()
            if (bonuses.isNotEmpty()) badgeAndBonusDao.insertAllBonuses(bonuses)

            val selfControlArr = root.optJSONArray("selfControlLogs")
            if (selfControlArr != null) {
                val logs = (0 until selfControlArr.length()).map { i ->
                    val o = selfControlArr.getJSONObject(i)
                    SelfControlLogEntity(
                        dateIso = o.getString("dateIso"),
                        type = o.optString("type", SelfControlType.PHONE_AWAY.name),
                        note = o.optString("note", ""),
                        pointsDelta = o.optInt("pointsDelta", 0),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                }
                selfControlDao.clearAll()
                if (logs.isNotEmpty()) selfControlDao.insertAll(logs)
            }

            ensureTasksForDate(LocalDate.now())
            true
        }.getOrElse { false }
    }
}
