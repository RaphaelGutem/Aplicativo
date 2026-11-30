package com.example.ajudacidado.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = CivicGreen,
    onPrimary = CivicSurface,
    primaryContainer = CivicGreenContainer,
    onPrimaryContainer = CivicGreen,
    secondary = CivicTeal,
    secondaryContainer = CivicTealContainer,
    onSecondaryContainer = CivicGreen,
    background = CivicBackground,
    surface = CivicSurface,
    surfaceVariant = CivicSurfaceVariant,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = CivicSurface,
    surfaceContainerLow = CivicSurfaceLow,
    surfaceContainer = CivicBackground,
    surfaceContainerHigh = CivicSurfaceHigh,
    surfaceContainerHighest = CivicTealContainer,
    outline = CivicOutline,
    outlineVariant = CivicOutlineVariant,
    onSurface = CivicOnSurface,
    onSurfaceVariant = CivicOnSurfaceVariant,
    error = CivicError,
    onError = CivicSurface
)

@Composable
fun AjudaCidadãoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
