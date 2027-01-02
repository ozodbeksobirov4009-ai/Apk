package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.blocker.YouTubeBlockerUtils
import com.example.notifications.NotificationHelper
import com.example.ui.FeedbackEvent
import com.example.ui.IntizomViewModel
import com.example.ui.components.SnowfallOverlay
import com.example.ui.components.YouTubeViolationAlertDialog
import com.example.ui.screens.ChallengeScreen
import com.example.ui.screens.DailyReportScreen
import com.example.ui.screens.FocusModeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.theme.IntizomTheme

object IntizomRoutes {
    const val HOME = "home"
    const val SCHEDULE = "schedule"
    const val STATS = "stats"
    const val REPORT = "report"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val FOCUS = "focus"
    const val CHALLENGE = "challenge"
}

private data class BottomTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

data class YouTubeBlockAlertState(
    val reason: String,
    val penaltyPoints: Int,
    val isAdultSite: Boolean = false
)

class MainActivity : ComponentActivity() {
    private val youtubeBlockAlert = mutableStateOf<YouTubeBlockAlertState?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingBlockIntent(intent)
        val initialTab = intent?.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB)
        setContent {
            IntizomRootApp(
                initialTab = initialTab,
                youtubeBlockAlert = youtubeBlockAlert.value,
                onDismissYouTubeBlockAlert = { youtubeBlockAlert.value = null }
            )
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingBlockIntent(intent)
    }

    private fun handleIncomingBlockIntent(intent: android.content.Intent?) {
        if (intent?.getBooleanExtra(YouTubeBlockerUtils.EXTRA_YOUTUBE_BLOCKED, false) == true) {
            val isAdultSite = intent.getStringExtra(YouTubeBlockerUtils.EXTRA_BLOCK_TYPE) ==
                YouTubeBlockerUtils.BLOCK_TYPE_ADULT
            val reason = intent.getStringExtra(YouTubeBlockerUtils.EXTRA_BLOCK_REASON)
                ?: if (isAdultSite) "18+ saytga kirishga urinish" else "YouTube ilovasi yoki sayti ochildi"
            val defaultPenalty = if (isAdultSite) YouTubeBlockerUtils.ADULT_SITE_PENALTY_POINTS else 30
            val penalty = intent.getIntExtra(YouTubeBlockerUtils.EXTRA_BLOCK_PENALTY, defaultPenalty)
            youtubeBlockAlert.value = YouTubeBlockAlertState(reason, penalty, isAdultSite)
            intent.removeExtra(YouTubeBlockerUtils.EXTRA_YOUTUBE_BLOCKED)
            intent.removeExtra(YouTubeBlockerUtils.EXTRA_BLOCK_TYPE)
        }
    }
}

