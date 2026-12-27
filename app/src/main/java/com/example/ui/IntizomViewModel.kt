package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.IntizomApplication
import com.example.data.local.AppSettingsPrefs
import com.example.data.local.DailyReportEntity
import com.example.data.local.DailySummaryEntity
import com.example.data.local.DailyTaskRecordEntity
import com.example.data.local.EarnedBadgeEntity
import com.example.data.local.ScheduleTemplateEntity
import com.example.data.local.SelfControlLogEntity
import com.example.data.local.UserProfilePrefs
import com.example.domain.CompletionResult
import com.example.domain.MonthlyReportSummary
import com.example.domain.MoodType
import com.example.domain.QuotesAndMessages
import com.example.domain.SelfControlType
import com.example.domain.SoundPreference
import com.example.domain.StatsPeriod
import com.example.domain.TaskCategory
import com.example.domain.TaskFilter
import com.example.domain.TaskStatus
import com.example.domain.ThemePreference
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import com.example.utils.ReportExporter
import com.example.utils.SoundAndHapticHelper
import com.example.widget.IntizomWidgetProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

sealed interface FeedbackEvent {
    data class TaskCompleted(val taskId: Long, val title: String, val result: CompletionResult) : FeedbackEvent
    data class TaskPenalty(val taskId: Long, val title: String, val penalty: Int, val delayMin: Int) : FeedbackEvent
    data class TaskSkipped(val taskId: Long, val title: String, val penalty: Int, val reason: String) : FeedbackEvent
    data class InfoMessage(val text: String) : FeedbackEvent
}

