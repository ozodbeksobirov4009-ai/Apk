package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.DailySummaryEntity
import com.example.data.local.EarnedBadgeEntity
import com.example.data.local.UserProfilePrefs
import com.example.domain.AppBadges
import com.example.domain.ScoringEngine
import com.example.ui.components.frostBorderStroke
import com.example.ui.theme.IntizomGold
import com.example.ui.theme.IntizomGreen
import com.example.ui.theme.IntizomIceCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.utils.ReportExporter

@Composable
fun ProfileScreen(
    profile: UserProfilePrefs,
    totalPoints: Int,
    streakDays: Int,
    allSummaries: List<DailySummaryEntity>,
    earnedBadges: List<EarnedBadgeEntity>,
    onUpdateProfile: (name: String, age: Int, goal: String) -> Unit,
    onUpdateDisciplineOath: (oath: String) -> Unit,
    onAvatarPicked: (Uri) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenChallenge: () -> Unit
) {
    val context = LocalContext.current
    val level = ScoringEngine.getLevelForPoints(totalPoints)
    val levelProgress = ScoringEngine.levelProgressFraction(totalPoints)
    val earnedMap = earnedBadges.associateBy { it.badgeId }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onAvatarPicked) }
    )

    var showEditDialog by remember { mutableStateOf(false) }
    var showOathDialog by remember { mutableStateOf(false) }

    val totalCompletedTasks = allSummaries.sumOf { it.completedOnTime + it.completedLate }
    val avgDiscipline = if (allSummaries.isEmpty()) 0 else allSummaries.map { it.disciplinePercent }.average().toInt()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Shaxsiy profil", style = MaterialTheme.typography.headlineLarge)
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_settings_button")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Sozlamalar")
                    }
                }
            }

            // Profile Identity Card with winter hero banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    border = frostBorderStroke(isHighlighted = true),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_winter_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.25f,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("pick_avatar_button")
                                ) {
                                    if (profile.avatarUri.isNotBlank()) {
                                        AsyncImage(
                                            model = profile.avatarUri,
                                            contentDescription = "Profil rasmi",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_profile_avatar),
                                            contentDescription = "Standart profil rasmi",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                            .align(Alignment.BottomEnd),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CameraAlt,
                                            contentDescription = "Rasmni o'zgartirish",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.name,
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                    Text(
                                        text = "${profile.age} yosh • Boshlangan: ${profile.startDateIso}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        color = IntizomGreen.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.VerifiedUser,
                                                contentDescription = null,
                                                tint = IntizomGreen,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "v2.0 • Ma'lumotlar himoyalangan",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = IntizomGreen,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { showEditDialog = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("edit_profile_button")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Profilni tahrirlash")
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Asosiy maqsad",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = profile.mainGoal,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Personal Discipline Oath Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discipline_oath_card"),
                    shape = RoundedCornerShape(20.dp),
                    border = frostBorderStroke(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.48f)
                    ),
                    onClick = { showOathDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📜 Shaxsiy Intizom Qasamyodi",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "“${profile.disciplineOath}”",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { showOathDialog = true },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Qasamyodni tahrirlash",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Level & Total Points Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${level.badgeEmoji} ${level.titleUz}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (level.nextLevelPoints != null) {
                                        "Keyingi darajagacha: ${(level.nextLevelPoints - totalPoints).coerceAtLeast(0)} ball"
                                    } else {
                                        "Eng oliy darajaga yetdingiz!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "$totalPoints ball",
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = IntizomGold,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        LinearProgressIndicator(
                            progress = { levelProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = IntizomGold,
                            trackColor = MaterialTheme.colorScheme.surface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProfileMiniStat("Bajarilgan vazifa", "$totalCompletedTasks")
                            ProfileMiniStat("O'rtacha intizom", "$avgDiscipline%")
                            ProfileMiniStat("Streak", "$streakDays kun")
                        }
                    }
                }
            }

            // 30-day Challenge + Share row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenChallenge,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("30 kun sinov")
                    }
                    OutlinedButton(
                        onClick = {
                            val shareText = """
                                🏆 INTIZOM ilovasidagi natijam:
                                👤 ${profile.name}
                                ⭐ Jami ball: $totalPoints ball
                                🎖 Daraja: ${level.badgeEmoji} ${level.titleUz}
                                🔥 Streak: $streakDays kun
                                📊 O'rtacha intizom: $avgDiscipline%
                            """.trimIndent()
                            ReportExporter.shareTextSummary(context, shareText)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("share_profile_score"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ulashish")
                    }
                }
            }

            // Badges Showcase
            item {
                Text(
                    text = "Yutuqlar va nishonlar (${earnedBadges.size}/${AppBadges.allBadges.size})",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppBadges.allBadges.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { badge ->
                                val unlocked = earnedMap[badge.id]
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .alpha(if (unlocked != null) 1f else 0.55f),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (unlocked != null) {
                                            IntizomGold.copy(alpha = 0.14f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(text = badge.emoji, fontSize = 28.sp)
                                        Text(
                                            text = badge.titleUz,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = badge.descriptionUz,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (unlocked != null) {
                                            Text(
                                                text = "✓ Olingan (${unlocked.unlockedDateIso})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = IntizomGreen,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showEditDialog) {
        var nameDraft by remember { mutableStateOf(profile.name) }
        var ageDraft by remember { mutableStateOf(profile.age.toString()) }
        var goalDraft by remember { mutableStateOf(profile.mainGoal) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Profilni tahrirlash") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Ismingiz") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ageDraft,
                        onValueChange = { ageDraft = it.filter { c -> c.isDigit() } },
                        label = { Text("Yoshingiz") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = goalDraft,
                        onValueChange = { goalDraft = it },
                        label = { Text("Asosiy maqsadingiz") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(
                        nameDraft,
                        ageDraft.toIntOrNull() ?: profile.age,
                        goalDraft
                    )
                    showEditDialog = false
                }) { Text("Saqlash") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Bekor qilish") }
            }
        )
    }

    if (showOathDialog) {
        var oathDraft by remember { mutableStateOf(profile.disciplineOath) }
        AlertDialog(
            onDismissRequest = { showOathDialog = false },
            title = { Text("Shaxsiy Intizom Qasamyodi") },
            text = {
                OutlinedTextField(
                    value = oathDraft,
                    onValueChange = { oathDraft = it },
                    label = { Text("O'zingizga bergan qat'iy so'zingiz") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateDisciplineOath(oathDraft)
                        showOathDialog = false
                    },
                    modifier = Modifier.testTag("save_oath_button")
                ) { Text("Saqlash") }
            },
            dismissButton = {
                TextButton(onClick = { showOathDialog = false }) { Text("Bekor qilish") }
            }
        )
    }
}

@Composable
private fun ProfileMiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
