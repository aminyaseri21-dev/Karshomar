
package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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

private val WorkGreen = Color(0xFF15966A)
private val AbsentRed = Color(0xFFE34459)
private val LeaveOrange = Color(0xFFE99A27)
private val HolidayPurple = Color(0xFF8065E8)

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
    themeMode: String = "light",
    onThemeModeChange: (String) -> Unit = {},
    onAddAdvance: (Long, String, String) -> Unit = { _, _, _ -> }
) {
    val colors = MaterialTheme.colorScheme
    val isDark = themeMode == "dark"

    val blue = if (isDark) Color(0xFF173B63) else Color(0xFF2457A6)
    val green = if (isDark) Color(0xFF70D5A6) else WorkGreen
    val red = if (isDark) Color(0xFFFF8995) else AbsentRed
    val orange = if (isDark) Color(0xFFFFC66D) else LeaveOrange
    val purple = if (isDark) Color(0xFFB5A2FF) else HolidayPurple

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
    var showAdvanceDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf(false) }

    var advanceAmount by remember { mutableStateOf("") }
    var advanceNote by remember { mutableStateOf("") }
    var advanceDate by remember {
        mutableStateOf(JalaliDateUtils.format(today))
    }
    var advanceError by remember { mutableStateOf("") }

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

    fun parseAdvanceDate(value: String): LocalDate? {
        return try {
            val parts = value.trim().split("/")
            if (parts.size != 3) return null

            PersianDate.of(
                parts[0].toInt(),
                parts[1].toInt(),
                parts[2].toInt()
            ).toGregorian()
        } catch (_: Exception) {
            null
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {

        // محتوای قابل اسکرول صفحه
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            // هدر اصلی با لوگوی کارشمار
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isDark) Color(0xFF19334F) else blue,
                        RoundedCornerShape(
                            bottomStart = 30.dp,
                            bottomEnd = 30.dp
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(
                                    id = R.drawable.karshomar_logo
                                ),
                                contentDescription = "لوگوی کارشمار",
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(15.dp)),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(Modifier.width(10.dp))

                            Column(
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = "کارشمار",
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                Text(
                                    text = "مدیریت روزهای کاری من",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        HeaderAction(
                            icon = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            onClick = {
                                onThemeModeChange(if (isDark) "light" else "dark")
                            }
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // انتخاب ماه
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "‹",
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    selectedMonth = selectedMonth.plusMonths(1)
                                    selectedDate = selectedMonth.toGregorian()
                                }
                                .padding(horizontal = 12.dp),
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "▦",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(Modifier.width(9.dp))

                            Text(
                                text = "${monthNames[currentMonth - 1]} ${currentYear.toString()}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Text(
                            text = "›",
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    selectedMonth = selectedMonth.plusMonths(-1)
                                    selectedDate = selectedMonth.toGregorian()
                                }
                                .padding(horizontal = 12.dp),
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }

                    Spacer(Modifier.height(15.dp))

                    // کارت‌های آمار
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardStatCard(
                            title = "روز کاری",
                            value = numberFormat.format(workedDays),
                            icon = "✓",
                            background = if (isDark) Color(0xFF173F36) else Color(0xFFDDF5E9),
                            foreground = if (isDark) Color(0xFF8CE2B8) else Color(0xFF087B53),
                            modifier = Modifier.weight(1f)
                        )

                        DashboardStatCard(
                            title = "غیبت",
                            value = numberFormat.format(absentDays),
                            icon = "×",
                            background = if (isDark) Color(0xFF482A34) else Color(0xFFFFE1E6),
                            foreground = if (isDark) Color(0xFFFF9BA8) else Color(0xFFC52F48),
                            modifier = Modifier.weight(1f)
                        )

                        DashboardStatCard(
                            title = "مرخصی",
                            value = numberFormat.format(leaveDays),
                            icon = "☂",
                            background = if (isDark) Color(0xFF49391F) else Color(0xFFFFEED3),
                            foreground = if (isDark) Color(0xFFFFD28B) else Color(0xFFB97813),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                Spacer(Modifier.height(17.dp))

                // عنوان تقویم
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تقویم کاری",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "انتخاب روز",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(10.dp))

                // کارت تقویم
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    ),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonthButton(
                                title = "ماه بعد",
                                onClick = {
                                    selectedMonth = selectedMonth.plusMonths(1)
                                    selectedDate = selectedMonth.toGregorian()
                                }
                            )

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = monthNames[currentMonth - 1],
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = currentYear.toString(),
                                    color = colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            MonthButton(
                                title = "ماه قبل",
                                onClick = {
                                    selectedMonth = selectedMonth.plusMonths(-1)
                                    selectedDate = selectedMonth.toGregorian()
                                }
                            )
                        }

                        Spacer(Modifier.height(15.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            weekDays.forEachIndexed { index, day ->
                                Text(
                                    text = day,
                                    modifier = Modifier.weight(1f),
                                    color = if (index == 6) red else colors.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(Modifier.height(9.dp))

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
                                                .padding(3.dp)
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
                                            isSelected -> blue

                                            record?.status == AttendanceStatus.WORKED ->
                                                if (isDark) Color(0xFF1F493A)
                                                else Color(0xFFDDF4E8)

                                            record?.status == AttendanceStatus.ABSENT ->
                                                if (isDark) Color(0xFF542D38)
                                                else Color(0xFFFFE1E6)

                                            record?.status == AttendanceStatus.LEAVE ->
                                                if (isDark) Color(0xFF514027)
                                                else Color(0xFFFFEED3)

                                            record?.status == AttendanceStatus.HOLIDAY ->
                                                if (isDark) Color(0xFF393052)
                                                else Color(0xFFEDE7FF)

                                            isFriday ->
                                                if (isDark) Color(0xFF492B32)
                                                else Color(0xFFFFE5E5)

                                            else -> colors.surfaceVariant
                                        }

                                        val dayTextColor = when {
                                            isSelected -> Color.White
                                            isFriday -> red
                                            else -> colors.onSurface
                                        }

                                        Box(
                                            modifier = Modifier
                                                .padding(3.dp)
                                                .aspectRatio(1f)
                                                .clip(CircleShape)
                                                .background(dayBackground)
                                                .clickable {
                                                    selectedDate = date
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = numberFormat.format(day),
                                                color = dayTextColor,
                                                fontWeight = if (isSelected) {
                                                    FontWeight.ExtraBold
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

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CalendarLegend(green, "روز کاری")
                            CalendarLegend(red, "غیبت")
                            CalendarLegend(orange, "مرخصی")
                            CalendarLegend(purple, "تعطیل")
                        }
                    }
                }

                Spacer(Modifier.height(13.dp))

                // ثبت وضعیت روز
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(21.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = "ثبت وضعیت روز",
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "${numberFormat.format(JalaliDateUtils.getDay(selectedDate))} " +
                                        "${monthNames[JalaliDateUtils.getMonth(selectedDate) - 1]} " +
                                        "${JalaliDateUtils.getYear(selectedDate)}",
                                    color = colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Text(
                                text = "▦",
                                color = blue,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        if (selectedRecord != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.primaryContainer
                            ) {
                                Text(
                                    text = when (selectedRecord.status) {
                                        AttendanceStatus.WORKED ->
                                            "✓ کارکرد ثبت شده: ${formatDuration(selectedRecord.workedMinutes)}"
                                        AttendanceStatus.ABSENT -> "✕ وضعیت فعلی: غیبت"
                                        AttendanceStatus.LEAVE -> "مرخصی ثبت شده"
                                        AttendanceStatus.HOLIDAY -> "تعطیلی ثبت شده"
                                    },
                                    modifier = Modifier.padding(10.dp),
                                    color = colors.onPrimaryContainer,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(Modifier.height(10.dp))
                        }

                        if (isSelectedFriday) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) Color(0xFF492B32) else Color(0xFFFFE5E5)
                            ) {
                                Text(
                                    text = "جمعه؛ روز تعطیل هفتگی",
                                    modifier = Modifier.padding(13.dp),
                                    color = red,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            // روز کامل و ثبت ساعت
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ActionButton(
                                    title = "روز کامل",
                                    icon = "✓",
                                    background = green,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    onSaveWorkDay(selectedDate, 480)
                                }

                                ActionButton(
                                    title = if (selectedRecord?.status == AttendanceStatus.WORKED) {
                                        "ویرایش ساعت"
                                    } else {
                                        "ثبت ساعت"
                                    },
                                    icon = "◷",
                                    background = blue,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    editingRecord =
                                        selectedRecord?.status == AttendanceStatus.WORKED
                                    showWorkDialog = true
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            // غیبت و مرخصی و تعطیلی
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ActionButton(
                                    title = "غیبت",
                                    icon = "×",
                                    background = red,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    onSaveStatus(selectedDate, AttendanceStatus.ABSENT)
                                }

                                ActionButton(
                                    title = "مرخصی",
                                    icon = "☂",
                                    background = orange,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    onSaveStatus(selectedDate, AttendanceStatus.LEAVE)
                                }

                                ActionButton(
                                    title = "تعطیل",
                                    icon = "✦",
                                    background = purple,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    onSaveStatus(selectedDate, AttendanceStatus.HOLIDAY)
                                }
                            }

                            if (selectedRecord != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { onDeleteRecord(selectedDate) },
                                        shape = RoundedCornerShape(13.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isDark) Color(0xFF572D39) else Color(0xFFFFE8EB),
                                            contentColor = if (isDark) Color(0xFFFFC2CB) else Color(0xFFAA3044)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp)
                                    ) {
                                        Text("حذف وضعیت ثبت‌شده", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ثبت مساعده در صفحه اصلی
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            advanceAmount = ""
                            advanceNote = ""
                            advanceDate = JalaliDateUtils.format(selectedDate)
                            advanceError = ""
                            showAdvanceDialog = true
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF173B34) else Color(0xFFE4F4EE)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "ثبت مساعده",
                                color = if (isDark) Color(0xFFE2F5ED) else Color(0xFF174E3E),
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "ثبت مبلغ پیش‌پرداخت و تاریخ پرداخت",
                                color = if (isDark) Color(0xFFB0D3C8) else Color(0xFF527568),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Text(
                            text = "＋",
                            color = if (isDark) Color(0xFF8ED9BD) else Color(0xFF176B53),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "▣",
                            color = if (isDark) Color(0xFF8ED9BD) else Color(0xFF176B53),
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // جمع کارکرد ماه
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    color = if (isDark) Color(0xFF1D2D42) else Color(0xFFE9F0FA)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "مجموع کارکرد این ماه",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = formatDuration(totalMinutes),
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.onSurface,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "◷",
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }

                Spacer(Modifier.height(15.dp))
            }
        }

        // نوار ناوبری پایین
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colors.surface,
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavigationItem(
                    icon = Icons.Outlined.Home,
                    title = "خانه",
                    selected = true,
                    onClick = {}
                )
                BottomNavigationItem(
                    icon = Icons.Outlined.Calculate,
                    title = "محاسبه حقوق",
                    onClick = onSalaryClick
                )
                BottomNavigationItem(
                    icon = Icons.Outlined.Assessment,
                    title = "گزارشات",
                    onClick = onReportsClick
                )
                BottomNavigationItem(
                    icon = Icons.Outlined.Settings,
                    title = "تنظیمات",
                    onClick = onSettingsClick
                )
            }
        }
    }

    // دیالوگ ثبت مساعده
    if (showAdvanceDialog) {
        AlertDialog(
            onDismissRequest = {
                showAdvanceDialog = false
            },
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "ثبت مساعده جدید",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = advanceAmount,
                        onValueChange = {
                            advanceAmount = it.filter(Char::isDigit)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("مبلغ مساعده به تومان") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = advanceDate,
                        onValueChange = {
                            advanceDate = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("تاریخ شمسی") },
                        placeholder = { Text("1405/01/01") },
                        singleLine = true,
                        isError = parseAdvanceDate(advanceDate) == null
                    )

                    OutlinedTextField(
                        value = advanceNote,
                        onValueChange = {
                            advanceNote = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("توضیحات (اختیاری)") },
                        minLines = 2
                    )

                    if (advanceError.isNotBlank()) {
                        Text(
                            text = advanceError,
                            color = colors.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = advanceAmount.toLongOrNull()
                        val date = parseAdvanceDate(advanceDate)

                        when {
                            amount == null || amount <= 0 -> {
                                advanceError = "مبلغ معتبر وارد کنید."
                            }

                            date == null -> {
                                advanceError = "تاریخ شمسی معتبر وارد کنید."
                            }

                            else -> {
                                onAddAdvance(
                                    amount,
                                    JalaliDateUtils.format(date),
                                    advanceNote.trim()
                                )
                                showAdvanceDialog = false
                            }
                        }
                    }
                ) {
                    Text("ثبت مساعده")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAdvanceDialog = false
                    }
                ) {
                    Text("انصراف")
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
}

@Composable
private fun HeaderAction(
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(39.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = "تغییر حالت نمایش",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun DashboardStatCard(
    title: String,
    value: String,
    icon: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = background,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 5.dp,
                vertical = 12.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = foreground
            ) {
                Box(
                    modifier = Modifier.size(27.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = icon,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(Modifier.height(5.dp))

            Text(
                text = title,
                color = foreground,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = value,
                color = foreground,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun MonthButton(
    title: String,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        contentPadding = PaddingValues(
            horizontal = 9.dp,
            vertical = 5.dp
        ),
        shape = RoundedCornerShape(11.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall
        )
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
                .size(9.dp)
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
private fun ActionButton(
    title: String,
    icon: String,
    background: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(13.dp),
        contentPadding = PaddingValues(
            horizontal = 4.dp,
            vertical = 9.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = background,
            contentColor = Color.White
        )
    ) {
        Text(
            text = "$title  $icon",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun BottomNavigationItem(
    icon: ImageVector,
    title: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val tint = if (selected) colors.primary else colors.onSurfaceVariant

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(15.dp))
            .background(
                if (selected) colors.primaryContainer.copy(alpha = 0.75f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 17.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(23.dp)
        )

        Text(
            text = title,
            color = tint,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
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