data class FocusTimerState(
    val isRunning: Boolean = false,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val linkedTaskTitle: String = "Chuqur diqqat sessiyasi",
    val completedSessions: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class IntizomViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as IntizomApplication
    private val repo = app.repository

    private val _todayDate = MutableStateFlow(LocalDate.now())
    val todayDate: StateFlow<LocalDate> = _todayDate.asStateFlow()

    val nowFlow: StateFlow<LocalDateTime> = flow {
        while (true) {
            val now = LocalDateTime.now()
            if (now.toLocalDate() != _todayDate.value) {
                _todayDate.value = now.toLocalDate()
                repo.ensureTasksForDate(now.toLocalDate())
            }
            emit(now)
            delay(1000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LocalDateTime.now())

    val profile: StateFlow<UserProfilePrefs> = repo.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfilePrefs())

    val settings: StateFlow<AppSettingsPrefs> = repo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsPrefs())

    val todayTasks: StateFlow<List<DailyTaskRecordEntity>> = _todayDate
        .flatMapLatest { date -> repo.observeTasksForDate(date.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todaySummary: StateFlow<DailySummaryEntity?> = _todayDate
        .flatMapLatest { date -> repo.observeSummaryForDate(date.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val todayReport: StateFlow<DailyReportEntity?> = _todayDate
        .flatMapLatest { date -> repo.observeReportForDate(date.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allSummaries: StateFlow<List<DailySummaryEntity>> = repo.allSummariesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReports: StateFlow<List<DailyReportEntity>> = repo.allReportsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val earnedBadges: StateFlow<List<EarnedBadgeEntity>> = repo.earnedBadgesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSelfControlLogs: StateFlow<List<SelfControlLogEntity>> = repo.allSelfControlLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todaySelfControlLogs: StateFlow<List<SelfControlLogEntity>> = _todayDate
        .flatMapLatest { date -> repo.observeSelfControlLogsForDate(date.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPoints: StateFlow<Int> = repo.totalPointsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _selectedTaskFilter = MutableStateFlow(TaskFilter.ALL)
    val selectedTaskFilter: StateFlow<TaskFilter> = _selectedTaskFilter.asStateFlow()

    private val _selectedScheduleDay = MutableStateFlow(LocalDate.now().dayOfWeek.value)
    val selectedScheduleDay: StateFlow<Int> = _selectedScheduleDay.asStateFlow()

    val scheduleTemplates: StateFlow<List<ScheduleTemplateEntity>> = _selectedScheduleDay
        .flatMapLatest { day -> repo.observeTemplatesForDay(day) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedDayNote: StateFlow<String> = _selectedScheduleDay
        .flatMapLatest { day -> repo.observeNoteForDay(day) }
        .map { it?.note ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _selectedStatsPeriod = MutableStateFlow(StatsPeriod.WEEKLY)
    val selectedStatsPeriod: StateFlow<StatsPeriod> = _selectedStatsPeriod.asStateFlow()

    private val _monthlyReport = MutableStateFlow<MonthlyReportSummary?>(null)
    val monthlyReport: StateFlow<MonthlyReportSummary?> = _monthlyReport.asStateFlow()

    private val _focusState = MutableStateFlow(FocusTimerState())
    val focusState: StateFlow<FocusTimerState> = _focusState.asStateFlow()

    private val _feedbackEvents = MutableSharedFlow<FeedbackEvent>(extraBufferCapacity = 8)
    val feedbackEvents = _feedbackEvents.asSharedFlow()

    private val _penaltyShakeTaskId = MutableStateFlow<Long?>(null)
    val penaltyShakeTaskId: StateFlow<Long?> = _penaltyShakeTaskId.asStateFlow()

    init {
        viewModelScope.launch {
            repo.initializeIfNeeded()
            val savedProfile = repo.prefs.profileFlow.first()
            _focusState.value = _focusState.value.copy(
                completedSessions = savedProfile.focusSessionsCompleted
            )
            refreshMonthlyReport()
            IntizomWidgetProvider.refreshAllWidgets(app)
        }
    }

    fun selectTaskFilter(filter: TaskFilter) {
        _selectedTaskFilter.value = filter
    }

    fun refreshMonthlyReport(yearMonth: YearMonth = YearMonth.now()) {
        viewModelScope.launch {
            _monthlyReport.value = repo.buildMonthlyReportSummary(yearMonth)
        }
    }

    fun selectScheduleDay(dayOfWeek: Int) {
        _selectedScheduleDay.value = dayOfWeek.coerceIn(1, 7)
    }

    fun selectStatsPeriod(period: StatsPeriod) {
        _selectedStatsPeriod.value = period
        refreshMonthlyReport()
    }

    fun completeTask(task: DailyTaskRecordEntity) {
        viewModelScope.launch {
            val currentSettings = settings.value
            if (task.status != TaskStatus.PENDING.name) {
                repo.undoTaskToPending(task.id)
                SoundAndHapticHelper.triggerClickHaptic(app, currentSettings.hapticsEnabled)
                IntizomWidgetProvider.refreshAllWidgets(app)
                refreshMonthlyReport()
                return@launch
            }
            val result = repo.completeTask(task.id)
            if (result.status == TaskStatus.COMPLETED_ON_TIME) {
                SoundAndHapticHelper.playSuccessFeedback(
                    app,
                    currentSettings.soundPreference,
                    currentSettings.hapticsEnabled
                )
                _feedbackEvents.tryEmit(FeedbackEvent.TaskCompleted(task.id, task.title, result))
            } else {
                SoundAndHapticHelper.playPenaltyFeedback(
                    app,
                    currentSettings.soundPreference,
                    currentSettings.hapticsEnabled
                )
                _penaltyShakeTaskId.value = task.id
                _feedbackEvents.tryEmit(
                    FeedbackEvent.TaskPenalty(task.id, task.title, result.penaltyPoints, result.delayMinutes)
                )
                launch {
                    delay(700L)
                    if (_penaltyShakeTaskId.value == task.id) _penaltyShakeTaskId.value = null
                }
            }
            refreshMonthlyReport()
            IntizomWidgetProvider.refreshAllWidgets(app)
        }
    }

    fun skipTask(task: DailyTaskRecordEntity, reason: String = "") {
        viewModelScope.launch {
            val currentSettings = settings.value
            val result = repo.skipTask(task.id, reason)
            SoundAndHapticHelper.playPenaltyFeedback(
                app,
                currentSettings.soundPreference,
                currentSettings.hapticsEnabled
            )
            _penaltyShakeTaskId.value = task.id
            _feedbackEvents.tryEmit(
                FeedbackEvent.TaskSkipped(task.id, task.title, result.penaltyPoints, reason)
            )
            launch {
                delay(700L)
                if (_penaltyShakeTaskId.value == task.id) _penaltyShakeTaskId.value = null
            }
            refreshMonthlyReport()
            IntizomWidgetProvider.refreshAllWidgets(app)
        }
    }

    fun logSelfControl(type: SelfControlType, note: String = "") {
        viewModelScope.launch {
            val currentSettings = settings.value
            val delta = repo.logSelfControl(_todayDate.value.toString(), type, note)
            if (type.isPositive) {
                SoundAndHapticHelper.playSuccessFeedback(
                    app,
                    currentSettings.soundPreference,
                    currentSettings.hapticsEnabled
                )
                _feedbackEvents.tryEmit(
                    FeedbackEvent.InfoMessage("${type.emoji} ${type.titleUz}: +$delta ball!")
                )
            } else {
                SoundAndHapticHelper.playPenaltyFeedback(
                    app,
                    currentSettings.soundPreference,
                    currentSettings.hapticsEnabled
                )
                _feedbackEvents.tryEmit(
                    FeedbackEvent.InfoMessage("${type.emoji} Qayd etildi: $delta ball")
                )
            }
            refreshMonthlyReport()
        }
    }

    fun saveMorningGoal(goal: String) {
        viewModelScope.launch {
            repo.updateMorningGoal(_todayDate.value.toString(), goal)
            SoundAndHapticHelper.triggerClickHaptic(app, settings.value.hapticsEnabled)
            _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Bugungi maqsad saqlandi!"))
        }
    }

    fun changeWaterGlasses(delta: Int) {
        viewModelScope.launch {
            repo.addWaterGlass(_todayDate.value.toString(), delta)
            SoundAndHapticHelper.triggerClickHaptic(app, settings.value.hapticsEnabled)
        }
    }

    fun saveDailyReport(
        qHowWasDay: String,
        qWhatWentWell: String,
        qWhatToImprove: String,
        qTomorrowGoal: String,
        mood: MoodType
    ) {
        viewModelScope.launch {
            repo.saveDailyReport(
                dateIso = _todayDate.value.toString(),
                qHowWasDay = qHowWasDay,
                qWhatWentWell = qWhatWentWell,
                qWhatToImprove = qWhatToImprove,
                qTomorrowGoal = qTomorrowGoal,
                mood = mood
            )
            SoundAndHapticHelper.playSuccessFeedback(
                app,
                settings.value.soundPreference,
                settings.value.hapticsEnabled
            )
            refreshMonthlyReport()
            IntizomWidgetProvider.refreshAllWidgets(app)
            _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Kunlik hisobot muvaffaqiyatli saqlandi!"))
        }
    }

    fun saveTemplate(template: ScheduleTemplateEntity) {
        viewModelScope.launch {
            repo.upsertTemplate(template)
            rescheduleAlarmsIfEnabled()
            IntizomWidgetProvider.refreshAllWidgets(app)
            _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Vazifa tartibga saqlandi"))
        }
    }

    fun deleteTemplate(template: ScheduleTemplateEntity) {
        viewModelScope.launch {
            repo.deleteTemplate(template)
            rescheduleAlarmsIfEnabled()
            IntizomWidgetProvider.refreshAllWidgets(app)
            _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Vazifa o'chirildi"))
        }
    }

    fun saveDayNote(note: String) {
        viewModelScope.launch {
            repo.saveDayNote(_selectedScheduleDay.value, note)
            _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Kunlik izoh saqlandi"))
        }
    }

    fun resetDefaultSchedules() {
        viewModelScope.launch {
            repo.resetDefaultSchedules()
            rescheduleAlarmsIfEnabled()
            IntizomWidgetProvider.refreshAllWidgets(app)
            _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Standart kunlik tartib tiklandi"))
        }
    }

    fun updateProfile(name: String, age: Int, mainGoal: String) {
        viewModelScope.launch {
            repo.prefs.updateProfile(name, age, mainGoal)
            _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Profil yangilandi"))
        }
    }

    fun updateAvatarUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                app.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            repo.prefs.updateAvatarUri(uri.toString())
        }
    }

    fun restartChallenge() {
        viewModelScope.launch {
            repo.prefs.restartChallengeToday()
            _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("30 kunlik intizom sinovi bugundan boshlandi!"))
        }
    }

    fun updateDisciplineOath(oath: String) {
        viewModelScope.launch {
            repo.prefs.updateDisciplineOath(oath)
            SoundAndHapticHelper.triggerClickHaptic(app, settings.value.hapticsEnabled)
            _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Intizom qasamyodi yangilandi!"))
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { repo.prefs.setThemePreference(theme) }
    }

    fun setSnowfallEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.prefs.setSnowfallEnabled(enabled)
            SoundAndHapticHelper.triggerClickHaptic(app, settings.value.hapticsEnabled)
        }
    }

    fun setStrictModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.prefs.setStrictModeEnabled(enabled)
            SoundAndHapticHelper.triggerClickHaptic(app, settings.value.hapticsEnabled)
        }
    }

    fun setYoutubeBlockerEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.prefs.setYoutubeBlockerEnabled(enabled)
            SoundAndHapticHelper.triggerClickHaptic(app, settings.value.hapticsEnabled)
            _feedbackEvents.tryEmit(
                FeedbackEvent.InfoMessage(
                    if (enabled) "🛡️ YouTube bloklovchi yoqildi" else "YouTube bloklovchi vaqtincha o'chirildi"
                )
            )
        }
    }

    fun setYoutubePenaltyPoints(points: Int) {
        viewModelScope.launch {
            repo.prefs.setYoutubePenaltyPoints(points)
            SoundAndHapticHelper.triggerClickHaptic(app, settings.value.hapticsEnabled)
            _feedbackEvents.tryEmit(
                FeedbackEvent.InfoMessage("YouTube jarimasi -$points ball qilib belgilandi")
            )
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.prefs.setNotificationsEnabled(enabled)
            if (enabled) rescheduleAlarmsIfEnabled()
        }
    }

    fun setWaterRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.prefs.setWaterRemindersEnabled(enabled)
            rescheduleAlarmsIfEnabled()
        }
    }

    fun setSoundPreference(sound: SoundPreference) {
        viewModelScope.launch {
            repo.prefs.setSoundPreference(sound)
            SoundAndHapticHelper.playSuccessFeedback(app, sound, settings.value.hapticsEnabled)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.prefs.setHapticsEnabled(enabled)
            if (enabled) SoundAndHapticHelper.triggerClickHaptic(app, true)
        }
    }

    fun sendTestNotification() {
        NotificationHelper.showTaskReminder(
            context = app,
            prefs = repo.prefs,
            notificationId = 8888,
            taskTitle = "Sinov eslatmasi (Intizom)",
            category = TaskCategory.STUDY,
            isFiveMinutesBefore = false
        )
    }

    private suspend fun rescheduleAlarmsIfEnabled() {
        val s = repo.prefs.settingsFlow.first()
        if (s.notificationsEnabled) {
            ReminderScheduler.scheduleTodayReminders(app, repo, s.waterRemindersEnabled)
        }
    }

    fun calculateStreak(summaries: List<DailySummaryEntity>): Int =
        repo.calculateCurrentStreak(summaries, _todayDate.value)

    fun exportPdfReport(): File? {
        val summary = _monthlyReport.value ?: return null
        return ReportExporter.exportMonthlyReportPdf(app, profile.value.name, summary)
    }

    fun exportImageReport(): File? {
        val summary = _monthlyReport.value ?: return null
        return ReportExporter.exportMonthlyReportImage(app, profile.value.name, summary)
    }

    suspend fun getBackupJson(): String = repo.exportBackupJson()

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            val ok = repo.importBackupJson(rawJson)
            if (ok) {
                refreshMonthlyReport()
                IntizomWidgetProvider.refreshAllWidgets(app)
                _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Zaxira nusxa muvaffaqiyatli tiklandi!"))
            } else {
                _feedbackEvents.tryEmit(FeedbackEvent.InfoMessage("Zaxira faylini o'qishda xatolik yuz berdi"))
            }
        }
    }

    // Focus Mode Timer
    private var focusJob: kotlinx.coroutines.Job? = null

    fun setFocusDuration(minutes: Int, taskTitle: String? = null) {
        focusJob?.cancel()
        val secs = minutes * 60
        _focusState.value = _focusState.value.copy(
            isRunning = false,
            totalSeconds = secs,
            remainingSeconds = secs,
            linkedTaskTitle = taskTitle ?: _focusState.value.linkedTaskTitle
        )
    }

    fun toggleFocusTimer() {
        val current = _focusState.value
        if (current.isRunning) {
            focusJob?.cancel()
            _focusState.value = current.copy(isRunning = false)
        } else {
            _focusState.value = current.copy(isRunning = true)
            focusJob?.cancel()
            focusJob = viewModelScope.launch {
                while (_focusState.value.remainingSeconds > 0 && _focusState.value.isRunning) {
                    delay(1000L)
                    val rem = _focusState.value.remainingSeconds - 1
                    _focusState.value = _focusState.value.copy(remainingSeconds = rem)
                    if (rem == 0) {
                        val linkedTitle = _focusState.value.linkedTaskTitle
                        _focusState.value = _focusState.value.copy(isRunning = false)
                        val updatedCount = repo.recordFocusSessionCompleted(linkedTitle)
                        _focusState.value = _focusState.value.copy(completedSessions = updatedCount)
                        SoundAndHapticHelper.playSuccessFeedback(
                            app,
                            settings.value.soundPreference,
                            settings.value.hapticsEnabled
                        )
                        refreshMonthlyReport()
                        IntizomWidgetProvider.refreshAllWidgets(app)
                        _feedbackEvents.tryEmit(
                            FeedbackEvent.InfoMessage("🎯 Fokus sessiyasi yakunlandi! +10 bonus ball!")
                        )
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        focusJob?.cancel()
        val total = _focusState.value.totalSeconds
        _focusState.value = _focusState.value.copy(isRunning = false, remainingSeconds = total)
    }
}
