package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.ThemePreference

val LocalIsWinterTheme = staticCompositionLocalOf { false }
val LocalIsDarkThemeActive = staticCompositionLocalOf { false }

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

private val WinterDarkColorScheme = darkColorScheme(
    primary = IntizomIceBlue,
    onPrimary = Color(0xFF041126),
    primaryContainer = WinterDarkPrimaryContainer,
    onPrimaryContainer = IntizomFrostWhite,
    secondary = IntizomGold,
    onSecondary = Color(0xFF1E1B18),
    secondaryContainer = WinterDarkSecondaryContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = IntizomPineEmerald,
    onTertiary = Color(0xFF022619),
    tertiaryContainer = WinterDarkTertiaryContainer,
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = IntizomRedLight,
    onError = Color.White,
    errorContainer = WinterDarkErrorContainer,
    onErrorContainer = Color(0xFFFECACA),
    background = WinterDarkBackground,
    onBackground = WinterDarkOnBackground,
    surface = WinterDarkSurface,
    onSurface = WinterDarkOnSurface,
    surfaceVariant = WinterDarkSurfaceVariant,
    onSurfaceVariant = WinterDarkOnSurfaceVariant,
    outline = WinterDarkOutline
)

private val WinterLightColorScheme = lightColorScheme(
    primary = IntizomBlue,
    onPrimary = Color.White,
    primaryContainer = WinterLightPrimaryContainer,
    onPrimaryContainer = IntizomBlueDark,
    secondary = IntizomGoldDark,
    onSecondary = Color.White,
    secondaryContainer = WinterLightSecondaryContainer,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = IntizomPineDark,
    onTertiary = Color.White,
    tertiaryContainer = WinterLightTertiaryContainer,
    onTertiaryContainer = Color(0xFF064E3B),
    error = IntizomRed,
    onError = Color.White,
    errorContainer = WinterLightErrorContainer,
    onErrorContainer = Color(0xFF7F1D1D),
    background = WinterLightBackground,
    onBackground = WinterLightOnBackground,
    surface = WinterLightSurface,
    onSurface = WinterLightOnSurface,
    surfaceVariant = WinterLightSurfaceVariant,
    onSurfaceVariant = WinterLightOnSurfaceVariant,
    outline = WinterLightOutline
)

val IntizomShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun isWinterTheme(themePreference: ThemePreference): Boolean =
    themePreference == ThemePreference.WINTER_DARK || themePreference == ThemePreference.WINTER_LIGHT

@Composable
fun isDarkThemeActive(themePreference: ThemePreference): Boolean = when (themePreference) {
    ThemePreference.LIGHT, ThemePreference.WINTER_LIGHT -> false
    ThemePreference.DARK, ThemePreference.WINTER_DARK -> true
    ThemePreference.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun IntizomTheme(
    themePreference: ThemePreference = ThemePreference.WINTER_DARK,
    content: @Composable () -> Unit
) {
    val isDark = isDarkThemeActive(themePreference)
    val isWinter = isWinterTheme(themePreference)
    val colorScheme = when (themePreference) {
        ThemePreference.WINTER_DARK -> WinterDarkColorScheme
        ThemePreference.WINTER_LIGHT -> WinterLightColorScheme
        ThemePreference.DARK -> DarkColorScheme
        ThemePreference.LIGHT -> LightColorScheme
        ThemePreference.SYSTEM -> if (isDark) DarkColorScheme else LightColorScheme
    }

    CompositionLocalProvider(
        LocalIsWinterTheme provides isWinter,
        LocalIsDarkThemeActive provides isDark
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = IntizomTypography,
            shapes = IntizomShapes,
            content = content
        )
    }
}
