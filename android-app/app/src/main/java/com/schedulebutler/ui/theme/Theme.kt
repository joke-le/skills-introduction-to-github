package com.schedulebutler.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4F9CF9),
    secondary = Color(0xFF3DD68C),
    background = Color(0xFF0F1419),
    surface = Color(0xFF1A2332),
    onBackground = Color(0xFFE8EDF4),
    onSurface = Color(0xFFE8EDF4)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    secondary = Color(0xFF059669),
    background = Color(0xFFEEF2F7),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1A2332),
    onSurface = Color(0xFF1A2332)
)

@Composable
fun ScheduleButlerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
