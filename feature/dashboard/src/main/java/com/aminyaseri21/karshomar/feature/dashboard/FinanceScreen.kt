package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aminyaseri21.karshomar.core.common.JalaliDateUtils
import com.aminyaseri21.karshomar.core.database.AdvanceEntity
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import com.aminyaseri21.karshomar.core.domain.SalaryCalculator
import com.aminyaseri21.karshomar.core.domain.SalaryBreakdown
import com.aminyaseri21.karshomar.core.domain.SalarySettings
import com.github.mfathi91.time.PersianDate
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

@Composable
fun FinanceScreen(
    records: List<AttendanceRecord>,
    settings: SalarySettings,
    advances: List<AdvanceEntity>,
    onAddAdvance: (Long, String, String) -> Unit,
    onUpdateAdvance: (Long, Long, String, String) -> Unit,
    onDeleteAdvance: (Long) -> Unit,
    onBack: () -> Unit
) {
    var salaryResult by remember { mutableStateOf<SalaryBreakdown?>(null) }
    var selectedDateText by remember { mutableStateOf(JalaliDateUtils.format(LocalDate.now())) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var editingAdvance by remember { mutableStateOf<AdvanceEntity?>(null) }
    var deletingAdvance by remember { mutableStateOf<AdvanceEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val formatter = remember { NumberFormat.getNumberInstance(Locale("fa", "IR")) }
    val financeBlue = MaterialTheme.colorScheme.primary
    val financeGreen = MaterialTheme.colorScheme.secondary
    val financeRed = MaterialTheme.colorScheme.error
    val financeOrange = if (MaterialTheme.colorScheme.background.red < 0.1f) {
        Color(0xFFE7B56F)
    } else {
        Color(0xFFB97825)
    }
    fun money(value: Long) = "${formatter.format(value)} تومان"
    fun parsePersianDate(value: String): LocalDate? = try {
        val parts = value.trim().split("/")
        if (parts.size != 3) null
        else PersianDate.of(parts[0].toInt(), parts[1].toInt(), parts[2].toInt()).toGregorian()
    } catch (_: Exception) {
        null
    }

    val selectedDate = parsePersianDate(selectedDateText)
    val filteredRecords = selectedDate?.let { date -> records.filter { !it.date.isAfter(date) } } ?: emptyList()
    val totalAdvances = selectedDate?.let { date ->
        advances.filter { advance -> parsePersianDate(advance.date)?.let { !it.isAfter(date) } ?: false }
            .sumOf { it.amount }
    } ?: 0L
    val workedDays = filteredRecords.count { it.status == AttendanceStatus.WORKED }
    val workedRecords = filteredRecords.filter { it.status == AttendanceStatus.WORKED }
    val totalMinutes = workedRecords.sumOf { it.workedMinutes }
    val overtimeMinutes = workedRecords.sumOf { (it.workedMinutes - 480).coerceAtLeast(0) }
    val durationText = "${formatter.format(totalMinutes / 60)} ساعت و ${formatter.format(totalMinutes % 60)} دقیقه"
    val overtimeText = "${formatter.format(overtimeMinutes / 60)} ساعت و ${formatter.format(overtimeMinutes % 60)} دقیقه"

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth()
                    .padding(start = 116.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    "محاسبه حقوق",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "محاسبه حقوق و مدیریت مساعده‌ها",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clickable(onClick = onBack),
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "بازگشت",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "←",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        FinanceSectionCard(title = "تاریخ محاسبه", subtitle = "حقوق و کارکرد تا تاریخ انتخاب‌شده") {
            OutlinedTextField(
                value = selectedDateText,
                onValueChange = { selectedDateText = it; salaryResult = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("تاریخ شمسی") },
                textStyle = TextStyle(textAlign = TextAlign.End),
                placeholder = { Text("1405/01/01") },
                singleLine = true,
                isError = selectedDate == null
            )
            if (selectedDate == null) {
                Text(
                    "تاریخ را با قالب سال/ماه/روز وارد کنید.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        FinanceSectionCard(title = "خلاصه کارکرد", subtitle = "آمار تجمیعی تا تاریخ انتخابی") {
            FinanceInfoRow("روزهای ثبت‌شده کاری", formatter.format(workedDays))
            FinanceInfoRow("مجموع ساعات کارکرد", durationText)
            FinanceInfoRow("میزان اضافه‌کاری", overtimeText)
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                salaryResult = SalaryCalculator.calculateMonth(
                    records = filteredRecords,
                    dailyWage = settings.dailyWage,
                    overtimeMultiplier = settings.overtimeMultiplier
                )
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            enabled = selectedDate != null,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("محاسبه حقوق", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        salaryResult?.let { salary ->
            val netPayable = salary.totalPay - totalAdvances
            Spacer(Modifier.height(10.dp))
            FinanceSectionCard(title = "نتیجه محاسبه حقوق", subtitle = "حقوق و مساعده‌ها تا تاریخ انتخاب‌شده") {
                FinanceSummaryCard("حقوق کسب‌شده", money(salary.totalPay), accent = financeBlue)
                FinanceSummaryCard("مجموع مساعده پرداخت‌شده", money(totalAdvances), accent = financeOrange)
                FinanceSummaryCard(
                    "مانده قابل پرداخت",
                    money(netPayable),
                    accent = if (netPayable < 0) financeRed else financeGreen,
                    emphasized = true
                )
                FinanceInfoRow("حقوق عادی", money(salary.regularPay))
                FinanceInfoRow("مبلغ اضافه‌کاری", money(salary.overtimePay))
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    editingAdvance = null
                    amountText = ""
                    noteText = ""
                    showForm = true
                    errorMessage = ""
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = financeBlue)
            ) { Text("＋ ثبت مساعده") }
            Text("مساعده‌ها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))

        if (advances.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    "هنوز مساعده‌ای ثبت نشده است.",
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            advances.forEach { advance ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(money(advance.amount), fontWeight = FontWeight.Bold, color = financeBlue)
                        Text("تاریخ: ${advance.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (advance.note.isNotBlank()) Text(advance.note, style = MaterialTheme.typography.bodyMedium)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            TextButton(onClick = {
                                editingAdvance = advance
                                amountText = advance.amount.toString()
                                noteText = advance.note
                                selectedDateText = advance.date
                                showForm = true
                                errorMessage = ""
                            }) { Text("ویرایش") }
                            TextButton(onClick = { deletingAdvance = advance }) {
                                Text("حذف", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    if (editingAdvance == null) "ثبت مساعده جدید" else "ویرایش مساعده",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("مبلغ به تومان") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = selectedDateText,
                        onValueChange = { selectedDateText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("تاریخ شمسی") },
                        placeholder = { Text("1405/01/01") },
                        singleLine = true,
                        isError = parsePersianDate(selectedDateText) == null
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("توضیحات (اختیاری)") },
                        minLines = 2
                    )
                    if (errorMessage.isNotBlank()) {
                        Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = amountText.toLongOrNull()
                        val validDate = parsePersianDate(selectedDateText)
                        when {
                            amount == null || amount <= 0 -> errorMessage = "مبلغ معتبر وارد کنید."
                            validDate == null -> errorMessage = "تاریخ شمسی معتبر وارد کنید."
                            else -> {
                                val date = JalaliDateUtils.format(validDate)
                                val current = editingAdvance
                                if (current == null) onAddAdvance(amount, date, noteText.trim())
                                else onUpdateAdvance(current.id, amount, date, noteText.trim())
                                showForm = false
                                editingAdvance = null
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = financeBlue)
                ) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("انصراف") } }
        )
    }

    deletingAdvance?.let { advance ->
        AlertDialog(
            onDismissRequest = { deletingAdvance = null },
            shape = RoundedCornerShape(22.dp),
            title = { Text("حذف مساعده", fontWeight = FontWeight.Bold) },
            text = { Text("آیا از حذف این مساعده اطمینان دارید؟") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteAdvance(advance.id)
                    deletingAdvance = null
                }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deletingAdvance = null }) { Text("انصراف") } }
        )
    }
    }
}

@Composable
private fun FinanceSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.End
            )
            Text(
                subtitle,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End
            )
            content()
        }
    }
}

@Composable
private fun FinanceSummaryCard(
    title: String,
    value: String,
    accent: Color,
    emphasized: Boolean = false
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (emphasized) MaterialTheme.colorScheme.primaryContainer else accent.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = if (emphasized) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End
            )
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (emphasized) MaterialTheme.colorScheme.onPrimaryContainer else accent,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun FinanceInfoRow(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start
        )
        Spacer(Modifier.width(8.dp))
        Text(
            value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}
