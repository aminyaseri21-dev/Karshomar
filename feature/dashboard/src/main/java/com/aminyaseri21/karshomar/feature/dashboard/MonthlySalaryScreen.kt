
package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.SalaryCalculator
import com.aminyaseri21.karshomar.core.domain.SalarySettings
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

@Composable
fun MonthlySalaryScreen(
    records: List<AttendanceRecord>,
    settings: SalarySettings
) {
    val currentMonth = YearMonth.now()

    val monthlyRecords = records.filter {
        YearMonth.from(it.date) == currentMonth
    }

    val result = SalaryCalculator.calculateMonth(
        records = monthlyRecords,
        dailyWage = settings.dailyWage,
        overtimeMultiplier = 1.0
    )

    val formatter = NumberFormat.getNumberInstance(
        Locale("fa", "IR")
    )

    fun money(value: Long): String {
        return formatter.format(value) + " تومان"
    }

    fun duration(minutes: Int): String {
        val hours = minutes / 60
        val remainingMinutes = minutes % 60

        return "${formatter.format(hours)} ساعت و " +
            "${formatter.format(remainingMinutes)} دقیقه"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "گزارش حقوق ماهانه",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "ماه ${formatter.format(currentMonth.monthValue)} " +
                "سال ${formatter.format(currentMonth.year)}",
            style = MaterialTheme.typography.bodyMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "مجموع حقوق این ماه",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = money(result.totalPay),
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "جزئیات محاسبه",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ساعات عادی")
                    Text(duration(result.regularMinutes))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("مبلغ ساعات عادی")
                    Text(money(result.regularPay))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ساعات اضافه‌کاری")
                    Text(duration(result.overtimeMinutes))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("مبلغ اضافه‌کاری")
                    Text(money(result.overtimePay))
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "نرخ محاسبه",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("دستمزد روزانه: ${money(settings.dailyWage)}")

                Text("دستمزد ساعتی: ${money(settings.hourlyWage)}")

                Text("نرخ اضافه‌کاری: برابر ساعت عادی")
            }
        }
    }
}
