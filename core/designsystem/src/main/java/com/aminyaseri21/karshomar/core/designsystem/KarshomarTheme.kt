package com.aminyaseri21.karshomar.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KarshomarLightColors = lightColorScheme(
    primary = Color(0xFF123F80),
    onPrimary = Color.White,
    secondary = Color(0xFF239B69),
    onSecondary = Color.White,
    error = Color(0xFFD94B4B),
    onError = Color.White,
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF17212F),
    surface = Color.White,
    onSurface = Color(0xFF17212F),
    surfaceVariant = Color(0xFFE9EEF5),
    onSurfaceVariant = Color(0xFF526174)
)

private val KarshomarDarkColors = darkColorScheme(
    primary = Color(0xFF8DBBFF),
    onPrimary = Color(0xFF062B5D),
    secondary = Color(0xFF70D5A6),
    onSecondary = Color(0xFF073D29),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF5F1010),
    background = Color(0xFF101722),
    onBackground = Color(0xFFE8EDF5),
    surface = Color(0xFF192433),
    onSurface = Color(0xFFE8EDF5),
    surfaceVariant = Color(0xFF263548),
    onSurfaceVariant = Color(0xFFB8C5D6)
)

@Composable
fun KarshomarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) KarshomarDarkColors else KarshomarLightColors,
        content = content
    )
}
