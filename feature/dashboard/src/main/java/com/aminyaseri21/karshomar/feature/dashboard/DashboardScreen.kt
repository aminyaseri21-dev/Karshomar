package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aminyaseri21.karshomar.core.common.JalaliDateUtils
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import com.github.mfathi91.time.PersianDate
import java.time.LocalDate
import java.text.NumberFormat
import java.util.Locale

private val monthNames = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر",
    "مرداد", "شهریور", "مهر", "آبان",
    "آذر", "دی", "بهمن", "اسفند"
)

private val weekDays = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

@Composable
fun DashboardScreen(
    records: List<AttendanceRecord>,
    onSaveWorkDay: (LocalDate, Int) -> Unit,
    onSaveStatus: (LocalDate, AttendanceStatus) -> Unit,
    onDeleteRecord: (LocalDate) -> Unit,
    onSettingsClick: () -> Unit = {},
    onReportsClick: () -> Unit = {},
    onSalaryClick: () -> Unit = {},
    themeMode: String = "system",
    onThemeModeChange: (String) -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDarkTheme = colorScheme.background.red < 0.2f
    val screenBackground = colorScheme.background
    val cardBackground = colorScheme.surface
    val secondaryText = colorScheme.onSurfaceVariant
    val brandBlue = Color(0xFF123F80)
    val green = if (isDarkTheme) Color(0xFF70D5A6) else Color(0xFF239B69)
    val red = if (isDarkTheme) Color(0xFFFF8A80) else Color(0xFFD94B4B)
    val holidayOrange = if (isDarkTheme) Color(0xFFFFC66D) else Color(0xFFFFA726)

    val today = remember { LocalDate.now() }

    var selectedDate by remember { mutableStateOf(today) }
    var selectedMonth by remember {
        mutableStateOf(
            PersianDate.of(
                JalaliDateUtils.getYear(today),
                JalaliDateUtils.getMonth(today),
                1
            )
        )
    }

    var showWorkDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf(false) }

    val selectedRecord = records.firstOrNull {
        it.date == selectedDate
    }

    val isSelectedFriday = selectedDate.dayOfWeek.value == 5

    val currentYear = selectedMonth.year
    val currentMonth = selectedMonth.monthValue
    val firstDay = selectedMonth.toGregorian()
    val monthLength = selectedMonth.lengthOfMonth()
    val firstDayOffset = (firstDay.dayOfWeek.value + 1) % 7

    // تمام رکوردهای ماه، از جمله جمعه‌ها، در آمار حفظ می‌شوند.
    val monthRecords = records.filter {
        JalaliDateUtils.getYear(it.date) == currentYear &&
            JalaliDateUtils.getMonth(it.date) == currentMonth
    }

    val workedDays = monthRecords.count {
        it.status == AttendanceStatus.WORKED
    }

    val absentDays = monthRecords.count {
        it.status == AttendanceStatus.ABSENT
    }

    val leaveDays = monthRecords.count {
        it.status == AttendanceStatus.LEAVE
    }

    val totalMinutes = monthRecords
        .filter { it.status == AttendanceStatus.WORKED }
        .sumOf { it.workedMinutes }

    val numberFormat = remember {
        NumberFormat.getNumberInstance(Locale("fa", "IR"))
    }

    fun formatDuration(minutes: Int): String {
        return "${numberFormat.format(minutes / 60)} ساعت و " +
            "${numberFormat.format(minutes % 60)} دقیقه"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
    ) {
        // هدر اصلی
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brandBlue,
                    RoundedCornerShape(
                        bottomStart = 28.dp,
                        bottomEnd = 28.dp
                    )
                )
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    top = 16.dp,
                    bottom = 16.dp
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "کارشمار",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "مدیریت روزهای کاری من",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    TextButton(onClick = { showThemeDialog = true }) {
                        Text("ظاهر", color = Color.White)
                    }
                    TextButton(onClick = onSettingsClick) {
                        Text("تنظیمات", color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "${monthNames[currentMonth - 1]} $currentYear",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryCard(
                    "روز کاری",
                    numberFormat.format(workedDays),
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "غیبت",
                    numberFormat.format(absentDays),
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "مرخصی",
                    numberFormat.format(leaveDays),
                    Modifier.weight(1f)
                )
            }
        }

        // محتوای اصلی؛ بدون اسکرول
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "تقویم کاری",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onSalaryClick,
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text("حقوق ماهانه")
                    }

                    TextButton(
                        onClick = onReportsClick,
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text("گزارش‌ها")
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackground
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                selectedMonth = selectedMonth.plusMonths(-1)
                                selectedDate = selectedMonth.toGregorian()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("ماه قبل")
                        }

                        Text(
                            "${monthNames[currentMonth - 1]} $currentYear",
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(
                            onClick = {
                                selectedMonth = selectedMonth.plusMonths(1)
                                selectedDate = selectedMonth.toGregorian()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("ماه بعد")
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(Modifier.fillMaxWidth()) {
                        weekDays.forEachIndexed { index, day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                color = if (index == 6) red else secondaryText,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    val calendarCells =
                        (0 until firstDayOffset).map { null } +
                            (1..monthLength).map { it }

                    val calendarRows = (firstDayOffset + monthLength + 6) / 7

                    // ارتفاع تقویم بر اساس تعداد ردیف‌های ماه تنظیم می‌شود.
                    // بنابراین هفته آخر ماه بدون اسکرول قابل مشاهده است.
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val cellWidth = maxWidth / 7

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(7),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(cellWidth * calendarRows),
                            userScrollEnabled = false
                        ) {
                            items(calendarCells) { day ->
                                if (day == null) {
                                    Box(
                                        Modifier
                                            .padding(2.dp)
                                            .aspectRatio(1f)
                                    )
                                } else {
                                    // اصلاح خطای withDayOfMonth
                                    val date = PersianDate
                                        .of(currentYear, currentMonth, day)
                                        .toGregorian()

                                    val record = records.firstOrNull {
                                        it.date == date
                                    }

                                    val isFriday = date.dayOfWeek.value == 5
                                    val isSelected = date == selectedDate

                                    val dayColor = when {
                                        isSelected -> brandBlue
                                        isFriday ->
                                            if (isDarkTheme) {
                                                Color(0xFF492B32)
                                            } else {
                                                Color(0xFFFFE5E5)
                                            }

                                        record?.status == AttendanceStatus.HOLIDAY ->
                                            if (isDarkTheme) {
                                                Color(0xFF493A25)
                                            } else {
                                                Color(0xFFFFE5C2)
                                            }

                                        record?.status == AttendanceStatus.WORKED ->
                                            if (isDarkTheme) {
                                                Color(0xFF1F4538)
                                            } else {
                                                Color(0xFFDDF4E8)
                                            }

                                        record?.status == AttendanceStatus.ABSENT ->
                                            if (isDarkTheme) {
                                                Color(0xFF492B32)
                                            } else {
                                                Color(0xFFFFE1E1)
                                            }

                                        record?.status == AttendanceStatus.LEAVE ->
                                            if (isDarkTheme) {
                                                Color(0xFF493A25)
                                            } else {
                                                Color(0xFFFFEFD7)
                                            }

                                        else -> colorScheme.surfaceVariant
                                    }

                                    Box(
                                        modifier = Modifier
                                            .padding(2.dp)
                                            .aspectRatio(1f)
                                            .background(dayColor, CircleShape)
                                            .clickable {
                                                selectedDate = date
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            numberFormat.format(day),
                                            color = when {
                                                isSelected -> Color.White
                                                isFriday -> red
                                                else -> if (isDarkTheme) {
                                                    colorScheme.onSurface
                                                } else {
                                                    Color(0xFF263238)
                                                }
                                            },
                                            fontWeight = if (isSelected) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // کارت ثبت وضعیت
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackground
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        "ثبت وضعیت روز ${numberFormat.format(
                            JalaliDateUtils.getDay(selectedDate)
                        )} ${monthNames[
                            JalaliDateUtils.getMonth(selectedDate) - 1
                        ]}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(Modifier.height(6.dp))

                    if (isSelectedFriday) {
                        Text(
                            "جمعه - روز تعطیل هفتگی",
                            color = red,
                            fontWeight = FontWeight.Bold
                        )

                        if (selectedRecord != null) {
                            Text(
                                "سابقه قبلی این روز محفوظ است و در محاسبه حقوق لحاظ نمی‌شود.",
                                color = secondaryText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        // نمایش وضعیت فعلی
                        if (selectedRecord != null) {
                            Text(
                                text = when (selectedRecord.status) {
                                    AttendanceStatus.WORKED ->
                                        "کارکرد ثبت‌شده: ${formatDuration(selectedRecord.workedMinutes)}"

                                    AttendanceStatus.ABSENT ->
                                        "وضعیت فعلی: غیبت"

                                    AttendanceStatus.LEAVE ->
                                        "وضعیت فعلی: مرخصی"

                                    AttendanceStatus.HOLIDAY ->
                                        "وضعیت فعلی: تعطیل رسمی"
                                },
                                color = when (selectedRecord.status) {
                                    AttendanceStatus.ABSENT -> red
                                    AttendanceStatus.HOLIDAY -> holidayOrange
                                    else -> brandBlue
                                },
                                style = MaterialTheme.typography.bodySmall
                            )

                            Spacer(Modifier.height(6.dp))
                        }

                        // ردیف اول: ثبت روز کامل و ثبت ساعت
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveWorkDay(selectedDate, 480)
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    horizontal = 6.dp,
                                    vertical = 8.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = green
                                )
                            ) {
                                Text("روز کامل")
                            }

                            OutlinedButton(
                                onClick = {
                                    editingRecord =
                                        selectedRecord?.status == AttendanceStatus.WORKED
                                    showWorkDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    horizontal = 6.dp,
                                    vertical = 8.dp
                                )
                            ) {
                                Text(
                                    if (selectedRecord?.status == AttendanceStatus.WORKED) {
                                        "ویرایش ساعت"
                                    } else {
                                        "ثبت ساعت"
                                    }
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        // ردیف دوم: وضعیت‌های دیگر
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSaveStatus(
                                        selectedDate,
                                        AttendanceStatus.ABSENT
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 6.dp
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = red
                                )
                            ) {
                                Text("غیبت")
                            }

                            OutlinedButton(
                                onClick = {
                                    onSaveStatus(
                                        selectedDate,
                                        AttendanceStatus.LEAVE
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 6.dp
                                )
                            ) {
                                Text("مرخصی")
                            }

                            OutlinedButton(
                                onClick = {
                                    onSaveStatus(
                                        selectedDate,
                                        AttendanceStatus.HOLIDAY
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 6.dp
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = holidayOrange
                                )
                            ) {
                                Text("تعطیل")
                            }
                        }

                        if (selectedRecord != null) {
                            TextButton(
                                onClick = {
                                    onDeleteRecord(selectedDate)
                                },
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 2.dp
                                )
                            ) {
                                Text(
                                    "حذف وضعیت ثبت‌شده",
                                    color = red
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                "مجموع کارکرد ماه: ${formatDuration(totalMinutes)}",
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("ظاهر برنامه") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "system" to "پیروی از تنظیمات دستگاه",
                        "light" to "روشن",
                        "dark" to "تاریک"
                    ).forEach { (value, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onThemeModeChange(value)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = themeMode == value,
                                onClick = {
                                    onThemeModeChange(value)
                                }
                            )
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }

    if (showWorkDialog && !isSelectedFriday) {
        WorkHoursDialog(
            initialMinutes = if (editingRecord) {
                selectedRecord?.workedMinutes ?: 480
            } else {
                480
            },
            title = if (editingRecord) {
                "ویرایش ساعات کار"
            } else {
                "ثبت ساعات کار"
            },
            onDismiss = {
                showWorkDialog = false
                editingRecord = false
            },
            onConfirm = { hours, minutes ->
                onSaveWorkDay(selectedDate, hours * 60 + minutes)
                showWorkDialog = false
                editingRecord = false
            }
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                Color.White.copy(alpha = 0.13f),
                RoundedCornerShape(14.dp)
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            value,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            title,
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun WorkHoursDialog(
    initialMinutes: Int,
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var hours by remember(initialMinutes) {
        mutableIntStateOf(initialMinutes / 60)
    }

    var minutes by remember(initialMinutes) {
        mutableIntStateOf(initialMinutes % 60)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("مدت کارکرد را وارد کن.")

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NumberControl(
                        label = "ساعت",
                        value = hours,
                        onChange = { hours = it },
                        max = 24
                    )

                    NumberControl(
                        label = "دقیقه",
                        value = minutes,
                        onChange = { minutes = it },
                        max = 59
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (
                        hours * 60 + minutes > 0 &&
                        !(hours == 24 && minutes > 0)
                    ) {
                        onConfirm(hours, minutes)
                    }
                },
                enabled = hours * 60 + minutes > 0 &&
                    !(hours == 24 && minutes > 0)
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}

@Composable
private fun NumberControl(
    label: String,
    value: Int,
    onChange: (Int) -> Unit,
    max: Int
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label)

        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = {
                    if (value > 0) onChange(value - 1)
                }
            ) {
                Text("−")
            }

            Text(
                value.toString(),
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = {
                    if (value < max) onChange(value + 1)
                }
            ) {
                Text("+")
            }
        }
    }
}
