package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.ThemePreference

private val DarkColorScheme = darkColorScheme(
    primary = IntizomBlueLight,
    onPrimary = Color.White,
    primaryContainer = IntizomBlueContainerDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = IntizomGold,
    onSecondary = Color(0xFF1E1B18),
    secondaryContainer = IntizomGoldContainerDark,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = IntizomGreenLight,
    onTertiary = Color.White,
    tertiaryContainer = IntizomGreenContainerDark,
    onTertiaryContainer = Color(0xFFBBF7D0),
    error = IntizomRedLight,
    onError = Color.White,
    errorContainer = IntizomRedContainerDark,
    onErrorContainer = Color(0xFFFECACA),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = IntizomBlue,
    onPrimary = Color.White,
    primaryContainer = IntizomBlueContainerLight,
    onPrimaryContainer = IntizomBlueDark,
    secondary = IntizomGold,
    onSecondary = Color(0xFF1E1B18),
    secondaryContainer = IntizomGoldContainerLight,
    onSecondaryContainer = IntizomGoldDark,
    tertiary = IntizomGreen,
    onTertiary = Color.White,
    tertiaryContainer = IntizomGreenContainerLight,
    onTertiaryContainer = Color(0xFF14532D),
    error = IntizomRed,
    onError = Color.White,
    errorContainer = IntizomRedContainerLight,
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

val IntizomShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IntizomTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = IntizomTypography,
        shapes = IntizomShapes,
        content = content
    )
}
