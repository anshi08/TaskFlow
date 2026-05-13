package com.taskmanager.app.presentation.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary        = Primary,
    onPrimary      = CardBg,
    primaryContainer = PrimaryLight,
    surface        = SurfaceColor,
    onSurface      = OnSurfaceColor,
    background     = SurfaceColor,
    outline        = OutlineColor,
    error          = HighPriority,
)

@Composable
fun TaskManagerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = AppTypography, content = content)
}
