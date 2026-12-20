package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyReportEntity
import com.example.domain.MoodType
import java.time.LocalDate

@Composable
fun DailyReportScreen(
    todayReport: DailyReportEntity?,
    allReports: List<DailyReportEntity>,
    onSaveReport: (
        qHowWasDay: String,
        qWhatWentWell: String,
        qWhatToImprove: String,
        qTomorrowGoal: String,
        mood: MoodType
    ) -> Unit
) {
    var qHowWasDay by remember(todayReport?.dateIso) { mutableStateOf(todayReport?.qHowWasDay ?: "") }
    var qWhatWentWell by remember(todayReport?.dateIso) { mutableStateOf(todayReport?.qWhatWentWell ?: "") }
    var qWhatToImprove by remember(todayReport?.dateIso) { mutableStateOf(todayReport?.qWhatToImprove ?: "") }
    var qTomorrowGoal by remember(todayReport?.dateIso) { mutableStateOf(todayReport?.qTomorrowGoal ?: "") }
    var selectedMood by remember(todayReport?.dateIso) {
        mutableStateOf(
            todayReport?.mood?.let { runCatching { MoodType.valueOf(it) }.getOrNull() }
                ?: MoodType.GOOD
        )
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
                Column {
                    Text("Kunlik hisobot", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = "${LocalDate.now()} • Har kuni 24:00 da o'zini tahlil qilish",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Mood Selector
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Bugungi kayfiyat qanday?",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MoodType.entries.forEach { mood ->
                                val isSelected = mood == selectedMood
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        )
                                        .clickable { selectedMood = mood }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                        .testTag("mood_${mood.name}")
                                ) {
                                    Text(text = mood.emoji, fontSize = 26.sp)
                                    Text(
                                        text = mood.labelUz,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4 Reflection Questions
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = qHowWasDay,
                            onValueChange = { qHowWasDay = it },
                            label = { Text("1. Bugun qanday o'tdi?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("report_q1"),
                            minLines = 2
                        )
                        OutlinedTextField(
                            value = qWhatWentWell,
                            onValueChange = { qWhatWentWell = it },
                            label = { Text("2. Nima yaxshi bo'ldi?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("report_q2"),
                            minLines = 2
                        )
                        OutlinedTextField(
                            value = qWhatToImprove,
                            onValueChange = { qWhatToImprove = it },
                            label = { Text("3. Nimani yaxshilash kerak?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("report_q3"),
                            minLines = 2
                        )
                        OutlinedTextField(
                            value = qTomorrowGoal,
                            onValueChange = { qTomorrowGoal = it },
                            label = { Text("4. Ertangi kun uchun asosiy maqsad?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("report_q4"),
                            minLines = 2
                        )

                        Button(
                            onClick = {
                                onSaveReport(
                                    qHowWasDay,
                                    qWhatWentWell,
                                    qWhatToImprove,
                                    qTomorrowGoal,
                                    selectedMood
                                )
                            },
                            enabled = qHowWasDay.isNotBlank() || qTomorrowGoal.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_report_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(if (todayReport == null) "Hisobotni saqlash (+10 ball)" else "Hisobotni yangilash")
                        }
                    }
                }
            }

            if (allReports.isNotEmpty()) {
                item {
                    Text(
                        text = "Oldingi hisobotlar tarixi",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                items(allReports, key = { it.dateIso }) { report ->
                    val mood = runCatching { MoodType.valueOf(report.mood) }.getOrDefault(MoodType.GOOD)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = report.dateIso,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "${mood.emoji} ${mood.labelUz}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (report.qHowWasDay.isNotBlank()) {
                                Text("Kun: ${report.qHowWasDay}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (report.qWhatWentWell.isNotBlank()) {
                                Text("Yaxshi: ${report.qWhatWentWell}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (report.qWhatToImprove.isNotBlank()) {
                                Text("Yaxshilash: ${report.qWhatToImprove}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (report.qTomorrowGoal.isNotBlank()) {
                                Text(
                                    "Maqsad: ${report.qTomorrowGoal}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
