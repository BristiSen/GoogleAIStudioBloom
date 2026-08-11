package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = LightGreenContainer,
    onPrimaryContainer = DarkForestGreen,
    secondary = BlossomPinkSecondary,
    onSecondary = Color.White,
    secondaryContainer = BlossomPinkContainer,
    onSecondaryContainer = BlossomPinkDark,
    tertiary = SunnyGoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SunnyGoldContainer,
    onTertiaryContainer = Color(0xFF5C4100),
    background = FreshSageCanvas,
    onBackground = DarkForestGreen,
    surface = Color.White,
    onSurface = DarkForestGreen,
    surfaceVariant = LightGreenContainer,
    onSurfaceVariant = SubtitleGreen,
    outline = BorderGreenLight,
    outlineVariant = BorderGreenAccent
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = DarkBackground,
    primaryContainer = ForestGreenPrimary,
    onPrimaryContainer = LightGreenContainer,
    secondary = BlossomPinkSecondary,
    onSecondary = DarkBackground,
    secondaryContainer = BlossomPinkDark,
    onSecondaryContainer = BlossomPinkContainer,
    tertiary = SunnyGoldTertiary,
    tertiaryContainer = Color(0xFF4A3B18),
    background = DarkBackground,
    onBackground = Color(0xFFE2E8E3),
    surface = DarkSurface,
    onSurface = Color(0xFFE2E8E3),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC3D2C6),
    outline = Color(0xFF2E4230),
    outlineVariant = Color(0xFF3C543E)
)

@Composable
fun BloomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our cute custom nature theme by default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

