package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RestorePage
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.blocker.YouTubeBlockerUtils
import com.example.data.local.AppSettingsPrefs
import com.example.domain.SoundPreference
import com.example.domain.ThemePreference
import com.example.ui.components.YouTubePermissionDisclosureDialog
import com.example.ui.components.frostBorderStroke
import com.example.ui.components.rememberYouTubeBlockerPermissionGranted
import com.example.ui.theme.IntizomGreen
import com.example.ui.theme.IntizomIceCyan
import com.example.ui.theme.IntizomRed
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettingsPrefs,
    onSetTheme: (ThemePreference) -> Unit,
    onSetSnowfall: (Boolean) -> Unit,
    onSetStrictMode: (Boolean) -> Unit,
    onSetYoutubeBlockerEnabled: (Boolean) -> Unit,
    onSetYoutubePenaltyPoints: (Int) -> Unit,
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
    val ytPermissionGranted = rememberYouTubeBlockerPermissionGranted()
    var showYtDisclosure by remember { mutableStateOf(false) }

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
                // Theme (5 options with FlowRow wrapping)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = frostBorderStroke(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Ko'rinish rejimi", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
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

                // Winter Visuals & Strict Control Mode
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = frostBorderStroke(isHighlighted = true),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Qishki bezak va qat'iy nazorat", style = MaterialTheme.typography.titleMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AcUnit,
                                        contentDescription = null,
                                        tint = IntizomIceCyan
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Qor yog'ishi animatsiyasi", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            "Ekranda yengil va sokin qishki qor zarrachalari",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.snowfallEnabled,
                                    onCheckedChange = onSetSnowfall,
                                    modifier = Modifier.testTag("switch_snowfall")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Qat'iy nazorat (Strict Mode)", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            "Vazifani o'tkazishda halol sabab va qaytarishda tasdiq so'raydi",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.strictModeEnabled,
                                    onCheckedChange = onSetStrictMode,
                                    modifier = Modifier.testTag("switch_strict_mode")
                                )
                            }
                        }
                    }
                }

                // YouTube Blocker & Phone Control Permission
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = frostBorderStroke(isHighlighted = true),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Block,
                                        contentDescription = null,
                                        tint = if (ytPermissionGranted) IntizomGreen else IntizomRed
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "YouTube va 18+ Bloklovchi",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Surface(
                                    color = (if (ytPermissionGranted) IntizomGreen else IntizomRed).copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (ytPermissionGranted) "Ruhsat bor" else "Ruhsat yo'q",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ytPermissionGranted) IntizomGreen else IntizomRed,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = "YouTube ilovasi/saytlari hamda barcha 18+ (nomaqbul) saytlar brauzerda ochilsa, darhol chiqarib yuboradi va jarima soladi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Surface(
                                color = IntizomRed.copy(alpha = 0.10f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = null,
                                                tint = IntizomRed,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "18+ saytlarni bloklash",
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "DOIMIY YOQILGAN (o'chirib bo'lmaydi) • -50 ball jarima",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = IntizomRed,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Switch(
                                        checked = true,
                                        onCheckedChange = null,
                                        enabled = false,
                                        modifier = Modifier.testTag("switch_adult_blocker_locked")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("YouTube bloklashni yoqish", style = MaterialTheme.typography.bodyLarge)
                                Switch(
                                    checked = settings.youtubeBlockerEnabled,
                                    onCheckedChange = onSetYoutubeBlockerEnabled,
                                    modifier = Modifier.testTag("switch_youtube_blocker")
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "Har bir kirish uchun jarima:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(15, 30, 50, 100).forEach { pts ->
                                        FilterChip(
                                            selected = settings.youtubePenaltyPoints == pts,
                                            onClick = { onSetYoutubePenaltyPoints(pts) },
                                            label = { Text("-$pts ball") },
                                            modifier = Modifier.testTag("yt_penalty_$pts")
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { showYtDisclosure = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (ytPermissionGranted) MaterialTheme.colorScheme.primary else IntizomRed
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_youtube_permission_button")
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (ytPermissionGranted) "Telefon boshqaruvi sozlamalarini ko'rish"
                                    else "Telefon boshqaruviga ruhsat berish"
                                )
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
                        border = frostBorderStroke(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Jadval va zaxira nusxa (Offline Backup)", style = MaterialTheme.typography.titleMedium)
                            Surface(
                                color = IntizomGreen.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        tint = IntizomGreen
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "v2.2 xavfsiz yangilanish: eski ballar, vazifalar, hisobotlar va nishonlaringiz o'chib ketmaydi.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IntizomGreen,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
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

    if (showYtDisclosure) {
        YouTubePermissionDisclosureDialog(
            penaltyPoints = settings.youtubePenaltyPoints,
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
