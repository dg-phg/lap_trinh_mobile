package com.vocabgo.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PastelPurple,
    onPrimary = Color.White,
    primaryContainer = PastelPurpleSoft,
    onPrimaryContainer = PastelPurpleDark,
    secondary = PastelBlue,
    onSecondary = Color.White,
    secondaryContainer = PastelBlueSoft,
    onSecondaryContainer = PastelBlueDark,
    tertiary = PastelMint,
    onTertiary = Color.White,
    tertiaryContainer = PastelMintSoft,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    error = PastelCoral,
    errorContainer = PastelCoralSoft
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA297FF),
    onPrimary = Color(0xFF1B1445),
    primaryContainer = Color(0xFF332A6B),
    onPrimaryContainer = Color(0xFFE7E3FF),
    secondary = Color(0xFF79CAF2),
    onSecondary = Color(0xFF0A2A3B),
    secondaryContainer = Color(0xFF1B3C4E),
    onSecondaryContainer = Color(0xFFD6F1FF),
    tertiary = PastelMint,
    onTertiary = Color(0xFF092B1D),
    tertiaryContainer = Color(0xFF173D2D),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    error = Color(0xFFFF8A8A),
    errorContainer = Color(0xFF4C2025)
)

@Composable
fun VocabGoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = VocabGoTypography,
        content = content
    )
}
