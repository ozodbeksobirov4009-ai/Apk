package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.blocker.YouTubeBlockerUtils
import com.example.ui.theme.IntizomGold
import com.example.ui.theme.IntizomGreen
import com.example.ui.theme.IntizomRed
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun rememberYouTubeBlockerPermissionGranted(): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var granted by remember {
        mutableStateOf(YouTubeBlockerUtils.isAccessibilityServiceEnabled(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                granted = YouTubeBlockerUtils.isAccessibilityServiceEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return granted
}

@Composable
fun YouTubeGuardHomeCard(
    permissionGranted: Boolean,
    blockerEnabled: Boolean,
    penaltyPoints: Int,
    blockedTodayCount: Int,
    adultBlockedTodayCount: Int = 0,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = permissionGranted && blockerEnabled
    val accentColor = when {
        permissionGranted -> IntizomGreen
        else -> IntizomRed
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("youtube_guard_home_card"),
        shape = RoundedCornerShape(20.dp),
        border = frostBorderStroke(isHighlighted = !permissionGranted || permissionGranted),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = { if (!permissionGranted) onRequestPermission() else onOpenSettings() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        imageVector = if (permissionGranted) Icons.Filled.Shield else Icons.Filled.Block,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "YouTube va 18+ Himoya",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = when {
                            isActive -> "FAOL • -$penaltyPoints"
                            permissionGranted -> "18+ FAOL"
                            else -> "RUHSAT KERAK"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = IntizomRed.copy(alpha = 0.13f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = IntizomRed,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "18+ DOIMIY FAOL",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = IntizomRed
                        )
                    }
                }
                if (adultBlockedTodayCount > 0) {
                    Text(
                        text = "🔞 Bugun: $adultBlockedTodayCount marta",
                        style = MaterialTheme.typography.labelSmall,
                        color = IntizomRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = when {
                    !permissionGranted ->
                        "YouTube va barcha 18+ saytlarni bloklash uchun telefon boshqaruviga ruhsat bering. 18+ himoya o'chirib bo'lmaydi."
                    isActive ->
                        "YouTube (-$penaltyPoints) va 18+ saytlar (-50, doimiy) bloklangan. Bugun YouTube bloklandi: $blockedTodayCount marta."
                    else ->
                        "18+ saytlarni bloklash doimiy yoqilgan (-50 ball). YouTube bloklash vaqtincha o'chirilgan."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!permissionGranted) {
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = IntizomRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grant_youtube_permission_home_button")
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Telefon boshqaruviga ruhsat berish")
                }
            }
        }
    }
}

@Composable
fun YouTubePermissionDisclosureDialog(
    penaltyPoints: Int,
    onConfirmOpenSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = IntizomRed,
                modifier = Modifier.size(30.dp)
            )
        },
        title = { Text("YouTube va 18+ bloklash ruhsati") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "INTIZOM YouTube ilovasi, brauzerdagi youtube.com / youtu.be hamda barcha 18+ (nomaqbul) saytlarni aniqlab, sizni darhol chiqarib yuborishi va jarima yozishi (YouTube: -$penaltyPoints ball, 18+: -50 ball) uchun «Maxsus imkoniyatlar (Accessibility)» ruhsatini so'raydi. 18+ himoya ilova ichida doimiy yoqilgan bo'ladi.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = IntizomGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "🔒 Maxfiylik kafolati: shaxsiy xabarlar, parollar va boshqa ilovalaringiz ma'lumotlari o'qilmaydi va hech qayerga yuborilmaydi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IntizomGreen,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Surface(
                    color = IntizomGold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = IntizomGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Android 13+ da tugma kulrang bo'lsa:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "1. «Ilova sozlamalari»ni bosing → yuqori o'ngdagi 3 nuqta → «Cheklangan sozlamalarga ruhsat berish».\n2. So'ng Accessibility ro'yxatidan «INTIZOM — YouTube va 18+ Bloklovchi»ni yoqing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onOpenAppInfo,
                            modifier = Modifier.testTag("open_app_info_restricted_button")
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ilova sozlamalarini ochish")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmOpenSettings,
                colors = ButtonDefaults.buttonColors(containerColor = IntizomRed),
                modifier = Modifier.testTag("confirm_open_accessibility_button")
            ) {
                Text("Ruhsat oynasini ochish")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Keyinroq")
            }
        }
    )
}

@Composable
fun YouTubeViolationAlertDialog(
    reason: String,
    penaltyPoints: Int,
    isAdultSite: Boolean = false,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isAdultSite) Icons.Filled.Lock else Icons.Filled.Block,
                contentDescription = null,
                tint = IntizomRed,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(if (isAdultSite) "18+ sayt bloklandi!" else "YouTube bloklandi!")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isAdultSite) {
                        "$reason. Qat'iy intizom qoidasiga ko'ra 18+ saytlar doimiy bloklangan va siz darhol chiqarib yuborildingiz."
                    } else {
                        "$reason. Intizom qoidasiga ko'ra siz YouTube'dan chiqarib yuborildingiz."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = IntizomRed.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Jarima: -$penaltyPoints ball",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = IntizomRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Text(
                    text = if (isAdultSite) {
                        "Irodangizni asrang! Bu himoyani ilova ichidan o'chirib bo'lmaydi."
                    } else {
                        "Vaqtingizni qadrlang! Hozirgi vazifangizga qayting."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_youtube_blocked_dialog")
            ) {
                Text("Tushundim, vazifaga qaytaman")
            }
        }
    )
}
