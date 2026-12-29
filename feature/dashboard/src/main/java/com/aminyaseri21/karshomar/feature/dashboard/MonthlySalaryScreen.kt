package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import com.aminyaseri21.karshomar.core.domain.SalaryCalculator
import com.aminyaseri21.karshomar.core.domain.SalarySettings
import com.github.mfathi91.time.PersianDate
import java.text.NumberFormat
import java.util.Locale

private val persianMonthNames = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر",
    "مرداد", "شهریور", "مهر", "آبان",
    "آذر", "دی", "بهمن", "اسفند"
)

@Composable
fun MonthlySalaryScreen(
    records: List<AttendanceRecord>,
    settings: SalarySettings,
    onBack: () -> Unit = {}
) {
    val today = remember { PersianDate.now() }

    var selectedMonth by remember {
        mutableStateOf(PersianDate.of(today.year, today.monthValue, 1))
    }

    val nextMonth = selectedMonth.plusMonths(1)
    val startDate = selectedMonth.toGregorian()
    val endDate = nextMonth.toGregorian()

    // تمام سوابق همان ماه، از جمله جمعه‌ها، در محاسبه لحاظ می‌شوند.
    val monthlyRecords = records.filter { record ->
        !record.date.isBefore(startDate) && record.date.isBefore(endDate)
    }

    val workedDays = monthlyRecords.count { it.status == AttendanceStatus.WORKED }
    val absentDays = monthlyRecords.count { it.status == AttendanceStatus.ABSENT }
    val leaveDays = monthlyRecords.count { it.status == AttendanceStatus.LEAVE }
    val holidayDays = monthlyRecords.count { it.status == AttendanceStatus.HOLIDAY }

    val result = SalaryCalculator.calculateMonth(
        records = monthlyRecords,
        dailyWage = settings.dailyWage,
        overtimeMultiplier = settings.overtimeMultiplier
    )

    val formatter = remember {
        NumberFormat.getNumberInstance(Locale("fa", "IR"))
    }

    fun money(value: Long): String = "${formatter.format(value)} تومان"

    fun duration(minutes: Int): String {
        val hours = minutes / 60
        val remainingMinutes = minutes % 60
        return "${formatter.format(hours)} ساعت و ${formatter.format(remainingMinutes)} دقیقه"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.End
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
                Text("بازگشت")
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "حقوق ماهانه",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "گزارش و جزئیات محاسبه حقوق",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { selectedMonth = selectedMonth.plusMonths(-1) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ماه قبل")
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = persianMonthNames[selectedMonth.monthValue - 1],
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = formatter.format(selectedMonth.year),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                OutlinedButton(
                    onClick = { selectedMonth = selectedMonth.plusMonths(1) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ماه بعد")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "مجموع حقوق کسب‌شده این ماه",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = money(result.totalPay),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        MonthlySalarySectionCard(title = "خلاصه روزهای ماه") {
            MonthlySalaryInfoRow("روزهای کارکرد", formatter.format(workedDays))
            MonthlySalaryInfoRow("روزهای غیبت", formatter.format(absentDays))
            MonthlySalaryInfoRow("روزهای مرخصی", formatter.format(leaveDays))
            MonthlySalaryInfoRow("تعطیلات رسمی ثبت‌شده", formatter.format(holidayDays))
        }

        MonthlySalarySectionCard(title = "جزئیات محاسبه حقوق") {
            MonthlySalaryInfoRow("ساعات عادی", duration(result.regularMinutes))
            MonthlySalaryInfoRow("مبلغ ساعات عادی", money(result.regularPay))
            MonthlySalaryInfoRow("ساعات اضافه‌کاری", duration(result.overtimeMinutes))
            MonthlySalaryInfoRow("مبلغ اضافه‌کاری", money(result.overtimePay))
        }

        MonthlySalarySectionCard(title = "نرخ محاسبه") {
            MonthlySalaryInfoRow("دستمزد روزانه", money(settings.dailyWage))
            MonthlySalaryInfoRow("دستمزد ساعتی", money(settings.hourlyWage))
            MonthlySalaryInfoRow("نرخ اضافه‌کاری", "برابر نرخ عادی هر ساعت")
        }

        if (monthlyRecords.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = "برای این ماه هنوز سابقه کاری ثبت نشده است.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun MonthlySalarySectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}

@Composable
private fun MonthlySalaryInfoRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
