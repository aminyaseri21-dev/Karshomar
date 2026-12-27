
package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF123F80)
private val Green = Color(0xFF249B65)
private val Red = Color(0xFFE05252)
private val Blue = Color(0xFF4389D8)
private val Background = Color(0xFFF4F6FA)

@Composable
fun DashboardScreen(
    onSettingsClick: () -> Unit = {},
    onReportsClick: () -> Unit = {}
) {
    var selectedDay by remember { mutableIntStateOf(28) }
    var showHoursDialog by remember { mutableStateOf(false) }
    var hours by remember { mutableIntStateOf(8) }
    var minutes by remember { mutableIntStateOf(0) }

    var dayStatuses by remember {
        mutableStateOf(
            mapOf(
                1 to "work",
                2 to "work",
                3 to "work",
                4 to "work",
                5 to "work"
            )
        )
    }

    val workedDays = dayStatuses.values.count {
        it == "work"
    }

    val totalMinutes = dayStatuses.values.count {
        it == "work"
    } * 480

    val dailyWage = 1_200_000L
    val estimatedSalary = workedDays * dailyWage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        // Header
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
                .padding(
                    horizontal = 20.dp,
                    vertical = 22.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "کارشمار",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = "مدیریت روزهای کاری من",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
            }

            IconButton(onClick = onSettingsClick) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "تنظیمات",
                    tint = Color.White
                )
            }

            Icon(
                Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {

            Spacer(Modifier.height(18.dp))

            Text(
                text = "خلاصه کارکرد ماه",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF202B3C)
            )

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    title = "روزهای کاری",
                    value = workedDays.toString(),
                    color = Green,
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "روزهای غیبت",
                    value = dayStatuses.values.count {
                        it == "absent"
                    }.toString(),
                    color = Red,
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "مرخصی",
                    value = dayStatuses.values.count {
                        it == "leave"
                    }.toString(),
                    color = Blue,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "ثبت وضعیت روز",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF202B3C)
            )

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusButton(
                    title = "حضور",
                    color = Green,
                    modifier = Modifier.weight(1f)
                ) {
                    dayStatuses = dayStatuses + (selectedDay to "work")
                }

                StatusButton(
                    title = "غیبت",
                    color = Red,
                    modifier = Modifier.weight(1f)
                ) {
                    dayStatuses = dayStatuses + (selectedDay to "absent")
                }

                StatusButton(
                    title = "مرخصی",
                    color = Blue,
                    modifier = Modifier.weight(1f)
                ) {
                    dayStatuses = dayStatuses + (selectedDay to "leave")
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        hours = 8
                        minutes = 0
                        dayStatuses = dayStatuses + (selectedDay to "work")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Navy
                    )
                ) {
                    Text("ثبت روز کامل (۸ ساعت)")
                }

                OutlinedButton(
                    onClick = { showHoursDialog = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ثبت ساعات کار")
                }
            }

            Spacer(Modifier.height(22.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تقویم ماه",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF202B3C),
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "ماه جاری",
                    color = Navy,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            "ش",
                            "ی",
                            "د",
                            "س",
                            "چ",
                            "پ",
                            "ج"
                        ).forEach {
                            Text(
                                text = it,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                color = Color.Gray,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        modifier = Modifier.height(210.dp),
                        userScrollEnabled = false
                    ) {
                        items((1..31).toList()) { day ->
                            val status = dayStatuses[day]

                            val color = when (status) {
                                "work" -> Green
                                "absent" -> Red
                                "leave" -> Blue
                                else -> Color(0xFFF0F2F6)
                            }

                            Box(
                                modifier = Modifier
                                    .padding(3.dp)
                                    .aspectRatio(1f)
                                    .background(
                                        color = if (selectedDay == day)
                                            Navy
                                        else
                                            color,
                                        CircleShape
                                    )
                                    .clickable {
                                        selectedDay = day
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    color = if (
                                        selectedDay == day ||
                                        status != null
                                    ) Color.White
                                    else Color(0xFF263445),
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedDay == day)
                                        FontWeight.Bold
                                    else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onReportsClick() },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "حقوق تخمینی ماه",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "%,d تومان".format(estimatedSalary),
                        color = Navy,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "مشاهده گزارش حقوق و کارکرد",
                        color = Blue,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    if (showHoursDialog) {
        AlertDialog(
            onDismissRequest = {
                showHoursDialog = false
            },
            title = {
                Text("ثبت ساعات کار روز $selectedDay")
            },
            text = {
                Column {
                    Text("ساعت کارکرد")

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        NumberControl(hours) {
                            if (it in 0..24) hours = it
                        }

                        Text("ساعت")

                        Spacer(Modifier.width(12.dp))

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
                        if (hours * 60 + minutes > 0) {
                            dayStatuses = dayStatuses +
                                (selectedDay to "work")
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
                .padding(vertical = 15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = color,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = title,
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
        Text(
            text = title,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun NumberControl(
    value: Int,
    onChange: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = { onChange(value - 1) }
        ) {
            Text("−", fontSize = 20.sp)
        }

        Text(
            text = value.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        TextButton(
            onClick = { onChange(value + 1) }
        ) {
            Text("+", fontSize = 20.sp)
        }
    }
}
