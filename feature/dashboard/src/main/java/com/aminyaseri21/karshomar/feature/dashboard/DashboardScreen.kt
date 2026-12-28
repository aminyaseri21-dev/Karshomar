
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
import androidx.compose.ui.unit.dp
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import com.aminyaseri21.karshomar.core.common.JalaliDateUtils
import com.github.mfathi91.time.PersianDate
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

private val Blue = Color(0xFF123F80)
private val Green = Color(0xFF239B69)
private val Red = Color(0xFFD94B4B)
private val Orange = Color(0xFFE69A32)
private val LightBackground = Color(0xFFF4F6FA)

private val monthNames = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر",
    "مرداد", "شهریور", "مهر", "آبان",
    "آذر", "دی", "بهمن", "اسفند"
)

private val weekDays = listOf(
    "ش", "ی", "د", "س", "چ", "پ", "ج"
)

@Composable
fun DashboardScreen(
    records: List<AttendanceRecord>,
    onSaveWorkDay: (LocalDate, Int) -> Unit,
    onSaveStatus: (LocalDate, AttendanceStatus) -> Unit,
    onSettingsClick: () -> Unit = {},
    onReportsClick: () -> Unit = {}
) {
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

    val selectedRecord = records.firstOrNull {
        it.date == selectedDate
    }

    val currentYear = selectedMonth.year
    val currentMonth = selectedMonth.monthValue

    val firstDay = selectedMonth.toGregorian()
    val monthLength = selectedMonth.lengthOfMonth()

    val firstDayOffset =
        (firstDay.dayOfWeek.value + 1) % 7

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
            .background(LightBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Blue,
                    RoundedCornerShape(
                        bottomStart = 28.dp,
                        bottomEnd = 28.dp
                    )
                )
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 24.dp,
                    bottom = 26.dp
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
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                TextButton(onClick = onSettingsClick) {
                    Text("تنظیمات", color = Color.White)
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                "${monthNames[currentMonth - 1]} $currentYear",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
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

                TextButton(onClick = onReportsClick) {
                    Text("گزارش حقوق")
                }
            }

            Spacer(Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                selectedMonth =
                                    selectedMonth.plusMonths(-1)
                                selectedDate = selectedMonth.toGregorian()
                            }
                        ) {
                            Text("ماه قبل")
                        }

                        Text(
                            "${monthNames[currentMonth - 1]} $currentYear",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )

                        TextButton(
                            onClick = {
                                selectedMonth =
                                    selectedMonth.plusMonths(1)
                                selectedDate = selectedMonth.toGregorian()
                            }
                        ) {
                            Text("ماه بعد")
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        weekDays.forEachIndexed { index, day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                color = if (index == 6) Red else Color.DarkGray,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    val calendarCells =
                        (0 until firstDayOffset).map { null } +
                            (1..monthLength).map { it }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        modifier = Modifier.height(260.dp),
                        userScrollEnabled = false
                    ) {
                        items(calendarCells) { day ->
                            if (day == null) {
                                Box(
                                    modifier = Modifier
                                        .padding(3.dp)
                                        .aspectRatio(1f)
                                )
                            } else {
                                val date = selectedMonth
                                    .withDayOfMonth(day)
                                    .toGregorian()

                                val record = records.firstOrNull {
                                    it.date == date
                                }

                                val isFriday =
                                    date.dayOfWeek.value == 5

                                val isSelected = date == selectedDate

                                val dayColor = when {
                                    isSelected -> Blue
                                    isFriday -> Color(0xFFFFE5E5)
                                    record?.status == AttendanceStatus.WORKED ->
                                        Color(0xFFDDF4E8)
                                    record?.status == AttendanceStatus.ABSENT ->
                                        Color(0xFFFFE1E1)
                                    record?.status == AttendanceStatus.LEAVE ->
                                        Color(0xFFFFEFD7)
                                    else -> Color(0xFFF1F3F7)
                                }

                                val textColor = when {
                                    isSelected -> Color.White
                                    isFriday -> Red
                                    else -> Color(0xFF263238)
                                }

                                Box(
                                    modifier = Modifier
                                        .padding(3.dp)
                                        .aspectRatio(1f)
                                        .background(
                                            dayColor,
                                            CircleShape
                                        )
                                        .clickable {
                                            selectedDate = date
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        numberFormat.format(day),
                                        color = textColor,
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

            Spacer(Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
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

                    Spacer(Modifier.height(8.dp))

                    if (selectedRecord != null) {
                        Text(
                            text = when (selectedRecord.status) {
                                AttendanceStatus.WORKED ->
                                    "کارکرد ثبت‌شده: ${formatDuration(selectedRecord.workedMinutes)}"
                                AttendanceStatus.ABSENT -> "وضعیت: غیبت"
                                AttendanceStatus.LEAVE -> "وضعیت: مرخصی"
                                AttendanceStatus.HOLIDAY -> "وضعیت: تعطیل"
                            },
                            color = Blue
                        )

                        TextButton(
                            onClick = {
                                onSaveStatus(
                                    selectedDate,
                                    AttendanceStatus.HOLIDAY
                                )
                            }
                        ) {
                            Text("حذف وضعیت ثبت‌شده")
                        }
                    } else if (selectedDate.dayOfWeek.value == 5) {
                        Text(
                            "جمعه - روز تعطیل",
                            color = Red
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveWorkDay(selectedDate, 480)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Green
                                )
                            ) {
                                Text("روز کامل")
                            }

                            OutlinedButton(
                                onClick = {
                                    showWorkDialog = true
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("ثبت ساعت")
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSaveStatus(
                                        selectedDate,
                                        AttendanceStatus.ABSENT
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Red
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
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("مرخصی")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                "مجموع کارکرد ماه: ${formatDuration(totalMinutes)}",
                fontWeight = FontWeight.Bold,
                color = Blue
            )
        }
    }

    if (showWorkDialog) {
        WorkHoursDialog(
            onDismiss = {
                showWorkDialog = false
            },
            onConfirm = { hours, minutes ->
                onSaveWorkDay(
                    selectedDate,
                    hours * 60 + minutes
                )
                showWorkDialog = false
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
            .padding(12.dp),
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
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var hours by remember { mutableIntStateOf(8) }
    var minutes by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("ثبت ساعات کار")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("مدت کارکرد امروز را وارد کن.")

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
                    if (hours * 60 + minutes > 0) {
                        onConfirm(hours, minutes)
                    }
                },
                enabled = hours * 60 + minutes > 0
            ) {
                Text("ثبت")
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
        Text(label)

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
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
