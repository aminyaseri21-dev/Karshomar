
package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import java.text.NumberFormat
import java.time.LocalDate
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
    onSummaryClick: () -> Unit = {},
    themeMode: String = "system",
    onThemeModeChange: (String) -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDarkTheme = colorScheme.background.red < 0.2f

    val brandBlue = colorScheme.primary
    val screenBackground = colorScheme.background
    val cardBackground = colorScheme.surface
    val secondaryText = colorScheme.onSurfaceVariant

    val green = if (isDarkTheme) Color(0xFF70D5A6) else Color(0xFF15966A)
    val red = if (isDarkTheme) Color(0xFFFF8A80) else Color(0xFFD94343)
    val orange = if (isDarkTheme) Color(0xFFFFC66D) else Color(0xFFE58A19)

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
            .verticalScroll(rememberScrollState())
    ) {

        // هدر اصلی برنامه
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = brandBlue,
                    shape = RoundedCornerShape(
                        bottomStart = 28.dp,
                        bottomEnd = 28.dp
                    )
                )
                .padding(
                    horizontal = 18.dp,
                    vertical = 15.dp
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "کارشمار",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "مدیریت هوشمند کارکرد و حقوق",
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = { showThemeDialog = true }
                    ) {
                        Text(
                            "ظاهر",
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    TextButton(
                        onClick = onSettingsClick
                    ) {
                        Text(
                            "تنظیمات",
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "خلاصه عملکرد ماه",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = "${monthNames[currentMonth - 1]} $currentYear",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryCard(
                    title = "روز کاری",
                    value = numberFormat.format(workedDays),
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "غیبت",
                    value = numberFormat.format(absentDays),
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "مرخصی",
                    value = numberFormat.format(leaveDays),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // بخش محتوای اصلی
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {

            Spacer(Modifier.height(12.dp))

            // عنوان و دسترسی‌های مالی
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تقویم کاری",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onSummaryClick,
                        contentPadding = PaddingValues(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "خلاصه کارکرد",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Button(
                        onClick = onSalaryClick,
                        contentPadding = PaddingValues(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "حقوق",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(Modifier.height(9.dp))

            // کارت تقویم
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackground
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {

                    // انتخاب ماه
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = {
                                selectedMonth = selectedMonth.plusMonths(-1)
                                selectedDate = selectedMonth.toGregorian()
                            },
                            contentPadding = PaddingValues(
                                horizontal = 10.dp,
                                vertical = 4.dp
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("ماه قبل")
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = monthNames[currentMonth - 1],
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = numberFormat.format(currentYear),
                                color = secondaryText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                selectedMonth = selectedMonth.plusMonths(1)
                                selectedDate = selectedMonth.toGregorian()
                            },
                            contentPadding = PaddingValues(
                                horizontal = 10.dp,
                                vertical = 4.dp
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("ماه بعد")
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // روزهای هفته
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        weekDays.forEachIndexed { index, day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                color = if (index == 6) red else secondaryText,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(Modifier.height(7.dp))

                    val calendarCells =
                        (0 until firstDayOffset).map { null } +
                            (1..monthLength).map { it }

                    val calendarRows =
                        (firstDayOffset + monthLength + 6) / 7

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
                                        modifier = Modifier
                                            .padding(2.dp)
                                            .aspectRatio(1f)
                                    )
                                } else {
                                    val date = PersianDate
                                        .of(currentYear, currentMonth, day)
                                        .toGregorian()

                                    val record = records.firstOrNull {
                                        it.date == date
                                    }

                                    val isFriday = date.dayOfWeek.value == 5
                                    val isSelected = date == selectedDate

                                    val dayBackground = when {
                                        isSelected -> brandBlue

                                        isFriday -> if (isDarkTheme) {
                                            Color(0xFF492B32)
                                        } else {
                                            Color(0xFFFFE5E5)
                                        }

                                        record?.status == AttendanceStatus.HOLIDAY ->
                                            if (isDarkTheme) {
                                                Color(0xFF493A25)
                                            } else {
                                                Color(0xFFFFE8C9)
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
                                            .background(
                                                dayBackground,
                                                CircleShape
                                            )
                                            .clickable {
                                                selectedDate = date
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = numberFormat.format(day),
                                            color = when {
                                                isSelected -> Color.White
                                                isFriday -> red
                                                else -> colorScheme.onSurface
                                            },
                                            fontWeight = if (isSelected) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Medium
                                            },
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // راهنمای رنگ‌ها
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalendarLegend(
                            color = green,
                            title = "کارکرد"
                        )

                        CalendarLegend(
                            color = red,
                            title = "غیبت"
                        )

                        CalendarLegend(
                            color = orange,
                            title = "مرخصی/تعطیل"
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // کارت ثبت وضعیت روز
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackground
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ثبت وضعیت روز",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "${numberFormat.format(
                                    JalaliDateUtils.getDay(selectedDate)
                                )} ${monthNames[
                                    JalaliDateUtils.getMonth(selectedDate) - 1
                                ]} ${numberFormat.format(
                                    JalaliDateUtils.getYear(selectedDate)
                                )}",
                                color = secondaryText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (selectedRecord != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = when (selectedRecord.status) {
                                        AttendanceStatus.WORKED -> "ثبت شده"
                                        AttendanceStatus.ABSENT -> "غیبت"
                                        AttendanceStatus.LEAVE -> "مرخصی"
                                        AttendanceStatus.HOLIDAY -> "تعطیل"
                                    },
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 5.dp
                                    ),
                                    color = colorScheme.onPrimaryContainer,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (isSelectedFriday) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDarkTheme) {
                                Color(0xFF492B32)
                            } else {
                                Color(0xFFFFE5E5)
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = "جمعه؛ روز تعطیل هفتگی",
                                    color = red,
                                    fontWeight = FontWeight.Bold
                                )

                                if (selectedRecord != null) {
                                    Spacer(Modifier.height(4.dp))

                                    Text(
                                        text = "سابقه قبلی این روز محفوظ است و در محاسبه حقوق لحاظ نمی‌شود.",
                                        color = secondaryText,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    } else {

                        if (selectedRecord != null) {
                            val statusText = when (selectedRecord.status) {
                                AttendanceStatus.WORKED ->
                                    "کارکرد ثبت‌شده: ${formatDuration(selectedRecord.workedMinutes)}"

                                AttendanceStatus.ABSENT ->
                                    "وضعیت فعلی: غیبت"

                                AttendanceStatus.LEAVE ->
                                    "وضعیت فعلی: مرخصی"

                                AttendanceStatus.HOLIDAY ->
                                    "وضعیت فعلی: تعطیل رسمی"
                            }

                            Text(
                                text = statusText,
                                color = when (selectedRecord.status) {
                                    AttendanceStatus.ABSENT -> red
                                    AttendanceStatus.HOLIDAY -> orange
                                    AttendanceStatus.LEAVE -> orange
                                    AttendanceStatus.WORKED -> green
                                },
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodySmall
                            )

                            Spacer(Modifier.height(10.dp))
                        }

                        // ثبت کارکرد
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveWorkDay(selectedDate, 480)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 5.dp,
                                    vertical = 10.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = green
                                )
                            ) {
                                Text(
                                    "روز کامل",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    editingRecord =
                                        selectedRecord?.status == AttendanceStatus.WORKED
                                    showWorkDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 5.dp,
                                    vertical = 10.dp
                                )
                            ) {
                                Text(
                                    if (selectedRecord?.status == AttendanceStatus.WORKED) {
                                        "ویرایش ساعت"
                                    } else {
                                        "ثبت ساعت"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(7.dp))

                        // وضعیت‌های دیگر
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSaveStatus(
                                        selectedDate,
                                        AttendanceStatus.ABSENT
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 3.dp,
                                    vertical = 7.dp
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
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 3.dp,
                                    vertical = 7.dp
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = orange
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
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 3.dp,
                                    vertical = 7.dp
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = orange
                                )
                            ) {
                                Text("تعطیل")
                            }
                        }

                        if (selectedRecord != null) {
                            Spacer(Modifier.height(2.dp))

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
                                    text = "حذف وضعیت ثبت‌شده",
                                    color = red
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // جمع کارکرد ماه
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(13.dp),
                color = colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 13.dp,
                        vertical = 10.dp
                    ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مجموع کارکرد این ماه",
                        color = colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = formatDuration(totalMinutes),
                        color = colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }

    // پنجره انتخاب ظاهر
    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = {
                showThemeDialog = false
            },
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    "ظاهر برنامه",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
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
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = themeMode == value,
                                onClick = {
                                    onThemeModeChange(value)
                                }
                            )

                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showThemeDialog = false
                    }
                ) {
                    Text("بستن")
                }
            }
        )
    }

    // پنجره ثبت و ویرایش ساعت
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
                onSaveWorkDay(
                    selectedDate,
                    hours * 60 + minutes
                )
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
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.13f),
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 5.dp,
                vertical = 10.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = title,
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun CalendarLegend(
    color: Color,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )

        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall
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
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                title,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "مدت زمان کارکرد را وارد کنید.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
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
            Button(
                onClick = {
                    if (
                        hours * 60 + minutes > 0 &&
                        !(hours == 24 && minutes > 0)
                    ) {
                        onConfirm(hours, minutes)
                    }
                },
                enabled = hours * 60 + minutes > 0 &&
                    !(hours == 24 && minutes > 0),
                shape = RoundedCornerShape(12.dp)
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(5.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(
                    onClick = {
                        if (value > 0) onChange(value - 1)
                    },
                    contentPadding = PaddingValues(
                        horizontal = 9.dp,
                        vertical = 2.dp
                    )
                ) {
                    Text(
                        "−",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Text(
                    text = value.toString(),
                    modifier = Modifier.widthIn(min = 24.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )

                TextButton(
                    onClick = {
                        if (value < max) onChange(value + 1)
                    },
                    contentPadding = PaddingValues(
                        horizontal = 9.dp,
                        vertical = 2.dp
                    )
                ) {
                    Text(
                        "+",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }
}
