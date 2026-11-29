package com.example.ajudacidado.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CivicGreenDark,
    onPrimary = CivicBackgroundDark,
    primaryContainer = CivicGreenContainerDark,
    background = CivicBackgroundDark,
    surface = CivicSurfaceDark,
    onSurface = CivicOnSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = CivicGreen,
    onPrimary = CivicSurface,
    primaryContainer = CivicGreenContainer,
    onPrimaryContainer = CivicGreen,
    secondary = CivicTeal,
    secondaryContainer = CivicTealContainer,
    background = CivicBackground,
    surface = CivicSurface,
    surfaceVariant = CivicSurfaceVariant,
    onSurface = CivicOnSurface,
    onSurfaceVariant = CivicOnSurfaceVariant,
    error = CivicError
)

@Composable
fun AjudaCidadãoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
