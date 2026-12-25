package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessAlarm
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.DailySummaryEntity
import com.example.data.local.DailyTaskRecordEntity
import com.example.domain.TaskCategory
import com.example.domain.TaskStatus
import com.example.domain.formatTimeRange
import com.example.ui.theme.IntizomFrostBorderDark
import com.example.ui.theme.IntizomFrostBorderLight
import com.example.ui.theme.IntizomGold
import com.example.ui.theme.IntizomGreen
import com.example.ui.theme.IntizomIceCyan
import com.example.ui.theme.IntizomPineEmerald
import com.example.ui.theme.IntizomRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkThemeActive
import com.example.ui.theme.LocalIsWinterTheme
import java.time.LocalDate
import kotlin.math.sin
import kotlin.random.Random

fun categoryIcon(categoryName: String): ImageVector {
    val category = runCatching { TaskCategory.valueOf(categoryName) }.getOrDefault(TaskCategory.CUSTOM)
    return when (category) {
        TaskCategory.WAKE_UP -> Icons.Filled.WbSunny
        TaskCategory.SCHOOL -> Icons.Filled.School
        TaskCategory.LESSONS -> Icons.AutoMirrored.Filled.MenuBook
        TaskCategory.TUTOR -> Icons.Filled.Star
        TaskCategory.HOME_RETURN -> Icons.Filled.Home
        TaskCategory.MEAL -> Icons.Filled.Restaurant
        TaskCategory.HOMEWORK -> Icons.Filled.Assignment
        TaskCategory.PRAYER -> Icons.Filled.Mosque
        TaskCategory.STUDY -> Icons.AutoMirrored.Filled.MenuBook
        TaskCategory.REPORT -> Icons.Filled.AutoAwesome
        TaskCategory.SUNDAY_REVIEW -> Icons.Filled.AccessAlarm
        TaskCategory.CUSTOM -> Icons.Filled.Schedule
    }
}

fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bounce_scale"
    )
    this
        .scale(scale)
        .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
}

@Composable
fun DisciplineProgressRing(
    percent: Int,
    dayScore: Int,
    size: Dp = 128.dp,
    modifier: Modifier = Modifier
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = tween(durationMillis = 650),
        label = "ring_sweep"
    )
    val trackColor = Color.White.copy(alpha = 0.20f)
    val ringBrush = Brush.sweepGradient(
        listOf(IntizomGold, Color(0xFFFDE68A), IntizomGreen, IntizomGold)
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 11.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                brush = ringBrush,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.headlineLarge,
                fontFamily = JetBrainsMonoFontFamily,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            val sign = if (dayScore >= 0) "+" else ""
            Text(
                text = "$sign$dayScore ball",
                style = MaterialTheme.typography.labelMedium,
                color = IntizomGold,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun frostBorderStroke(isHighlighted: Boolean = false): BorderStroke? {
    val isWinter = LocalIsWinterTheme.current
    val isDark = LocalIsDarkThemeActive.current
    return when {
        isHighlighted -> BorderStroke(
            width = 1.25.dp,
            color = if (isWinter && isDark) IntizomIceCyan.copy(alpha = 0.65f) else IntizomGold.copy(alpha = 0.7f)
        )
        isWinter -> BorderStroke(
            width = 1.dp,
            color = if (isDark) IntizomFrostBorderDark.copy(alpha = 0.65f) else IntizomFrostBorderLight.copy(alpha = 0.85f)
        )
        else -> null
    }
}

private data class SnowflakeSeed(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val alpha: Float,
    val driftAmp: Float,
    val driftFreq: Float,
    val phase: Float
)

@Composable
fun SnowfallOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val isDark = LocalIsDarkThemeActive.current
    val flakes = remember {
        val rng = Random(2026)
        List(30) {
            SnowflakeSeed(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.028f + rng.nextFloat() * 0.052f,
                radiusDp = 1.2f + rng.nextFloat() * 2.4f,
                alpha = 0.14f + rng.nextFloat() * 0.24f,
                driftAmp = 0.012f + rng.nextFloat() * 0.022f,
                driftFreq = 0.5f + rng.nextFloat() * 0.9f,
                phase = rng.nextFloat() * 6.283f
            )
        }
    }
    var elapsedNanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(enabled) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                elapsedNanos = now - start
            }
        }
    }
    val flakeColor = if (isDark) Color(0xFFE0F2FE) else Color(0xFF93C5FD)

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = elapsedNanos / 1_000_000_000f
        flakes.forEach { f ->
            val yFrac = (f.yOffset + t * f.speed) % 1f
            val xFrac = (f.xFraction + sin(t * f.driftFreq + f.phase) * f.driftAmp)
                .let { if (it < 0f) it + 1f else if (it > 1f) it - 1f else it }
            drawCircle(
                color = flakeColor.copy(alpha = f.alpha),
                radius = f.radiusDp.dp.toPx(),
                center = Offset(xFrac * size.width, yFrac * size.height)
            )
        }
    }
}

