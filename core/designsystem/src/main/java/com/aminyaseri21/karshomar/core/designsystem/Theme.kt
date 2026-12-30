package com.aminyaseri21.karshomar.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier

private val KarshomarLightColors = lightColorScheme(
    primary = Color(0xFF2457A6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7EFFB),
    onPrimaryContainer = Color(0xFF17345F),
    secondary = Color(0xFF25866A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDF3EA),
    onSecondaryContainer = Color(0xFF14543F),
    tertiary = Color(0xFF8062B4),
    onTertiary = Color.White,
    error = Color(0xFFBA3F4B),
    onError = Color.White,
    errorContainer = Color(0xFFFCE8EA),
    onErrorContainer = Color(0xFF7C2630),
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF1B2638),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B2638),
    surfaceVariant = Color(0xFFEBEFF5),
    onSurfaceVariant = Color(0xFF5F6D80),
    outline = Color(0xFFD4DCE7),
    outlineVariant = Color(0xFFE3E8EF)
)

private val KarshomarDarkColors = darkColorScheme(
    primary = Color(0xFF83B4F2),
    onPrimary = Color(0xFF102D52),
    primaryContainer = Color(0xFF203F63),
    onPrimaryContainer = Color(0xFFE0ECFC),
    secondary = Color(0xFF75C9A8),
    onSecondary = Color(0xFF103D2E),
    secondaryContainer = Color(0xFF1D4B3B),
    onSecondaryContainer = Color(0xFFC4EBDD),
    tertiary = Color(0xFFC2A8EF),
    onTertiary = Color(0xFF35234F),
    error = Color(0xFFFF929B),
    onError = Color(0xFF581B25),
    errorContainer = Color(0xFF6B303A),
    onErrorContainer = Color(0xFFFFDCE0),
    background = Color(0xFF0D1420),
    onBackground = Color(0xFFE8EDF5),
    surface = Color(0xFF172333),
    onSurface = Color(0xFFE8EDF5),
    surfaceVariant = Color(0xFF243448),
    onSurfaceVariant = Color(0xFFB9C5D4),
    outline = Color(0xFF52677F),
    outlineVariant = Color(0xFF39485B)
)

@Composable
fun KarshomarAppTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) KarshomarDarkColors else KarshomarLightColors
    MaterialTheme(colorScheme = colors) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.background,
            contentColor = colors.onBackground
        ) {
            content()
        }
    }
}
