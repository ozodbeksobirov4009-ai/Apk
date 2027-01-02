package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.DailySummaryEntity
import com.example.data.local.DailyTaskRecordEntity
import com.example.data.local.SelfControlLogEntity
import com.example.domain.QuotesAndMessages
import com.example.domain.ScoringEngine
import com.example.domain.SelfControlType
import com.example.domain.TaskFilter
import com.example.domain.TaskStatus
import com.example.domain.dayOfWeekNameUz
import com.example.domain.formatTimeRange
import androidx.compose.ui.platform.LocalContext
import com.example.blocker.YouTubeBlockerUtils
import com.example.ui.components.DisciplineProgressRing
import com.example.ui.components.TaskChecklistCard
import com.example.ui.components.YouTubeGuardHomeCard
import com.example.ui.components.YouTubePermissionDisclosureDialog
import com.example.ui.components.frostBorderStroke
import com.example.ui.components.rememberYouTubeBlockerPermissionGranted
import com.example.ui.theme.IntizomGold
import com.example.ui.theme.IntizomGreen
import com.example.ui.theme.IntizomIceCyan
import com.example.ui.theme.IntizomRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    now: LocalDateTime,
    userName: String,
    totalPoints: Int,
    streakDays: Int,
    snowfallEnabled: Boolean,
    strictModeEnabled: Boolean,
    youtubeBlockerEnabled: Boolean,
    youtubePenaltyPoints: Int,
    todaySummary: DailySummaryEntity?,
    todayTasks: List<DailyTaskRecordEntity>,
    todaySelfControlLogs: List<SelfControlLogEntity>,
    selectedTaskFilter: TaskFilter,
    penaltyShakeTaskId: Long?,
    onSelectTaskFilter: (TaskFilter) -> Unit,
    onToggleSnowfall: () -> Unit,
    onToggleTask: (DailyTaskRecordEntity) -> Unit,
    onSkipTask: (DailyTaskRecordEntity, String) -> Unit,
    onLogSelfControl: (SelfControlType, String) -> Unit,
    onSaveMorningGoal: (String) -> Unit,
    onChangeWater: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFocusMode: () -> Unit,
    onStartFocusForTask: (String) -> Unit,
    onOpenChallenge: () -> Unit
) {
    val nowMinutes = now.hour * 60 + now.minute
    val nowTotalSeconds = now.hour * 3600 + now.minute * 60 + now.second
    val uzLocale = Locale("uz", "UZ")
    val monthName = now.month.getDisplayName(TextStyle.FULL, uzLocale).replaceFirstChar { it.uppercase() }
    val dateLabel = "${dayOfWeekNameUz(now.dayOfWeek.value)}, ${now.dayOfMonth}-$monthName"
    val timeLabel = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"))

    val level = ScoringEngine.getLevelForPoints(totalPoints)
    val quote = QuotesAndMessages.quoteForDate(now.toLocalDate())

    val currentActiveTask = todayTasks.firstOrNull { task ->
        task.status == TaskStatus.PENDING.name &&
            nowMinutes >= task.startMinutes &&
            nowMinutes <= (if (task.endMinutes > task.startMinutes) task.endMinutes else task.startMinutes + 15)
    }

    val activeTaskProgress = remember(currentActiveTask?.id, nowMinutes) {
        if (currentActiveTask == null) 0f
        else {
            val end = if (currentActiveTask.endMinutes > currentActiveTask.startMinutes) {
                currentActiveTask.endMinutes
            } else {
                currentActiveTask.startMinutes + 15
            }
            val span = (end - currentActiveTask.startMinutes).coerceAtLeast(1)
            ((nowMinutes - currentActiveTask.startMinutes).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
    }

    val nextPendingTask = todayTasks.firstOrNull { task ->
        task.status == TaskStatus.PENDING.name && task.startMinutes > nowMinutes
    }

    val countdownText = remember(nowTotalSeconds, nextPendingTask?.id) {
        if (nextPendingTask == null) {
            "Bugungi rejalar tugadi"
        } else {
            val targetSeconds = (nextPendingTask.startMinutes * 60).coerceAtMost(24 * 3600)
            val diff = (targetSeconds - nowTotalSeconds).coerceAtLeast(0)
            val h = diff / 3600
            val m = (diff % 3600) / 60
            val s = diff % 60
            String.format("%02d:%02d:%02d", h, m, s)
        }
    }

    val pendingCount = todayTasks.count { it.status == TaskStatus.PENDING.name }
    val doneCount = todayTasks.count {
        it.status == TaskStatus.COMPLETED_ON_TIME.name || it.status == TaskStatus.COMPLETED_LATE.name
    }
    val todayPenalties = todaySummary?.penalties ?: 0

    val filteredTasks = remember(todayTasks, selectedTaskFilter) {
        when (selectedTaskFilter) {
            TaskFilter.ALL -> todayTasks
            TaskFilter.PENDING -> todayTasks.filter { it.status == TaskStatus.PENDING.name }
            TaskFilter.DONE -> todayTasks.filter {
                it.status == TaskStatus.COMPLETED_ON_TIME.name || it.status == TaskStatus.COMPLETED_LATE.name
            }
            TaskFilter.MISSED -> todayTasks.filter {
                it.status == TaskStatus.SKIPPED.name || it.status == TaskStatus.COMPLETED_LATE.name
            }
        }
    }

    var showGoalDialog by remember { mutableStateOf(false) }
    var goalDraft by remember(todaySummary?.morningGoal) {
        mutableStateOf(todaySummary?.morningGoal ?: "")
    }
    var skipDialogTask by remember { mutableStateOf<DailyTaskRecordEntity?>(null) }
    var skipReasonDraft by remember { mutableStateOf("") }
    var undoDialogTask by remember { mutableStateOf<DailyTaskRecordEntity?>(null) }
    var pendingControlType by remember { mutableStateOf<SelfControlType?>(null) }
    var controlNoteDraft by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar Greeting + Snow Toggle + Settings
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Assalomu alaykum, $userName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = IntizomGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${streakDays}k",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleSnowfall,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("toggle_snowfall_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AcUnit,
                                contentDescription = if (snowfallEnabled) "Qorni o'chirish" else "Qorni yoqish",
                                tint = if (snowfallEnabled) IntizomIceCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Sozlamalar",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Hero Winter Discipline Progress Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = frostBorderStroke(isHighlighted = true),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_winter_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xB8060D1A),
                                            Color(0xE009162B)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DisciplineProgressRing(
                                    percent = todaySummary?.disciplinePercent ?: 0,
                                    dayScore = todaySummary?.totalDayScore ?: 0,
                                    size = 116.dp
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "${level.badgeEmoji} ${level.titleUz} • $totalPoints ball",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFE0F2FE),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = if (currentActiveTask != null) {
                                            "Hozir: ${currentActiveTask.title}"
                                        } else {
                                            "Hozir: Rejaga tayyorgarlik"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (currentActiveTask != null) {
                                        LinearProgressIndicator(
                                            progress = { activeTaskProgress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = IntizomIceCyan,
                                            trackColor = Color.White.copy(alpha = 0.22f)
                                        )
                                    }
                                    if (nextPendingTask != null) {
                                        Column {
                                            Text(
                                                text = "Keyingi: ${nextPendingTask.title} (${formatTimeRange(nextPendingTask.startMinutes, nextPendingTask.endMinutes)})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFCBD5E1),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "⏳ $countdownText qoldi",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                color = IntizomGold
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "✅ Bugungi ro'yxat yakunlandi",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = IntizomGold
                                        )
                                    }
                                }
                            }

                            // Trio Mini-Stats
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HeroMiniStat(
                                    label = "Kutayapti",
                                    value = "$pendingCount",
                                    valueColor = IntizomIceCyan,
                                    modifier = Modifier.weight(1f)
                                )
                                HeroMiniStat(
                                    label = "Bajarildi",
                                    value = "$doneCount",
                                    valueColor = Color(0xFF4ADE80),
                                    modifier = Modifier.weight(1f)
                                )
                                HeroMiniStat(
                                    label = "Jarima",
                                    value = if (todayPenalties > 0) "-$todayPenalties" else "0",
                                    valueColor = if (todayPenalties > 0) Color(0xFFF87171) else Color(0xFFE2E8F0),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions: Focus Mode & 30-Day Challenge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenFocusMode,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("home_focus_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "Fokus rejimi",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Fokus rejimi", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = onOpenChallenge,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("home_challenge_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "30 kunlik sinov",
                            tint = IntizomGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("30 kun sinov", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Anti-YouTube Guard Status Card
            item {
                val context = LocalContext.current
                val ytPermissionGranted = rememberYouTubeBlockerPermissionGranted()
                val blockedToday = todaySelfControlLogs.count {
                    it.type == SelfControlType.YOUTUBE_VIOLATION.name
                }
                val adultBlockedToday = todaySelfControlLogs.count {
                    it.type == SelfControlType.ADULT_SITE_VIOLATION.name
                }
                var showYtDisclosure by remember { mutableStateOf(false) }

                YouTubeGuardHomeCard(
                    permissionGranted = ytPermissionGranted,
                    blockerEnabled = youtubeBlockerEnabled,
                    penaltyPoints = youtubePenaltyPoints,
                    blockedTodayCount = blockedToday,
                    adultBlockedTodayCount = adultBlockedToday,
                    onRequestPermission = { showYtDisclosure = true },
                    onOpenSettings = onOpenSettings
                )

                if (showYtDisclosure) {
                    YouTubePermissionDisclosureDialog(
                        penaltyPoints = youtubePenaltyPoints,
                        onConfirmOpenSettings = {
                            showYtDisclosure = false
                            YouTubeBlockerUtils.openAccessibilitySettings(context)
                        },
                        onOpenAppInfo = {
                            YouTubeBlockerUtils.openAppInfoSettings(context)
                        },
                        onDismiss = { showYtDisclosure = false }
                    )
                }
            }

            // NEW: Self-Control / Anti-Distraction Tracker
            item {
                val victoriesToday = todaySelfControlLogs.count {
                    it.type == SelfControlType.PHONE_AWAY.name || it.type == SelfControlType.BEAT_LAZINESS.name
                }
                val slipsToday = todaySelfControlLogs.count {
                    it.type == SelfControlType.DISTRACTED.name ||
                        it.type == SelfControlType.YOUTUBE_VIOLATION.name ||
                        it.type == SelfControlType.ADULT_SITE_VIOLATION.name
                }
                val deltaToday = todaySelfControlLogs.sumOf { it.pointsDelta }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = if (strictModeEnabled) IntizomIceCyan else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Chalg'ishga qarshi nazorat",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                color = if (deltaToday >= 0) IntizomGreen.copy(alpha = 0.14f) else IntizomRed.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                val sign = if (deltaToday > 0) "+" else ""
                                Text(
                                    text = "$sign$deltaToday ball",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (deltaToday >= 0) IntizomGreen else IntizomRed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = "Bugun: $victoriesToday g'alaba • $slipsToday chalg'ish",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SelfControlQuickButton(
                                emoji = SelfControlType.PHONE_AWAY.emoji,
                                label = "Telefonsiz",
                                badge = "+5",
                                tint = IntizomGreen,
                                onClick = {
                                    controlNoteDraft = ""
                                    pendingControlType = SelfControlType.PHONE_AWAY
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sc_phone_away")
                            )
                            SelfControlQuickButton(
                                emoji = SelfControlType.BEAT_LAZINESS.emoji,
                                label = "Iroda",
                                badge = "+5",
                                tint = MaterialTheme.colorScheme.primary,
                                onClick = {
                                    controlNoteDraft = ""
                                    pendingControlType = SelfControlType.BEAT_LAZINESS
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sc_beat_laziness")
                            )
                            SelfControlQuickButton(
                                emoji = SelfControlType.DISTRACTED.emoji,
                                label = "Chalg'idim",
                                badge = "-10",
                                tint = IntizomRed,
                                onClick = {
                                    controlNoteDraft = ""
                                    pendingControlType = SelfControlType.DISTRACTED
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sc_distracted")
                            )
                        }
                    }
                }
            }

            // Water Tracker Card with progress indicator
            item {
                val waterCount = todaySummary?.waterGlasses ?: 0
                val waterProgress = (waterCount.toFloat() / 8f).coerceIn(0f, 1f)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WaterDrop,
                                        contentDescription = "Suv ichish",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Suv ichish nazorati",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "$waterCount / 8 stakan (${waterCount * 250} ml)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onChangeWater(-1) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("water_minus_button")
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Kamaytirish")
                                }
                                IconButton(
                                    onClick = { onChangeWater(1) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("water_plus_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Qo'shish")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { waterProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = IntizomIceCyan,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // Morning Goal Card
            item {
                val goalText = todaySummary?.morningGoal.orEmpty()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("morning_goal_card"),
                    shape = RoundedCornerShape(18.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ),
                    onClick = {
                        goalDraft = goalText
                        showGoalDialog = true
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🎯 Bugungi asosiy maqsad",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = goalText.ifBlank { "Ertalabki maqsadingizni yozing (bosib tahrirlang)..." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (goalText.isBlank()) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Maqsadni tahrirlash",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Famous Quote Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FormatQuote,
                            contentDescription = null,
                            tint = IntizomGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "“${quote.text}”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "— ${quote.author}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Daily Bonus celebration banner if unlocked
            item {
                AnimatedVisibility(visible = (todaySummary?.dailyBonusAwarded ?: 0) > 0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = IntizomGreen.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "🎉 Barakalla! Bugungi barcha vazifalar bajarildi: +50 bonus ball qo'shildi!",
                            style = MaterialTheme.typography.titleSmall,
                            color = IntizomGreen,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Tasks section header + filter chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Bugungi vazifalar",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            if (strictModeEnabled) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = IntizomRed.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "QAT'IY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IntizomRed,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "$doneCount / ${todayTasks.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(TaskFilter.entries) { filter ->
                            FilterChip(
                                selected = selectedTaskFilter == filter,
                                onClick = { onSelectTaskFilter(filter) },
                                label = { Text(filter.labelUz, maxLines = 1) },
                                modifier = Modifier.testTag("task_filter_${filter.name}")
                            )
                        }
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = frostBorderStroke()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                if (todayTasks.isEmpty()) "Bugun uchun vazifa topilmadi"
                                else "Bu filtrda vazifa yo'q",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (todayTasks.isEmpty())
                                    "Kunlik tartib bo'limidan yangi vazifalar qo'shishingiz mumkin."
                                else "Barcha vazifalarni ko'rish uchun «Barchasi» tugmasini bosing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    val isActive = currentActiveTask?.id == task.id
                    TaskChecklistCard(
                        task = task,
                        isShaking = penaltyShakeTaskId == task.id,
                        isActiveNow = isActive,
                        onToggleComplete = {
                            if (strictModeEnabled && task.status != TaskStatus.PENDING.name) {
                                undoDialogTask = task
                            } else {
                                onToggleTask(task)
                            }
                        },
                        onSkip = {
                            if (strictModeEnabled) {
                                skipReasonDraft = ""
                                skipDialogTask = task
                            } else {
                                onSkipTask(task, "")
                            }
                        },
                        onStartFocus = { onStartFocusForTask(task.title) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // Morning Goal Dialog
    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("Bugungi asosiy maqsad") },
            text = {
                OutlinedTextField(
                    value = goalDraft,
                    onValueChange = { goalDraft = it },
                    label = { Text("Bugun nimani albatta uddalaysiz?") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveMorningGoal(goalDraft)
                        showGoalDialog = false
                    },
                    modifier = Modifier.testTag("save_morning_goal_button")
                ) {
                    Text("Saqlash")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text("Bekor qilish")
                }
            }
        )
    }

    // Strict Mode Skip Reason Dialog
    skipDialogTask?.let { task ->
        AlertDialog(
            onDismissRequest = { skipDialogTask = null },
            title = { Text("Qat'iy nazorat: O'tkazib yuborish") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "«${task.title}» vazifasini o'tkazib yuborsangiz -30 ball jarima yoziladi. Halol sababni yozing:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = skipReasonDraft,
                        onValueChange = { skipReasonDraft = it },
                        label = { Text("Sabab (kamida 3 ta harf)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = skipReasonDraft.trim().length >= 3,
                    colors = ButtonDefaults.buttonColors(containerColor = IntizomRed),
                    onClick = {
                        onSkipTask(task, skipReasonDraft.trim())
                        skipDialogTask = null
                    },
                    modifier = Modifier.testTag("confirm_skip_reason_button")
                ) {
                    Text("Jarima bilan o'tkazish")
                }
            },
            dismissButton = {
                TextButton(onClick = { skipDialogTask = null }) {
                    Text("Bekor qilish")
                }
            }
        )
    }

    // Strict Mode Undo Confirmation Dialog
    undoDialogTask?.let { task ->
        AlertDialog(
            onDismissRequest = { undoDialogTask = null },
            title = { Text("Vazifani qaytarish") },
            text = {
                Text("«${task.title}» holatini yana «Kutayapti» ga qaytarmoqchimisiz?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onToggleTask(task)
                        undoDialogTask = null
                    }
                ) {
                    Text("Ha, qaytarish")
                }
            },
            dismissButton = {
                TextButton(onClick = { undoDialogTask = null }) {
                    Text("Yo'q")
                }
            }
        )
    }

    // Self-Control Log Dialog
    pendingControlType?.let { controlType ->
        AlertDialog(
            onDismissRequest = { pendingControlType = null },
            title = {
                Text("${controlType.emoji} ${controlType.titleUz}")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val deltaLabel = if (controlType.pointsDelta > 0) "+${controlType.pointsDelta}" else "${controlType.pointsDelta}"
                    Text(
                        text = "Natija: $deltaLabel ball. Xohlasangiz qisqa izoh qoldiring:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = controlNoteDraft,
                        onValueChange = { controlNoteDraft = it },
                        label = { Text("Izoh (ixtiyoriy)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (controlType.isPositive) IntizomGreen else IntizomRed
                    ),
                    onClick = {
                        onLogSelfControl(controlType, controlNoteDraft.trim())
                        pendingControlType = null
                    },
                    modifier = Modifier.testTag("confirm_self_control_button")
                ) {
                    Text("Qayd etish")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingControlType = null }) {
                    Text("Bekor qilish")
                }
            }
        )
    }
}

@Composable
private fun HeroMiniStat(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.11f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SelfControlQuickButton(
    emoji: String,
    label: String,
    badge: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.12f),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = emoji, fontSize = 18.sp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFontFamily,
                color = tint,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
