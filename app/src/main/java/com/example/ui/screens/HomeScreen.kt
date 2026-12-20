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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DailySummaryEntity
import com.example.data.local.DailyTaskRecordEntity
import com.example.domain.QuotesAndMessages
import com.example.domain.ScoringEngine
import com.example.domain.TaskStatus
import com.example.domain.dayOfWeekNameUz
import com.example.domain.formatTimeRange
import com.example.ui.components.DisciplineProgressRing
import com.example.ui.components.TaskChecklistCard
import com.example.ui.theme.IntizomBlue
import com.example.ui.theme.IntizomBlueDark
import com.example.ui.theme.IntizomGold
import com.example.ui.theme.IntizomGreen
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
    todaySummary: DailySummaryEntity?,
    todayTasks: List<DailyTaskRecordEntity>,
    penaltyShakeTaskId: Long?,
    onToggleTask: (DailyTaskRecordEntity) -> Unit,
    onSkipTask: (DailyTaskRecordEntity) -> Unit,
    onSaveMorningGoal: (String) -> Unit,
    onChangeWater: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFocusMode: () -> Unit,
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

    var showGoalDialog by remember { mutableStateOf(false) }
    var goalDraft by remember(todaySummary?.morningGoal) {
        mutableStateOf(todaySummary?.morningGoal ?: "")
    }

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
            // Top Bar Greeting + Settings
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = timeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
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
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = IntizomGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${streakDays}k",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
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

            // Hero Discipline Progress Ring Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(IntizomBlueDark, IntizomBlue)
                                )
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_discipline),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.22f)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DisciplineProgressRing(
                                percent = todaySummary?.disciplinePercent ?: 0,
                                dayScore = todaySummary?.totalDayScore ?: 0,
                                size = 122.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${level.badgeEmoji} ${level.titleUz} • $totalPoints ball",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
                                        text = "✅ Kunlik vazifalar ro'yxati yakunlandi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IntizomGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions: Focus Mode, 30-Day Challenge, Water Tracker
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

            // Water Tracker + Morning Goal row
            item {
                val waterCount = todaySummary?.waterGlasses ?: 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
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
                        color = IntizomGreen.copy(alpha = 0.15f)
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

            // Tasks section header
            item {
                val doneCount = todayTasks.count {
                    it.status == TaskStatus.COMPLETED_ON_TIME.name || it.status == TaskStatus.COMPLETED_LATE.name
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bugungi vazifalar",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "$doneCount / ${todayTasks.size} bajarildi",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (todayTasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Bugun uchun vazifa topilmadi", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Kunlik tartib bo'limidan yangi vazifalar qo'shishingiz mumkin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(todayTasks, key = { it.id }) { task ->
                    val isActive = currentActiveTask?.id == task.id
                    TaskChecklistCard(
                        task = task,
                        isShaking = penaltyShakeTaskId == task.id,
                        isActiveNow = isActive,
                        onToggleComplete = { onToggleTask(task) },
                        onSkip = { onSkipTask(task) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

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
}