@Composable
fun TaskChecklistCard(
    task: DailyTaskRecordEntity,
    isShaking: Boolean,
    isActiveNow: Boolean,
    onToggleComplete: () -> Unit,
    onSkip: () -> Unit,
    onStartFocus: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val status = runCatching { TaskStatus.valueOf(task.status) }.getOrDefault(TaskStatus.PENDING)
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isShaking) {
        if (isShaking) {
            listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f).forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 55))
            }
        }
    }

    val containerColor by animateColorAsState(
        targetValue = when (status) {
            TaskStatus.COMPLETED_ON_TIME -> IntizomGreen.copy(alpha = 0.09f)
            TaskStatus.COMPLETED_LATE -> IntizomGold.copy(alpha = 0.11f)
            TaskStatus.SKIPPED -> IntizomRed.copy(alpha = 0.10f)
            TaskStatus.PENDING -> if (isActiveNow) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        },
        label = "task_card_bg"
    )

    val checkScale by animateFloatAsState(
        targetValue = if (status == TaskStatus.COMPLETED_ON_TIME) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "check_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeOffset.value }
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(18.dp),
        border = frostBorderStroke(isHighlighted = isActiveNow && status == TaskStatus.PENDING),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActiveNow) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleComplete)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Animated Check / Status Button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .scale(checkScale)
                    .clip(CircleShape)
                    .background(
                        when (status) {
                            TaskStatus.COMPLETED_ON_TIME -> IntizomGreen
                            TaskStatus.COMPLETED_LATE -> IntizomGold
                            TaskStatus.SKIPPED -> IntizomRed
                            TaskStatus.PENDING -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                    .clickable(onClick = onToggleComplete)
                    .testTag("task_toggle_${task.id}"),
                contentAlignment = Alignment.Center
            ) {
                when (status) {
                    TaskStatus.COMPLETED_ON_TIME, TaskStatus.COMPLETED_LATE -> {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Bajarildi",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    TaskStatus.SKIPPED -> {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "O'tkazib yuborildi",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    TaskStatus.PENDING -> {
                        Icon(
                            imageVector = categoryIcon(task.category),
                            contentDescription = task.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatTimeRange(task.startMinutes, task.endMinutes),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = if (isActiveNow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isActiveNow && status == TaskStatus.PENDING) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = IntizomGold,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "HOZIR",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1E1B18),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (status == TaskStatus.SKIPPED) TextDecoration.LineThrough else TextDecoration.None
                )
                if (status != TaskStatus.PENDING) {
                    val detailText = when (status) {
                        TaskStatus.COMPLETED_ON_TIME -> "Vaqtida bajarildi • +${task.pointsEarned} ball"
                        TaskStatus.COMPLETED_LATE -> "${task.delayMinutes} daq kechikdi • -${task.penaltyPoints} ball"
                        TaskStatus.SKIPPED -> "O'tkazib yuborildi • -${task.penaltyPoints} ball"
                        TaskStatus.PENDING -> ""
                    }
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.bodySmall,
                        color = when (status) {
                            TaskStatus.COMPLETED_ON_TIME -> IntizomGreen
                            TaskStatus.COMPLETED_LATE -> IntizomGold
                            TaskStatus.SKIPPED -> IntizomRed
                            TaskStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when (status) {
                        TaskStatus.COMPLETED_ON_TIME -> IntizomGreen.copy(alpha = 0.15f)
                        TaskStatus.COMPLETED_LATE, TaskStatus.SKIPPED -> IntizomRed.copy(alpha = 0.15f)
                        TaskStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    val badgeText = when (status) {
                        TaskStatus.COMPLETED_ON_TIME -> "+${task.pointsEarned}"
                        TaskStatus.COMPLETED_LATE -> "-${task.penaltyPoints}"
                        TaskStatus.SKIPPED -> "-${task.penaltyPoints}"
                        TaskStatus.PENDING -> "+${task.basePoints}"
                    }
                    val badgeColor = when (status) {
                        TaskStatus.COMPLETED_ON_TIME -> IntizomGreen
                        TaskStatus.COMPLETED_LATE, TaskStatus.SKIPPED -> IntizomRed
                        TaskStatus.PENDING -> MaterialTheme.colorScheme.onSecondaryContainer
                    }
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (status == TaskStatus.PENDING) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onStartFocus != null) {
                            IconButton(
                                onClick = onStartFocus,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("task_focus_${task.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Fokus rejimida boshlash",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onSkip,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("task_skip_${task.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Vazifani o'tkazib yuborish",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ChartBarItem(val label: String, val value: Int)

@Composable
fun DisciplineBarChart(
    items: List<ChartBarItem>,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val primaryColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val maxAbs = (items.maxOfOrNull { kotlin.math.abs(it.value) } ?: 100).coerceAtLeast(20)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val barSlot = size.width / items.size.coerceAtLeast(1)
            val barWidth = (barSlot * 0.56f).coerceAtMost(36.dp.toPx())
            val chartHeight = size.height - 22.dp.toPx()

            items.forEachIndexed { idx, item ->
                val ratio = (item.value.coerceAtLeast(0).toFloat() / maxAbs.toFloat()).coerceIn(0.04f, 1f)
                val barHeight = if (item.value < 0) 10.dp.toPx() else chartHeight * ratio
                val left = idx * barSlot + (barSlot - barWidth) / 2f
                val top = chartHeight - barHeight

                val color = when {
                    item.value < 0 -> IntizomRed
                    item.value >= 80 -> IntizomGreen
                    else -> primaryColor
                }

                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            items.forEach { item ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor
                    )
                    Text(
                        text = "${item.value}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = if (item.value < 0) IntizomRed else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun DisciplineLineChart(
    values: List<Int>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    if (values.isEmpty()) return
    val lineColor = IntizomGold
    val fillBrush = Brush.verticalGradient(
        listOf(IntizomGold.copy(alpha = 0.35f), Color.Transparent)
    )
    val maxVal = (values.maxOrNull() ?: 100).coerceAtLeast(100)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            if (values.size == 1) {
                drawCircle(
                    color = lineColor,
                    radius = 6.dp.toPx(),
                    center = Offset(size.width / 2f, size.height / 2f)
                )
                return@Canvas
            }
            val stepX = size.width / (values.size - 1).coerceAtLeast(1)
            val points = values.mapIndexed { idx, v ->
                val x = idx * stepX
                val y = size.height - (v.coerceIn(0, maxVal).toFloat() / maxVal.toFloat()) * size.height
                Offset(x, y)
            }
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            val areaPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
            }
            drawPath(areaPath, brush = fillBrush)
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            points.forEach { p ->
                drawCircle(color = Color.White, radius = 5.dp.toPx(), center = p)
                drawCircle(color = lineColor, radius = 3.dp.toPx(), center = p)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DisciplinePieChart(
    onTimeCount: Int,
    lateCount: Int,
    skippedCount: Int,
    modifier: Modifier = Modifier
) {
    val total = (onTimeCount + lateCount + skippedCount).coerceAtLeast(1)
    val onTimeSweep = (onTimeCount.toFloat() / total) * 360f
    val lateSweep = (lateCount.toFloat() / total) * 360f
    val skippedSweep = (skippedCount.toFloat() / total) * 360f

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier.size(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 20.dp.toPx()
                if (onTimeCount + lateCount + skippedCount == 0) {
                    drawArc(
                        color = Color.Gray.copy(alpha = 0.25f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(stroke)
                    )
                } else {
                    var start = -90f
                    if (onTimeSweep > 0f) {
                        drawArc(IntizomGreen, start, onTimeSweep, false, style = Stroke(stroke))
                        start += onTimeSweep
                    }
                    if (lateSweep > 0f) {
                        drawArc(IntizomGold, start, lateSweep, false, style = Stroke(stroke))
                        start += lateSweep
                    }
                    if (skippedSweep > 0f) {
                        drawArc(IntizomRed, start, skippedSweep, false, style = Stroke(stroke))
                    }
                }
            }
            Text(
                text = "${if (onTimeCount + lateCount + skippedCount == 0) 0 else (onTimeCount * 100 / total)}%",
                style = MaterialTheme.typography.titleLarge,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PieLegendRow("Vaqtida bajarilgan", onTimeCount, IntizomGreen)
            PieLegendRow("Kechikib bajarilgan", lateCount, IntizomGold)
            PieLegendRow("O'tkazib yuborilgan", skippedCount, IntizomRed)
        }
    }
}

@Composable
private fun PieLegendRow(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label: $count",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun MonthlyConsistencyHeatmap(
    summaries: List<DailySummaryEntity>,
    referenceDate: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    val map = remember(summaries) { summaries.associateBy { it.dateIso } }
    val days = remember(referenceDate) {
        (29 downTo 0).map { referenceDate.minusDays(it.toLong()) }
    }
    val emptyCell = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val lowCell = IntizomRed.copy(alpha = 0.48f)
    val midCell = IntizomGold.copy(alpha = 0.72f)
    val highCell = IntizomPineEmerald.copy(alpha = 0.78f)
    val perfectCell = IntizomGreen

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        days.chunked(6).forEach { weekRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekRow.forEach { day ->
                    val summary = map[day.toString()]
                    val percent = summary?.disciplinePercent
                    val cellColor = when {
                        summary == null || summary.totalTasks == 0 -> emptyCell
                        percent != null && percent >= 95 -> perfectCell
                        percent != null && percent >= 80 -> highCell
                        percent != null && percent >= 50 -> midCell
                        else -> lowCell
                    }
                    val isToday = day == referenceDate
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.15f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(cellColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${day.dayOfMonth}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                            color = if (summary == null || summary.totalTasks == 0) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                Color.White
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeatmapLegendDot(emptyCell, "Yo'q")
            HeatmapLegendDot(lowCell, "<50%")
            HeatmapLegendDot(midCell, "50–79%")
            HeatmapLegendDot(highCell, "80–94%")
            HeatmapLegendDot(perfectCell, "100%")
        }
    }
}

@Composable
private fun HeatmapLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
