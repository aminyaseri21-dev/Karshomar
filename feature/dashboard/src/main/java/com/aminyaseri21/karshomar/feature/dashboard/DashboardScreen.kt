
package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import androidx.compose.ui.unit.sp
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import java.time.LocalDate
import java.time.YearMonth

private val Navy = Color(0xFF123F80)
private val Green = Color(0xFF249B65)
private val Red = Color(0xFFE05252)
private val Blue = Color(0xFF4389D8)
private val Background = Color(0xFFF4F6FA)

@Composable
fun DashboardScreen(
    records: List<AttendanceRecord>,
    onSaveWorkDay: (LocalDate, Int) -> Unit,
    onSaveStatus: (LocalDate, AttendanceStatus) -> Unit,
    onSettingsClick: () -> Unit = {},
    onReportsClick: () -> Unit = {}
) {
    val today = LocalDate.now()
    val currentMonth = YearMonth.from(today)

    var selectedDate by remember {
        mutableStateOf(today)
    }

    var showHoursDialog by remember {
        mutableStateOf(false)
    }

    var hours by remember { mutableIntStateOf(8) }
    var minutes by remember { mutableIntStateOf(0) }

    val monthRecords = records.filter {
        YearMonth.from(it.date) == currentMonth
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

    val totalWorkedMinutes = monthRecords.sumOf {
        if (it.status == AttendanceStatus.WORKED) {
            it.workedMinutes
        } else {
            0
        }
    }

    val monthLength = currentMonth.lengthOfMonth()
    val firstDayOffset = currentMonth.atDay(1)
        .dayOfWeek.value.let { (it + 1) % 7 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Navy,
                    RoundedCornerShape(
                        bottomStart = 26.dp,
                        bottomEnd = 26.dp
                    )
                )
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "کارشمار",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    "مدیریت روزهای کاری من",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
            }

            TextButton(onClick = onSettingsClick) {
                Text("تنظیمات", color = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(18.dp))

            Text(
                "خلاصه کارکرد ماه",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                SummaryCard(
                    "روزهای کاری",
                    workedDays.toString(),
                    Green,
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "غیبت",
                    absentDays.toString(),
                    Red,
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "مرخصی",
                    leaveDays.toString(),
                    Blue,
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        "مجموع ساعات کارکرد",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "${totalWorkedMinutes / 60} ساعت و ${totalWorkedMinutes % 60} دقیقه",
                        color = Navy,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "ثبت وضعیت روز",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(5.dp))

            Text(
                "تاریخ انتخاب‌شده: ${selectedDate}",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusButton(
                    "حضور",
                    Green,
                    Modifier.weight(1f)
                ) {
                    onSaveWorkDay(selectedDate, 480)
                }

                StatusButton(
                    "غیبت",
                    Red,
                    Modifier.weight(1f)
                ) {
                    onSaveStatus(
                        selectedDate,
                        AttendanceStatus.ABSENT
                    )
                }

                StatusButton(
                    "مرخصی",
                    Blue,
                    Modifier.weight(1f)
                ) {
                    onSaveStatus(
                        selectedDate,
                        AttendanceStatus.LEAVE
                    )
                }
            }

            Spacer(Modifier.height(9.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onSaveWorkDay(selectedDate, 480)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Navy
                    )
                ) {
                    Text("ثبت روز کامل")
                }

                OutlinedButton(
                    onClick = {
                        hours = 8
                        minutes = 0
                        showHoursDialog = true
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ثبت ساعات کار")
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "تقویم ماه جاری",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    currentMonth.toString(),
                    color = Navy,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(Modifier.padding(10.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
                            .forEach { dayName ->
                                Text(
                                    dayName,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                    }

                    Spacer(Modifier.height(8.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        modifier = Modifier.height(210.dp),
                        userScrollEnabled = false
                    ) {
                        items(firstDayOffset + monthLength) { index ->
                            if (index < firstDayOffset) {
                                Box(Modifier.aspectRatio(1f))
                            } else {
                                val day = index - firstDayOffset + 1
                                val date = currentMonth.atDay(day)
                                val record = records.firstOrNull {
                                    it.date == date
                                }

                                val statusColor = when (record?.status) {
                                    AttendanceStatus.WORKED -> Green
                                    AttendanceStatus.ABSENT -> Red
                                    AttendanceStatus.LEAVE -> Blue
                                    else -> Color(0xFFF0F2F6)
                                }

                                Box(
                                    modifier = Modifier
                                        .padding(3.dp)
                                        .aspectRatio(1f)
                                        .background(
                                            if (selectedDate == date) Navy
                                            else statusColor,
                                            CircleShape
                                        )
                                        .clickable {
                                            selectedDate = date
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        day.toString(),
                                        color = if (
                                            selectedDate == date ||
                                            record != null
                                        ) Color.White
                                        else Color(0xFF263445),
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = onReportsClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("مشاهده گزارش‌ها")
            }
        }
    }

    if (showHoursDialog) {
        AlertDialog(
            onDismissRequest = {
                showHoursDialog = false
            },
            title = {
                Text("ثبت ساعات کار")
            },
            text = {
                Column {
                    Text("ساعت و دقیقه کارکرد را مشخص کن.")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberControl(hours) {
                            if (it in 0..24) hours = it
                        }

                        Text("ساعت")

                        Spacer(Modifier.width(8.dp))

                        NumberControl(minutes) {
                            if (it in 0..59) minutes = it
                        }

                        Text("دقیقه")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val total = hours * 60 + minutes
                        if (total > 0) {
                            onSaveWorkDay(selectedDate, total)
                        }
                        showHoursDialog = false
                    }
                ) {
                    Text("ثبت")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showHoursDialog = false
                    }
                ) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                color = color,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(5.dp))

            Text(
                title,
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun StatusButton(
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        ),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(title, fontSize = 13.sp)
    }
}

@Composable
private fun NumberControl(
    value: Int,
    onChange: (Int) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { onChange(value - 1) }) {
            Text("−", fontSize = 20.sp)
        }

        Text(
            value.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        TextButton(onClick = { onChange(value + 1) }) {
            Text("+", fontSize = 20.sp)
        }
    }
}
