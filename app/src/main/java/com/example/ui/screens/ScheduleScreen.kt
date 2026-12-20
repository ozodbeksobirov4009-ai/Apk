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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyTaskRecordEntity
import com.example.data.local.ScheduleTemplateEntity
import com.example.domain.TaskCategory
import com.example.domain.TaskStatus
import com.example.domain.dayOfWeekNameUz
import com.example.domain.dayOfWeekShortUz
import com.example.domain.formatMinutes
import com.example.domain.formatTimeRange
import com.example.ui.components.categoryIcon
import com.example.ui.theme.IntizomGold
import com.example.ui.theme.IntizomGreen
import com.example.ui.theme.IntizomRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.time.LocalDate

@Composable
fun ScheduleScreen(
    selectedDayOfWeek: Int,
    templates: List<ScheduleTemplateEntity>,
    dayNote: String,
    todayTasks: List<DailyTaskRecordEntity>,
    onSelectDay: (Int) -> Unit,
    onSaveTemplate: (ScheduleTemplateEntity) -> Unit,
    onDeleteTemplate: (ScheduleTemplateEntity) -> Unit,
    onSaveDayNote: (String) -> Unit,
    onResetDefaults: () -> Unit
) {
    val todayDayOfWeek = LocalDate.now().dayOfWeek.value
    var editingTemplate by remember { mutableStateOf<ScheduleTemplateEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var noteDraft by remember(dayNote) { mutableStateOf(dayNote) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTemplate = null
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_schedule_task_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Yangi vazifa qo'shish")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Kunlik tartib",
                                style = MaterialTheme.typography.headlineLarge
                            )
                            Text(
                                text = "${dayOfWeekNameUz(selectedDayOfWeek)} jadvali",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reset_schedule_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Restore,
                                contentDescription = "Standart jadvalni tiklash"
                            )
                        }
                    }
                }

                // Day chips Mon-Sun
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items((1..7).toList()) { day ->
                            FilterChip(
                                selected = day == selectedDayOfWeek,
                                onClick = { onSelectDay(day) },
                                label = {
                                    Text(
                                        text = if (day == 7) "Yakshanba" else dayOfWeekShortUz(day),
                                        fontWeight = if (day == selectedDayOfWeek) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("day_chip_$day")
                            )
                        }
                    }
                }

                if (selectedDayOfWeek == 7) {
                    item {
                        Surface(
                            color = IntizomGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🌟 Yakshanba — Maktab va repititor yo'q! Ko'proq takrorlash (+25 ball), haftalik tahlil, kitob o'qish va oilaviy vaqt.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Per-day note card
                item {
                    Card(
                        onClick = {
                            noteDraft = dayNote
                            showNoteDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${dayOfWeekNameUz(selectedDayOfWeek)} uchun eslatma",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = dayNote.ifBlank { "Ushbu kun uchun maxsus izoh qo'shish..." },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Icon(Icons.Filled.Edit, contentDescription = "Izohni tahrirlash")
                        }
                    }
                }

                items(templates, key = { it.id }) { template ->
                    val matchingToday = if (selectedDayOfWeek == todayDayOfWeek) {
                        todayTasks.firstOrNull { it.templateId == template.id || it.title == template.title }
                    } else null
                    val status = matchingToday?.let {
                        runCatching { TaskStatus.valueOf(it.status) }.getOrNull()
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("schedule_item_${template.id}"),
                        onClick = {
                            editingTemplate = template
                            showAddDialog = true
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = categoryIcon(template.category),
                                contentDescription = template.title,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formatTimeRange(template.startMinutes, template.endMinutes),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "+${template.basePoints} ball",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IntizomGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = template.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (status != null) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val (icon, text, color) = when (status) {
                                            TaskStatus.COMPLETED_ON_TIME -> Triple(Icons.Filled.CheckCircle, "Bajarildi", IntizomGreen)
                                            TaskStatus.COMPLETED_LATE -> Triple(Icons.Filled.CheckCircle, "Kechikib bajarildi", IntizomGold)
                                            TaskStatus.SKIPPED -> Triple(Icons.Filled.Cancel, "O'tkazildi", IntizomRed)
                                            TaskStatus.PENDING -> Triple(Icons.Filled.Schedule, "Kutayapti", MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text, style = MaterialTheme.typography.labelSmall, color = color)
                                    }
                                }
                            }
                            Switch(
                                checked = template.isEnabled,
                                onCheckedChange = { enabled ->
                                    onSaveTemplate(template.copy(isEnabled = enabled))
                                }
                            )
                            IconButton(
                                onClick = { onDeleteTemplate(template) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Vazifani o'chirish",
                                    tint = IntizomRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ScheduleEditDialog(
            initial = editingTemplate,
            dayOfWeek = selectedDayOfWeek,
            onDismiss = { showAddDialog = false },
            onSave = { updated ->
                onSaveTemplate(updated)
                showAddDialog = false
            }
        )
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("${dayOfWeekNameUz(selectedDayOfWeek)} izohi") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("Kunlik reja yoki eslatma") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveDayNote(noteDraft)
                    showNoteDialog = false
                }) { Text("Saqlash") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("Bekor qilish") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Standart tartibni tiklash") },
            text = { Text("Barcha kunlik jadvallar dastlabki standart holatga qaytarilsinmi?") },
            confirmButton = {
                Button(onClick = {
                    onResetDefaults()
                    showResetConfirm = false
                }) { Text("Ha, tiklash") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Bekor qilish") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleEditDialog(
    initial: ScheduleTemplateEntity?,
    dayOfWeek: Int,
    onDismiss: () -> Unit,
    onSave: (ScheduleTemplateEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var startText by remember { mutableStateOf(formatMinutes(initial?.startMinutes ?: 9 * 60)) }
    var endText by remember { mutableStateOf(formatMinutes(initial?.endMinutes ?: 9 * 60)) }
    var pointsText by remember { mutableStateOf((initial?.basePoints ?: 10).toString()) }
    var selectedCategory by remember {
        mutableStateOf(
            initial?.category?.let { runCatching { TaskCategory.valueOf(it) }.getOrNull() }
                ?: TaskCategory.CUSTOM
        )
    }
    var categoryExpanded by remember { mutableStateOf(false) }

    fun parseTimeToMinutes(raw: String, fallback: Int): Int {
        val trimmed = raw.trim()
        if (trimmed == "24:00") return 1440
        val parts = trimmed.split(":")
        if (parts.size != 2) return fallback
        val h = parts[0].toIntOrNull()?.coerceIn(0, 23) ?: return fallback
        val m = parts[1].toIntOrNull()?.coerceIn(0, 59) ?: return fallback
        return h * 60 + m
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Yangi vazifa" else "Vazifani tahrirlash") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Vazifa nomi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startText,
                        onValueChange = { startText = it },
                        label = { Text("Boshlanish (HH:MM)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endText,
                        onValueChange = { endText = it },
                        label = { Text("Tugash (HH:MM)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { pointsText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Ball qiymati") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory.displayNameUz,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Turkum") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        TaskCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayNameUz) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    val startMin = parseTimeToMinutes(startText, initial?.startMinutes ?: 540)
                    val endMin = parseTimeToMinutes(endText, startMin).coerceAtLeast(startMin)
                    val pts = pointsText.toIntOrNull()?.coerceIn(1, 100) ?: 10
                    onSave(
                        (initial ?: ScheduleTemplateEntity(
                            dayOfWeek = dayOfWeek,
                            title = title.trim(),
                            startMinutes = startMin,
                            endMinutes = endMin,
                            basePoints = pts,
                            category = selectedCategory.name
                        )).copy(
                            title = title.trim(),
                            startMinutes = startMin,
                            endMinutes = endMin,
                            basePoints = pts,
                            category = selectedCategory.name
                        )
                    )
                }
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bekor qilish") }
        }
    )
}
