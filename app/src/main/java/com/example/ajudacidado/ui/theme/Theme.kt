package com.example.ajudacidado.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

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
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
