package com.aminyaseri21.karshomar.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun KarshomarTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    KarshomarAppTheme(darkTheme = darkTheme, content = content)
}
