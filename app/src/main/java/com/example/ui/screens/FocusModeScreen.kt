package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyTaskRecordEntity
import com.example.domain.TaskStatus
import com.example.ui.FocusTimerState
import com.example.ui.theme.IntizomGold
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusModeScreen(
    focusState: FocusTimerState,
    todayTasks: List<DailyTaskRecordEntity>,
    onSelectDuration: (minutes: Int, title: String?) -> Unit,
    onToggleRun: () -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val pendingTasks = todayTasks.filter { it.status == TaskStatus.PENDING.name }
    val progress = if (focusState.totalSeconds == 0) 0f else {
        focusState.remainingSeconds.toFloat() / focusState.totalSeconds.toFloat()
    }
    val mins = focusState.remainingSeconds / 60
    val secs = focusState.remainingSeconds % 60

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fokus rejimi") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (focusState.isRunning) {
                            "🔒 Chalg'ituvchi ilovalarga kirmang! Diqqatingizni faqat vazifaga qarating."
                        } else {
                            "🎯 Taymerni yoqing va chalg'imasdan chuqur ishlang."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Text(
                    text = focusState.linkedTaskTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                // Circular Countdown
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                val arcColor = if (focusState.isRunning) IntizomGold else MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier.size(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 14.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = arcColor,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%02d:%02d", mins, secs),
                            style = MaterialTheme.typography.displayLarge,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                        Text(
                            text = "Tugallangan sessiya: ${focusState.completedSessions}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Duration Presets
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 25, 45, 60).forEach { m ->
                        FilterChip(
                            selected = focusState.totalSeconds == m * 60,
                            onClick = { onSelectDuration(m, null) },
                            label = { Text("$m daq") }
                        )
                    }
                }

                // Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onToggleRun,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("focus_start_pause_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = if (focusState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (focusState.isRunning) "Pauza" else "Boshlash")
                    }
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("focus_reset_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Qayta o'rnatish")
                    }
                }

                // Choose active pending task
                if (pendingTasks.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Vazifani bog'lash:", style = MaterialTheme.typography.titleSmall)
                            pendingTasks.take(3).forEach { task ->
                                FilterChip(
                                    selected = focusState.linkedTaskTitle == task.title,
                                    onClick = {
                                        onSelectDuration(focusState.totalSeconds / 60, task.title)
                                    },
                                    label = { Text(task.title) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
