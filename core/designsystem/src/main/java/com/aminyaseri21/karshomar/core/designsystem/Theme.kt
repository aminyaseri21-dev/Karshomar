
package com.aminyaseri21.karshomar.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// رنگ‌های اصلی کارشمار
private val Navy = Color(0xFF102D50)
private val Blue = Color(0xFF246BCE)
private val LightBlue = Color(0xFFEAF2FF)
private val Green = Color(0xFF15966A)
private val Red = Color(0xFFD94343)

// تم روشن
private val KarshomarLightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,

    primaryContainer = LightBlue,
    onPrimaryContainer = Navy,

    secondary = Green,
    onSecondary = Color.White,

    secondaryContainer = Color(0xFFE1F5EC),
    onSecondaryContainer = Color(0xFF075B3D),

    tertiary = Color(0xFF6685B5),
    onTertiary = Color.White,

    error = Red,
    onError = Color.White,

    errorContainer = Color(0xFFFFE8E6),
    onErrorContainer = Color(0xFF8C2020),

    background = Color(0xFFF3F6FB),
    onBackground = Color(0xFF17263B),

    surface = Color.White,
    onSurface = Color(0xFF17263B),

    surfaceVariant = Color(0xFFE9EFF7),
    onSurfaceVariant = Color(0xFF627187),

    outline = Color(0xFFD5DFEC),
    outlineVariant = Color(0xFFE5EAF1)
)

// تم تاریک
private val KarshomarDarkColors = darkColorScheme(
    primary = Color(0xFF8DBBFF),
    onPrimary = Color(0xFF092C59),

    primaryContainer = Color(0xFF1B416F),
    onPrimaryContainer = Color(0xFFD9E8FF),

    secondary = Color(0xFF70D5A6),
    onSecondary = Color(0xFF073D29),

    secondaryContainer = Color(0xFF174B38),
    onSecondaryContainer = Color(0xFFB8F0D4),

    tertiary = Color(0xFFA9BFE4),
    onTertiary = Color(0xFF203A60),

    error = Color(0xFFFF8A80),
    onError = Color(0xFF5F1010),

    errorContainer = Color(0xFF642B2B),
    onErrorContainer = Color(0xFFFFDAD6),

    background = Color(0xFF0D1725),
    onBackground = Color(0xFFE8EDF5),

    surface = Color(0xFF172538),
    onSurface = Color(0xFFE8EDF5),

    surfaceVariant = Color(0xFF25374E),
    onSurfaceVariant = Color(0xFFB8C5D6),

    outline = Color(0xFF40536C),
    outlineVariant = Color(0xFF30445B)
)

@Composable
fun KarshomarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) {
            KarshomarDarkColors
        } else {
            KarshomarLightColors
        },
        content = content
    )
}
