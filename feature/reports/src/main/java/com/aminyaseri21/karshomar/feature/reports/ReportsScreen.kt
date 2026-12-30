package com.aminyaseri21.karshomar.feature.reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aminyaseri21.karshomar.core.common.JalaliDateUtils
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import com.aminyaseri21.karshomar.core.domain.SalaryCalculator
import com.aminyaseri21.karshomar.core.domain.SalarySettings
import com.github.mfathi91.time.PersianDate
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

private enum class ReportType { DAILY, WEEKLY, MONTHLY, YEARLY }

private val reportMonthNames = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
)

@Composable
fun ReportsScreen(
    records: List<AttendanceRecord>,
    settings: SalarySettings,
    onBack: () -> Unit
) {
    val today = remember { LocalDate.now() }
    var selectedType by remember { mutableStateOf(ReportType.DAILY) }
    var selectedDate by remember { mutableStateOf(today) }
    var fromDateText by remember { mutableStateOf(JalaliDateUtils.format(today)) }
    var toDateText by remember { mutableStateOf(JalaliDateUtils.format(today)) }

    val selectedPersianDate = PersianDate.fromGregorian(selectedDate)
    val parsedFrom = remember(fromDateText) { parseJalaliDate(fromDateText) }
    val parsedTo = remember(toDateText) { parseJalaliDate(toDateText) }

    val periodStart: LocalDate
    val periodEndExclusive: LocalDate
    val periodTitle: String
    var dateRangeError = false

    when (selectedType) {
        ReportType.DAILY -> {
            periodStart = parsedFrom ?: today
            val end = parsedTo ?: periodStart
            dateRangeError = parsedFrom == null || parsedTo == null || end.isBefore(periodStart)
            periodEndExclusive = if (dateRangeError) periodStart.plusDays(1) else end.plusDays(1)
            periodTitle = if (dateRangeError) "بازه تاریخ را بررسی کنید" else
                "از ${JalaliDateUtils.format(periodStart)} تا ${JalaliDateUtils.format(end)}"
        }
        ReportType.WEEKLY -> {
            val daysFromSaturday = (selectedDate.dayOfWeek.value + 1) % 7
            periodStart = selectedDate.minusDays(daysFromSaturday.toLong())
            periodEndExclusive = periodStart.plusDays(7)
            periodTitle = "از ${JalaliDateUtils.format(periodStart)} تا ${JalaliDateUtils.format(periodEndExclusive.minusDays(1))}"
        }
        ReportType.MONTHLY -> {
            val monthStart = PersianDate.of(selectedPersianDate.year, selectedPersianDate.monthValue, 1)
            periodStart = monthStart.toGregorian()
            periodEndExclusive = monthStart.plusMonths(1).toGregorian()
            periodTitle = "${reportMonthNames[selectedPersianDate.monthValue - 1]} ${selectedPersianDate.year}"
        }
        ReportType.YEARLY -> {
            periodStart = PersianDate.of(selectedPersianDate.year, 1, 1).toGregorian()
            periodEndExclusive = PersianDate.of(selectedPersianDate.year + 1, 1, 1).toGregorian()
            periodTitle = "سال ${selectedPersianDate.year}"
        }
    }

    val periodRecords = records.filter { record ->
        !record.date.isBefore(periodStart) && record.date.isBefore(periodEndExclusive)
    }
    val workedDays = periodRecords.count { it.status == AttendanceStatus.WORKED }
    val absentDays = periodRecords.count { it.status == AttendanceStatus.ABSENT }
    val leaveDays = periodRecords.count { it.status == AttendanceStatus.LEAVE }
    val holidayDays = periodRecords.count { it.status == AttendanceStatus.HOLIDAY }
    val salary = SalaryCalculator.calculateMonth(
        records = periodRecords,
        dailyWage = settings.dailyWage,
        overtimeMultiplier = settings.overtimeMultiplier
    )

    val formatter = remember { NumberFormat.getNumberInstance(Locale("fa", "IR")) }
    fun money(value: Long) = "${formatter.format(value)} تومان"
    fun duration(minutes: Int) = "${formatter.format(minutes / 60)} ساعت و ${formatter.format(minutes % 60)} دقیقه"

    fun changePeriod(direction: Int) {
        selectedDate = when (selectedType) {
            ReportType.DAILY -> selectedDate.plusDays(direction.toLong())
            ReportType.WEEKLY -> selectedDate.plusWeeks(direction.toLong())
            ReportType.MONTHLY -> PersianDate.fromGregorian(selectedDate).plusMonths(direction.toLong()).toGregorian()
            ReportType.YEARLY -> PersianDate.of(selectedPersianDate.year + direction, 1, 1).toGregorian()
        }
        if (selectedType == ReportType.DAILY) {
            val changed = JalaliDateUtils.format(selectedDate)
            fromDateText = changed
            toDateText = changed
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text("گزارشات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("گزارش کارکرد و حقوق در بازه دلخواه", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                modifier = Modifier.clickable(onClick = onBack),
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("بازگشت", fontWeight = FontWeight.SemiBold)
                    Text("←", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        ReportCard {
            Text("نوع گزارش", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReportTypeButton("روز", selectedType == ReportType.DAILY, Modifier.weight(1f)) { selectedType = ReportType.DAILY }
                ReportTypeButton("هفته", selectedType == ReportType.WEEKLY, Modifier.weight(1f)) { selectedType = ReportType.WEEKLY }
                ReportTypeButton("ماه", selectedType == ReportType.MONTHLY, Modifier.weight(1f)) { selectedType = ReportType.MONTHLY }
                ReportTypeButton("سال", selectedType == ReportType.YEARLY, Modifier.weight(1f)) { selectedType = ReportType.YEARLY }
            }
            if (selectedType == ReportType.DAILY) {
                Text("بازه روزانه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = fromDateText,
                        onValueChange = { fromDateText = it.filter { c -> c.isDigit() || c == '/' }.take(10) },
                        modifier = Modifier.weight(1f),
                        label = { Text("از تاریخ") },
                        placeholder = { Text("1405/01/01") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = toDateText,
                        onValueChange = { toDateText = it.filter { c -> c.isDigit() || c == '/' }.take(10) },
                        modifier = Modifier.weight(1f),
                        label = { Text("تا تاریخ") },
                        placeholder = { Text("1405/01/30") },
                        singleLine = true
                    )
                }
                if (dateRangeError) {
                    Text("تاریخ‌ها را با قالب سال/ماه/روز وارد کنید و تاریخ پایان قبل از شروع نباشد.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { changePeriod(-1) }) { Text("قبلی") }
                    Text(periodTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    OutlinedButton(onClick = { changePeriod(1) }) { Text("بعدی") }
                }
            }
            if (selectedType == ReportType.DAILY && !dateRangeError) {
                Text(periodTitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }

        ReportCard {
            Text("خلاصه گزارش", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("مجموع حقوق این بازه", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(money(salary.totalPay), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        }

        ReportCard {
            Text("وضعیت کارکرد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ReportRow("روزهای کاری ثبت‌شده", formatter.format(workedDays))
            ReportRow("روزهای غیبت", formatter.format(absentDays))
            ReportRow("روزهای مرخصی ثبت‌شده", formatter.format(leaveDays))
            ReportRow("روزهای تعطیل ثبت‌شده", formatter.format(holidayDays))
            ReportRow("مجموع ساعات کارکرد", duration(salary.regularMinutes + salary.overtimeMinutes))
        }

        ReportCard {
            Text("جزئیات حقوق و اضافه‌کاری", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ReportRow("ساعات عادی", duration(salary.regularMinutes))
            ReportRow("مبلغ ساعات عادی", money(salary.regularPay))
            ReportRow("مجموع اضافه‌کاری", duration(salary.overtimeMinutes))
            ReportRow("مبلغ اضافه‌کاری", money(salary.overtimePay))
        }

        if (periodRecords.isEmpty() || dateRangeError) {
            Text(
                if (dateRangeError) "برای نمایش گزارش، بازه تاریخ معتبر وارد کنید." else "برای این بازه هنوز سابقه‌ای ثبت نشده است.",
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ReportCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.End,
            content = content
        )
    }
}

@Composable
private fun ReportTypeButton(title: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(13.dp)) { Text(title, maxLines = 1) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(13.dp)) { Text(title, maxLines = 1) }
    }
}

@Composable
private fun ReportRow(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(value, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Start)
        Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End)
    }
}

private fun parseJalaliDate(value: String): LocalDate? = runCatching {
    val parts = value.trim().split('/')
    require(parts.size == 3)
    val year = parts[0].toInt()
    val month = parts[1].toInt()
    val day = parts[2].toInt()
    PersianDate.of(year, month, day).toGregorian()
}.getOrNull()
