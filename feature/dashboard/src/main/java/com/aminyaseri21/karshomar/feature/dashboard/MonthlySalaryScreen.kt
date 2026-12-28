
package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import com.aminyaseri21.karshomar.core.domain.SalaryCalculator
import com.aminyaseri21.karshomar.core.domain.SalarySettings
import com.github.mfathi91.time.PersianDate
import java.text.NumberFormat
import java.time.DayOfWeek
import java.util.Locale

private val persianMonthNames = listOf(
    "فروردین",
    "اردیبهشت",
    "خرداد",
    "تیر",
    "مرداد",
    "شهریور",
    "مهر",
    "آبان",
    "آذر",
    "دی",
    "بهمن",
    "اسفند"
)

@Composable
fun MonthlySalaryScreen(
    records: List<AttendanceRecord>,
    settings: SalarySettings,
    onBack: () -> Unit = {}
) {
    val today = remember {
        PersianDate.now()
    }

    var selectedMonth by remember {
        mutableStateOf(
            PersianDate.of(
                today.year,
                today.monthValue,
                1
            )
        )
    }

    val nextMonth = selectedMonth.plusMonths(1)

    val startDate = selectedMonth.toGregorian()
    val endDate = nextMonth.toGregorian()

    // سوابق ماه انتخاب‌شده؛ جمعه‌ها در گزارش محاسبه نمی‌شوند.
    val monthlyRecords = records.filter { record ->
        !record.date.isBefore(startDate) &&
            record.date.isBefore(endDate) &&
            record.date.dayOfWeek != DayOfWeek.FRIDAY
    }

    val workedDays = monthlyRecords.count {
        it.status == AttendanceStatus.WORKED
    }

    val absentDays = monthlyRecords.count {
        it.status == AttendanceStatus.ABSENT
    }

    val leaveDays = monthlyRecords.count {
        it.status == AttendanceStatus.LEAVE
    }

    val holidayDays = monthlyRecords.count {
        it.status == AttendanceStatus.HOLIDAY
    }

    val result = SalaryCalculator.calculateMonth(
        records = monthlyRecords,
        dailyWage = settings.dailyWage,
        overtimeMultiplier = 1.0
    )

    val formatter = remember {
        NumberFormat.getNumberInstance(
            Locale("fa", "IR")
        )
    }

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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onBack
            ) {
                Text("بازگشت")
            }

            Text(
                text = "گزارش حقوق ماهانه",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = {
                        selectedMonth =
                            selectedMonth.plusMonths(-1)
                    }
                ) {
                    Text("ماه قبل")
                }

                Column {
                    Text(
                        text = persianMonthNames[
                            selectedMonth.monthValue - 1
                        ],
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = formatter.format(
                            selectedMonth.year
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                OutlinedButton(
                    onClick = {
                        selectedMonth =
                            selectedMonth.plusMonths(1)
                    }
                ) {
                    Text("ماه بعد")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "مجموع حقوق این ماه",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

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
                    text = "خلاصه روزهای ماه",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("روزهای کارکرد")
                    Text(formatter.format(workedDays))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("روزهای غیبت")
                    Text(formatter.format(absentDays))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("روزهای مرخصی")
                    Text(formatter.format(leaveDays))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("تعطیلات رسمی ثبت‌شده")
                    Text(formatter.format(holidayDays))
                }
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

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "دستمزد روزانه: ${money(settings.dailyWage)}"
                )

                Text(
                    text = "دستمزد ساعتی: ${money(settings.hourlyWage)}"
                )

                Text(
                    text = "نرخ اضافه‌کاری: برابر ساعت عادی"
                )
            }
        }

        if (monthlyRecords.isEmpty()) {
            Text(
                text = "برای این ماه هنوز سابقه کاری ثبت نشده است.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
