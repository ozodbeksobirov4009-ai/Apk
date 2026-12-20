package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RestorePage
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsPrefs
import com.example.domain.SoundPreference
import com.example.domain.ThemePreference
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettingsPrefs,
    onSetTheme: (ThemePreference) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetWaterReminders: (Boolean) -> Unit,
    onSetSound: (SoundPreference) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onTestNotification: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onExportBackupJson: suspend () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = onExportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                if (!json.isNullOrBlank()) {
                    onRestoreBackupJson(json)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sozlamalar") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Theme
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Ko'rinish rejimi", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemePreference.entries.forEach { mode ->
                                    FilterChip(
                                        selected = settings.themePreference == mode,
                                        onClick = { onSetTheme(mode) },
                                        label = { Text(mode.labelUz) },
                                        modifier = Modifier.testTag("theme_${mode.name}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Notifications & Water
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Bildirishnomalar", style = MaterialTheme.typography.titleMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Vazifa va hisobot eslatmalari", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        "5 daq oldin, vaqtida, kechikish va 24:00 eslatmalari",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = settings.notificationsEnabled,
                                    onCheckedChange = onSetNotifications,
                                    modifier = Modifier.testTag("switch_notifications")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Suv ichish eslatmasi", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        "Kun davomida har 2 soatda suv ichishni eslatish",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = settings.waterRemindersEnabled,
                                    onCheckedChange = onSetWaterReminders
                                )
                            }

                            OutlinedButton(
                                onClick = onTestNotification,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sinov bildirishnomasini yuborish")
                            }
                        }
                    }
                }

                // Sound & Haptics
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Tovush va tebranish", style = MaterialTheme.typography.titleMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SoundPreference.entries.take(2).forEach { sp ->
                                    FilterChip(
                                        selected = settings.soundPreference == sp,
                                        onClick = { onSetSound(sp) },
                                        label = { Text(sp.labelUz) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SoundPreference.entries.drop(2).forEach { sp ->
                                    FilterChip(
                                        selected = settings.soundPreference == sp,
                                        onClick = { onSetSound(sp) },
                                        label = { Text(sp.labelUz) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Tugmalarda tebranish (Haptic)", style = MaterialTheme.typography.bodyLarge)
                                Switch(
                                    checked = settings.hapticsEnabled,
                                    onCheckedChange = onSetHaptics
                                )
                            }
                        }
                    }
                }

                // Schedule & Backup
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Jadval va zaxira nusxa (Offline Backup)", style = MaterialTheme.typography.titleMedium)
                            OutlinedButton(
                                onClick = onNavigateToSchedule,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.EditCalendar, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Kunlik vazifalarni tahrirlash")
                            }
                            Button(
                                onClick = {
                                    exportLauncher.launch("INTIZOM_backup_${LocalDate.now()}.json")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("backup_export_button")
                            ) {
                                Icon(Icons.Filled.Backup, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Zaxira nusxa yaratish (JSON)")
                            }
                            OutlinedButton(
                                onClick = {
                                    restoreLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("backup_restore_button")
                            ) {
                                Icon(Icons.Filled.RestorePage, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Zaxiradan tiklash (JSON)")
                            }
                        }
                    }
                }

                // Language Info
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ilova tili", style = MaterialTheme.typography.titleSmall)
                            Text("O'zbek tili (100% offline)", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