@Composable
fun IntizomRootApp(
    initialTab: String? = null,
    youtubeBlockAlert: YouTubeBlockAlertState? = null,
    onDismissYouTubeBlockAlert: () -> Unit = {},
    viewModel: IntizomViewModel = viewModel()
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val now by viewModel.nowFlow.collectAsStateWithLifecycle()
    val todayTasks by viewModel.todayTasks.collectAsStateWithLifecycle()
    val todaySummary by viewModel.todaySummary.collectAsStateWithLifecycle()
    val todayReport by viewModel.todayReport.collectAsStateWithLifecycle()
    val allSummaries by viewModel.allSummaries.collectAsStateWithLifecycle()
    val allReports by viewModel.allReports.collectAsStateWithLifecycle()
    val earnedBadges by viewModel.earnedBadges.collectAsStateWithLifecycle()
    val allSelfControlLogs by viewModel.allSelfControlLogs.collectAsStateWithLifecycle()
    val todaySelfControlLogs by viewModel.todaySelfControlLogs.collectAsStateWithLifecycle()
    val selectedTaskFilter by viewModel.selectedTaskFilter.collectAsStateWithLifecycle()
    val totalPoints by viewModel.totalPoints.collectAsStateWithLifecycle()
    val selectedScheduleDay by viewModel.selectedScheduleDay.collectAsStateWithLifecycle()
    val scheduleTemplates by viewModel.scheduleTemplates.collectAsStateWithLifecycle()
    val selectedDayNote by viewModel.selectedDayNote.collectAsStateWithLifecycle()
    val selectedStatsPeriod by viewModel.selectedStatsPeriod.collectAsStateWithLifecycle()
    val monthlyReport by viewModel.monthlyReport.collectAsStateWithLifecycle()
    val focusState by viewModel.focusState.collectAsStateWithLifecycle()
    val penaltyShakeTaskId by viewModel.penaltyShakeTaskId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val streakDays = remember(allSummaries) { viewModel.calculateStreak(allSummaries) }

    // Request notification permission on Android 13+
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(initialTab) {
        if (initialTab == "report") {
            navController.navigate(IntizomRoutes.REPORT) {
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.feedbackEvents.collect { event ->
            val msg = when (event) {
                is FeedbackEvent.TaskCompleted ->
                    "✅ ${event.title}: +${event.result.pointsEarned} ball!"
                is FeedbackEvent.TaskPenalty ->
                    "⚠️ ${event.title} kechikdi (${event.delayMin} daq): -${event.penalty} ball!"
                is FeedbackEvent.TaskSkipped ->
                    if (event.reason.isNotBlank()) {
                        "❌ ${event.title} o'tkazildi (-${event.penalty} ball) • ${event.reason}"
                    } else {
                        "❌ ${event.title} o'tkazildi: -${event.penalty} ball!"
                    }
                is FeedbackEvent.InfoMessage -> event.text
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    val bottomTabs = remember {
        listOf(
            BottomTabItem(IntizomRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            BottomTabItem(IntizomRoutes.SCHEDULE, "Tartib", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
            BottomTabItem(IntizomRoutes.STATS, "Statistika", Icons.Filled.BarChart, Icons.Outlined.BarChart),
            BottomTabItem(IntizomRoutes.REPORT, "Hisobot", Icons.Filled.Description, Icons.Outlined.Description),
            BottomTabItem(IntizomRoutes.PROFILE, "Profil", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    IntizomTheme(themePreference = settings.themePreference) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    Column {
                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            tonalElevation = 0.dp
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = IntizomRoutes.HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (showBottomBar) Modifier.statusBarsPadding() else Modifier)
                ) {
                    composable(IntizomRoutes.HOME) {
                        HomeScreen(
                            now = now,
                            userName = profile.name,
                            totalPoints = totalPoints,
                            streakDays = streakDays,
                            snowfallEnabled = settings.snowfallEnabled,
                            strictModeEnabled = settings.strictModeEnabled,
                            youtubeBlockerEnabled = settings.youtubeBlockerEnabled,
                            youtubePenaltyPoints = settings.youtubePenaltyPoints,
                            todaySummary = todaySummary,
                            todayTasks = todayTasks,
                            todaySelfControlLogs = todaySelfControlLogs,
                            selectedTaskFilter = selectedTaskFilter,
                            penaltyShakeTaskId = penaltyShakeTaskId,
                            onSelectTaskFilter = viewModel::selectTaskFilter,
                            onToggleSnowfall = { viewModel.setSnowfallEnabled(!settings.snowfallEnabled) },
                            onToggleTask = viewModel::completeTask,
                            onSkipTask = viewModel::skipTask,
                            onLogSelfControl = viewModel::logSelfControl,
                            onSaveMorningGoal = viewModel::saveMorningGoal,
                            onChangeWater = viewModel::changeWaterGlasses,
                            onOpenSettings = { navController.navigate(IntizomRoutes.SETTINGS) },
                            onOpenFocusMode = { navController.navigate(IntizomRoutes.FOCUS) },
                            onStartFocusForTask = { taskTitle ->
                                viewModel.setFocusDuration(25, taskTitle)
                                navController.navigate(IntizomRoutes.FOCUS)
                            },
                            onOpenChallenge = { navController.navigate(IntizomRoutes.CHALLENGE) }
                        )
                    }

                    composable(IntizomRoutes.SCHEDULE) {
                        ScheduleScreen(
                            selectedDayOfWeek = selectedScheduleDay,
                            templates = scheduleTemplates,
                            dayNote = selectedDayNote,
                            todayTasks = todayTasks,
                            onSelectDay = viewModel::selectScheduleDay,
                            onSaveTemplate = viewModel::saveTemplate,
                            onDeleteTemplate = viewModel::deleteTemplate,
                            onSaveDayNote = viewModel::saveDayNote,
                            onResetDefaults = viewModel::resetDefaultSchedules
                        )
                    }

                    composable(IntizomRoutes.STATS) {
                        StatisticsScreen(
                            selectedPeriod = selectedStatsPeriod,
                            allSummaries = allSummaries,
                            todayTasks = todayTasks,
                            allSelfControlLogs = allSelfControlLogs,
                            streakDays = streakDays,
                            monthlyReport = monthlyReport,
                            onSelectPeriod = viewModel::selectStatsPeriod,
                            onExportPdf = viewModel::exportPdfReport,
                            onExportImage = viewModel::exportImageReport
                        )
                    }

                    composable(IntizomRoutes.REPORT) {
                        DailyReportScreen(
                            todayReport = todayReport,
                            allReports = allReports,
                            onSaveReport = viewModel::saveDailyReport
                        )
                    }

                    composable(IntizomRoutes.PROFILE) {
                        ProfileScreen(
                            profile = profile,
                            totalPoints = totalPoints,
                            streakDays = streakDays,
                            allSummaries = allSummaries,
                            earnedBadges = earnedBadges,
                            onUpdateProfile = viewModel::updateProfile,
                            onUpdateDisciplineOath = viewModel::updateDisciplineOath,
                            onAvatarPicked = viewModel::updateAvatarUri,
                            onOpenSettings = { navController.navigate(IntizomRoutes.SETTINGS) },
                            onOpenChallenge = { navController.navigate(IntizomRoutes.CHALLENGE) }
                        )
                    }

                    composable(IntizomRoutes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            onSetTheme = viewModel::setThemePreference,
                            onSetSnowfall = viewModel::setSnowfallEnabled,
                            onSetStrictMode = viewModel::setStrictModeEnabled,
                            onSetYoutubeBlockerEnabled = viewModel::setYoutubeBlockerEnabled,
                            onSetYoutubePenaltyPoints = viewModel::setYoutubePenaltyPoints,
                            onSetNotifications = viewModel::setNotificationsEnabled,
                            onSetWaterReminders = viewModel::setWaterRemindersEnabled,
                            onSetSound = viewModel::setSoundPreference,
                            onSetHaptics = viewModel::setHapticsEnabled,
                            onTestNotification = viewModel::sendTestNotification,
                            onNavigateToSchedule = {
                                navController.popBackStack()
                                navController.navigate(IntizomRoutes.SCHEDULE)
                            },
                            onExportBackupJson = viewModel::getBackupJson,
                            onRestoreBackupJson = viewModel::restoreBackupJson,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(IntizomRoutes.FOCUS) {
                        FocusModeScreen(
                            focusState = focusState,
                            todayTasks = todayTasks,
                            onSelectDuration = viewModel::setFocusDuration,
                            onToggleRun = viewModel::toggleFocusTimer,
                            onReset = viewModel::resetFocusTimer,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(IntizomRoutes.CHALLENGE) {
                        ChallengeScreen(
                            challengeStartDateIso = profile.challengeStartDateIso,
                            allSummaries = allSummaries,
                            onRestartChallenge = viewModel::restartChallenge,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                // Gentle non-blocking winter snowfall overlay
                SnowfallOverlay(
                    enabled = settings.snowfallEnabled,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (youtubeBlockAlert != null) {
                YouTubeViolationAlertDialog(
                    reason = youtubeBlockAlert.reason,
                    penaltyPoints = youtubeBlockAlert.penaltyPoints,
                    isAdultSite = youtubeBlockAlert.isAdultSite,
                    onDismiss = onDismissYouTubeBlockAlert
                )
            }
        }
    }
}
