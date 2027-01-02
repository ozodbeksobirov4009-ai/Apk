package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DailySummaryEntity
import com.example.data.local.DailyTaskRecordEntity
import com.example.data.local.SelfControlLogEntity
import com.example.domain.MonthlyReportSummary
import com.example.domain.SelfControlType
import com.example.domain.StatsPeriod
import com.example.domain.TaskStatus
import com.example.domain.dayOfWeekShortUz
import com.example.ui.components.ChartBarItem
import com.example.ui.components.DisciplineBarChart
import com.example.ui.components.DisciplineLineChart
import com.example.ui.components.DisciplinePieChart
import com.example.ui.components.MonthlyConsistencyHeatmap
import com.example.ui.components.frostBorderStroke
import com.example.ui.theme.IntizomGold
import com.example.ui.theme.IntizomGreen
import com.example.ui.theme.IntizomRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.utils.ReportExporter
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun StatisticsScreen(
    selectedPeriod: StatsPeriod,
    allSummaries: List<DailySummaryEntity>,
    todayTasks: List<DailyTaskRecordEntity>,
    allSelfControlLogs: List<SelfControlLogEntity>,
    streakDays: Int,
    monthlyReport: MonthlyReportSummary?,
    onSelectPeriod: (StatsPeriod) -> Unit,
    onExportPdf: () -> File?,
    onExportImage: () -> File?
) {
    val context = LocalContext.current
    val today = LocalDate.now()
    val summaryMap = allSummaries.associateBy { it.dateIso }

    val barItems: List<ChartBarItem>
    val lineValues: List<Int>
    val lineLabels: List<String>

    when (selectedPeriod) {
        StatsPeriod.DAILY -> {
            val todaySum = summaryMap[today.toString()]
            barItems = listOf(
                ChartBarItem("Olgan", todaySum?.baseEarned ?: 0),
                ChartBarItem("Jarima", -(todaySum?.penalties ?: 0)),
                ChartBarItem("Bonus", todaySum?.dailyBonusAwarded ?: 0),
                ChartBarItem("Jami", todaySum?.totalDayScore ?: 0)
            )
            lineValues = listOf(0, todaySum?.disciplinePercent ?: 0)
            lineLabels = listOf("00:00", "Hozir")
        }
        StatsPeriod.WEEKLY -> {
            val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
            barItems = days.map { d ->
                ChartBarItem(
                    label = dayOfWeekShortUz(d.dayOfWeek.value),
                    value = summaryMap[d.toString()]?.totalDayScore ?: 0
                )
            }
            lineValues = days.map { d -> summaryMap[d.toString()]?.disciplinePercent ?: 0 }
            lineLabels = days.map { d -> dayOfWeekShortUz(d.dayOfWeek.value) }
        }
        StatsPeriod.MONTHLY -> {
            val ym = YearMonth.from(today)
            val weeks = listOf(1..7, 8..14, 15..21, 22..ym.lengthOfMonth())
            barItems = weeks.mapIndexed { idx, range ->
                val pts = range.sumOf { dayNum ->
                    val iso = ym.atDay(dayNum).toString()
                    summaryMap[iso]?.totalDayScore ?: 0
                }
                ChartBarItem("${idx + 1}-haf", pts)
            }
            lineValues = weeks.map { range ->
                val list = range.mapNotNull { dayNum -> summaryMap[ym.atDay(dayNum).toString()]?.disciplinePercent }
                if (list.isEmpty()) 0 else list.average().toInt()
            }
            lineLabels = listOf("1-haf", "2-haf", "3-haf", "4-haf")
        }
        StatsPeriod.YEARLY -> {
            val months = (5 downTo 0).map { YearMonth.from(today).minusMonths(it.toLong()) }
            barItems = months.map { m ->
                val prefix = m.toString()
                val pts = allSummaries.filter { it.dateIso.startsWith(prefix) }.sumOf { it.totalDayScore }
                ChartBarItem("${m.monthValue}-oy", pts)
            }
            lineValues = months.map { m ->
                val list = allSummaries.filter { it.dateIso.startsWith(m.toString()) }
                if (list.isEmpty()) 0 else list.map { it.disciplinePercent }.average().toInt()
            }
            lineLabels = months.map { "${it.monthValue}-oy" }
        }
    }

    val bestDay = allSummaries.maxByOrNull { it.totalDayScore }
    val worstDay = allSummaries.minByOrNull { it.totalDayScore }
    val avgScore = if (allSummaries.isEmpty()) 0.0 else allSummaries.map { it.totalDayScore }.average()
    val avgPercent = if (allSummaries.isEmpty()) 0 else allSummaries.map { it.disciplinePercent }.average().toInt()

    val onTimeCount = if (selectedPeriod == StatsPeriod.DAILY) {
        todayTasks.count { it.status == TaskStatus.COMPLETED_ON_TIME.name }
    } else {
        allSummaries.sumOf { it.completedOnTime }
    }
    val lateCount = if (selectedPeriod == StatsPeriod.DAILY) {
        todayTasks.count { it.status == TaskStatus.COMPLETED_LATE.name }
    } else {
        allSummaries.sumOf { it.completedLate }
    }
    val skippedCount = if (selectedPeriod == StatsPeriod.DAILY) {
        todayTasks.count { it.status == TaskStatus.SKIPPED.name }
    } else {
        allSummaries.sumOf { it.skipped }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Statistika va tahlil", style = MaterialTheme.typography.headlineLarge)
            }

            // Period Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatsPeriod.entries.forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { onSelectPeriod(period) },
                            label = { Text(period.labelUz) },
                            modifier = Modifier.testTag("stats_period_${period.name}")
                        )
                    }
                }
            }

            // Key Metrics Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        title = "Intizom foizi",
                        value = "$avgPercent%",
                        accentColor = IntizomGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "O'rtacha ball",
                        value = String.format("%.1f", avgScore),
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "Streak",
                        value = "$streakDays kun",
                        accentColor = IntizomGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Best & Worst Day
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        title = "Eng yaxshi kun",
                        value = bestDay?.let { "${it.totalDayScore} ball" } ?: "—",
                        subtitle = bestDay?.dateIso ?: "Ma'lumot yo'q",
                        accentColor = IntizomGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "Eng yomon kun",
                        value = worstDay?.let { "${it.totalDayScore} ball" } ?: "—",
                        subtitle = worstDay?.dateIso ?: "Ma'lumot yo'q",
                        accentColor = IntizomRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 30-Day Winter Consistency Heatmap
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("❄️ 30 kunlik intizom xaritasi", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        MonthlyConsistencyHeatmap(
                            summaries = allSummaries,
                            referenceDate = today
                        )
                    }
                }
            }

            // Self-Control Summary Card
            item {
                val victories = allSelfControlLogs.count {
                    it.type == SelfControlType.PHONE_AWAY.name || it.type == SelfControlType.BEAT_LAZINESS.name
                }
                val slips = allSelfControlLogs.count {
                    it.type == SelfControlType.DISTRACTED.name ||
                        it.type == SelfControlType.YOUTUBE_VIOLATION.name ||
                        it.type == SelfControlType.ADULT_SITE_VIOLATION.name
                }
                val ytBlocks = allSelfControlLogs.count {
                    it.type == SelfControlType.YOUTUBE_VIOLATION.name
                }
                val adultBlocks = allSelfControlLogs.count {
                    it.type == SelfControlType.ADULT_SITE_VIOLATION.name
                }
                val netDelta = allSelfControlLogs.sumOf { it.pointsDelta }
                val recentReasons = allSelfControlLogs
                    .filter {
                        it.type == SelfControlType.SKIP_REASON.name ||
                            it.type == SelfControlType.YOUTUBE_VIOLATION.name ||
                            it.type == SelfControlType.ADULT_SITE_VIOLATION.name
                    }
                    .take(3)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🛡️ Nafs va chalg'ish nazorati", style = MaterialTheme.typography.titleMedium)
                            Surface(
                                color = if (netDelta >= 0) IntizomGreen.copy(alpha = 0.14f) else IntizomRed.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                val sign = if (netDelta > 0) "+" else ""
                                Text(
                                    text = "$sign$netDelta ball",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = if (netDelta >= 0) IntizomGreen else IntizomRed,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("G'alabalar: $victories", style = MaterialTheme.typography.bodyMedium, color = IntizomGreen, fontWeight = FontWeight.SemiBold)
                            Text("Chalg'ish: $slips", style = MaterialTheme.typography.bodyMedium, color = IntizomRed, fontWeight = FontWeight.SemiBold)
                        }
                        if (ytBlocks > 0) {
                            Text(
                                text = "🚫 YouTube bloklandi: $ytBlocks marta",
                                style = MaterialTheme.typography.bodySmall,
                                color = IntizomRed,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (adultBlocks > 0) {
                            Text(
                                text = "🔞 18+ bloklandi: $adultBlocks marta",
                                style = MaterialTheme.typography.bodySmall,
                                color = IntizomRed,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (recentReasons.isNotEmpty()) {
                            Text(
                                text = "So'nggi sabablar:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            recentReasons.forEach { r ->
                                Text(
                                    text = "• ${r.dateIso}: ${r.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Bar Chart
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Ballar ustunli diagrammasi", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                        DisciplineBarChart(items = barItems)
                    }
                }
            }

            // Line Chart
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Intizom dinamikasi (%)", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        DisciplineLineChart(values = lineValues, labels = lineLabels)
                    }
                }
            }

            // Pie Chart
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Bajarilgan vs O'tkazilgan", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                        DisciplinePieChart(
                            onTimeCount = onTimeCount,
                            lateCount = lateCount,
                            skippedCount = skippedCount
                        )
                    }
                }
            }

            // Monthly Report & Export
            if (monthlyReport != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "📊 Oylik hisobot: ${monthlyReport.monthLabel}",
                                style = MaterialTheme.typography.titleLarge
                            )
                            ReportLine("Umumiy yig'ilgan ball", "${monthlyReport.totalPoints} ball")
                            ReportLine("O'rtacha kunlik ball", String.format("%.1f ball", monthlyReport.averageDailyPoints))
                            ReportLine("Intizom foizi", "${monthlyReport.disciplinePercent}%")
                            ReportLine("Eng yaxshi kun", "${monthlyReport.bestDayLabel} (${monthlyReport.bestDayPoints})")
                            ReportLine("Eng yomon kun", "${monthlyReport.worstDayLabel} (${monthlyReport.worstDayPoints})")
                            ReportLine("Eng ko'p o'tkazilgan", monthlyReport.mostSkippedTask)
                            ReportLine("Eng yaxshi bajarilgan", monthlyReport.bestCompletedTask)
                            ReportLine("Daraja o'zgarishi", "${monthlyReport.levelStart.titleUz} → ${monthlyReport.levelEnd.titleUz}")

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onExportPdf()?.let { file ->
                                            ReportExporter.shareFile(
                                                context,
                                                file,
                                                "application/pdf",
                                                "Oylik PDF hisobotni ulashish"
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("export_pdf_button")
                                ) {
                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("PDF eksport")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onExportImage()?.let { file ->
                                            ReportExporter.shareFile(
                                                context,
                                                file,
                                                "image/png",
                                                "Oylik rasm natijasini ulashish"
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("export_image_button")
                                ) {
                                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Rasm (PNG)")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatKpiCard(
    title: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = JetBrainsMonoFontFamily,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ReportLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}
