package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aminyaseri21.karshomar.core.domain.SalarySettings
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SalarySettingsScreen(
    settings: SalarySettings,
    onSave: (SalarySettings) -> Unit,
    onBack: () -> Unit
) {
    var dailyWageText by remember {
        mutableStateOf(settings.dailyWage.toString())
    }

    LaunchedEffect(settings.dailyWage) {
        dailyWageText = settings.dailyWage.toString()
    }

    val normalizedText = dailyWageText
        .map { char ->
            when (char) {
                in '۰'..'۹' -> char - '۰' + '0'.code
                in '٠'..'٩' -> char - '٠' + '0'.code
                else -> char.code
            }.toChar()
        }
        .joinToString("")

    val dailyWage = normalizedText.toLongOrNull() ?: 0L

    val formatter = remember {
        NumberFormat.getNumberInstance(Locale("fa", "IR"))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onBack) {
                Text("بازگشت")
            }

            Text(
                text = "تنظیمات حقوق",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Text(
            text = "مبلغ دستمزد یک روز کاری ۸ ساعته را وارد کن.",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = dailyWageText,
            onValueChange = { value ->
                val normalized = value.map { char ->
                    when (char) {
                        in '۰'..'۹' -> char - '۰' + '0'.code
                        in '٠'..'٩' -> char - '٠' + '0'.code
                        else -> char
                    }
                }

                if (normalized.all { it.isDigit() }) {
                    dailyWageText = normalized
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("دستمزد روزانه (تومان)")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "دستمزد هر ساعت: ${
                formatter.format(dailyWage / 8)
            } تومان",
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = "نرخ اضافه‌کاری: برابر نرخ عادی هر ساعت",
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = "ساعت کاری روزانه: ۸ ساعت",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (dailyWage > 0) {
                    onSave(
                        SalarySettings(
                            dailyWage = dailyWage,
                            normalDailyMinutes = 480,
                            overtimeMultiplier = 1.0
                        )
                    )
                    onBack()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = dailyWage > 0
        ) {
            Text("ذخیره تنظیمات")
        }
    }
}
