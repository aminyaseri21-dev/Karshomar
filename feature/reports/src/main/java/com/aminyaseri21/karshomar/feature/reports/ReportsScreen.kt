
package com.aminyaseri21.karshomar.feature.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import com.aminyaseri21.karshomar.core.common.JalaliDateUtils
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import com.aminyaseri21.karshomar.core.domain.SalaryCalculator
import com.aminyaseri21.karshomar.core.domain.SalarySettings
import com.github.mfathi91.time.PersianDate
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale

private enum class ReportType {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY
}

private val reportMonthNames = listOf(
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
fun ReportsScreen(
    records: List<AttendanceRecord>,
    settings: SalarySettings,
    onBack: () -> Unit
) {
    var selectedType by remember {
        mutableStateOf(ReportType.DAILY)
    }

    var selectedDate by remember {
        mutableStateOf(LocalDate.now())
    }

    val persianDate = PersianDate.fromGregorian(selectedDate)

    val periodStart: LocalDate
    val periodEnd: LocalDate
    val periodTitle: String

    when (selectedType) {
        ReportType.DAILY -> {
            periodStart = selectedDate
            periodEnd = selectedDate.plusDays(1)
            periodTitle = JalaliDateUtils.format(selectedDate)
        }

        ReportType.WEEKLY -> {
            val daysFromSaturday =
                (selectedDate.dayOfWeek.value + 1) % 7

            periodStart = selectedDate.minusDays(
                daysFromSaturday.toLong()
            )

            periodEnd = periodStart.plusDays(7)

            periodTitle =
                "از ${JalaliDateUtils.format(periodStart)} " +
                "تا ${JalaliDateUtils.format(periodEnd.minusDays(1))}"
        }

        ReportType.MONTHLY -> {
            val monthStart = PersianDate.of(
                persianDate.year,
                persianDate.monthValue,
                1
            )

            periodStart = monthStart.toGregorian()
            periodEnd = monthStart.plusMonths(1).toGregorian()

            periodTitle =
                "${reportMonthNames[persianDate.monthValue - 1]} " +
                "${persianDate.year}"
        }

        ReportType.YEARLY -> {
            periodStart = PersianDate.of(
                persianDate.year,
                1,
                1
            ).toGregorian()

            periodEnd = PersianDate.of(
                persianDate.year + 1,
                1,
                1
            ).toGregorian()

            periodTitle = "سال ${persianDate.year}"
        }
    }

    val periodRecords = records.filter { record ->
        !record.date.isBefore(periodStart) &&
            record.date.isBefore(periodEnd) &&
            record.date.dayOfWeek != DayOfWeek.FRIDAY
    }

    val workedDays = periodRecords.count {
        it.status == AttendanceStatus.WORKED
    }

    val absentDays = periodRecords.count {
        it.status == AttendanceStatus.ABSENT
    }

    val leaveDays = periodRecords.count {
        it.status == AttendanceStatus.LEAVE
    }

    val holidayDays = periodRecords.count {
        it.status == AttendanceStatus.HOLIDAY
    }

    val salary = SalaryCalculator.calculateMonth(
        records = periodRecords,
        dailyWage = settings.dailyWage,
        overtimeMultiplier = settings.overtimeMultiplier
    )

    val formatter = remember {
        NumberFormat.getNumberInstance(Locale("fa", "IR"))
    }

    fun money(value: Long): String {
        return "${formatter.format(value)} تومان"
    }

    fun duration(minutes: Int): String {
        val hours = minutes / 60
        val remaining = minutes % 60

        return "${formatter.format(hours)} ساعت و " +
            "${formatter.format(remaining)} دقیقه"
    }

    fun changePeriod(direction: Int) {
        selectedDate = when (selectedType) {
            ReportType.DAILY -> {
                selectedDate.plusDays(direction.toLong())
            }

            ReportType.WEEKLY -> {
                selectedDate.plusWeeks(direction.toLong())
            }

            ReportType.MONTHLY -> {
                PersianDate.fromGregorian(selectedDate)
                    .plusMonths(direction)
                    .toGregorian()
            }

            ReportType.YEARLY -> {
                PersianDate.of(
                    persianDate.year + direction,
                    1,
                    1
                ).toGregorian()
            }
        }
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
                text = "گزارش‌های کارشمار",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "نوع گزارش",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ReportTypeButton(
                        title = "روزانه",
                        selected = selectedType == ReportType.DAILY,
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedType = ReportType.DAILY
                    }

                    ReportTypeButton(
                        title = "هفتگی",
                        selected = selectedType == ReportType.WEEKLY,
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedType = ReportType.WEEKLY
                    }

                    ReportTypeButton(
                        title = "ماهانه",
                        selected = selectedType == ReportType.MONTHLY,
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedType = ReportType.MONTHLY
                    }

                    ReportTypeButton(
                        title = "سالانه",
                        selected = selectedType == ReportType.YEARLY,
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedType = ReportType.YEARLY
                    }
                }
            }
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
                        changePeriod(-1)
                    }
                ) {
                    Text("قبلی")
                }

                Text(
                    text = periodTitle,
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedButton(
                    onClick = {
                        changePeriod(1)
                    }
                ) {
                    Text("بعدی")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "مجموع حقوق",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = money(salary.totalPay),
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
                    text = "وضعیت کارکرد",
                    style = MaterialTheme.typography.titleMedium
                )

                ReportRow("روزهای کارکرد", formatter.format(workedDays))
                ReportRow("روزهای غیبت", formatter.format(absentDays))
                ReportRow("روزهای مرخصی", formatter.format(leaveDays))
                ReportRow("تعطیلات رسمی", formatter.format(holidayDays))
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
                    text = "جزئیات حقوق",
                    style = MaterialTheme.typography.titleMedium
                )

                ReportRow(
                    "ساعات عادی",
                    duration(salary.regularMinutes)
                )

                ReportRow(
                    "مبلغ ساعات عادی",
                    money(salary.regularPay)
                )

                ReportRow(
                    "ساعات اضافه‌کاری",
                    duration(salary.overtimeMinutes)
                )

                ReportRow(
                    "مبلغ اضافه‌کاری",
                    money(salary.overtimePay)
                )
            }
        }

        if (periodRecords.isEmpty()) {
            Text(
                text = "برای این بازه هنوز سابقه‌ای ثبت نشده است.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ReportTypeButton(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(title)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(title)
        }
    }
}

@Composable
private fun ReportRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title)
        Text(value)
    }
}
