package com.aminyaseri21.karshomar.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    onSalarySettingsClick: () -> Unit,
    onBack: () -> Unit,
    appVersion: String = "1.0.0"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onBack) {
                Text("بازگشت")
            }
            Text(
                text = "تنظیمات برنامه",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ظاهر برنامه",
                    style = MaterialTheme.typography.titleMedium
                )

                ThemeOption(
                    title = "پیروی از تنظیمات دستگاه",
                    selected = themeMode == "system",
                    onClick = { onThemeModeChange("system") }
                )
                ThemeOption(
                    title = "روشن",
                    selected = themeMode == "light",
                    onClick = { onThemeModeChange("light") }
                )
                ThemeOption(
                    title = "تاریک",
                    selected = themeMode == "dark",
                    onClick = { onThemeModeChange("dark") }
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "تنظیمات حقوق",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "تعیین دستمزد روزانه و مشاهده نرخ ساعتی.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onSalarySettingsClick) {
                    Text("مدیریت دستمزد")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "درباره کارشمار",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("مدیریت روزهای کاری من")
                Text(
                    text = "نسخه $appVersion",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        TextButton(onClick = onClick) {
            Text(title)
        }
    }
}
