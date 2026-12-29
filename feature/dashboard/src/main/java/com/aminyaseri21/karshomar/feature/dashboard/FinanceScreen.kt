
package com.aminyaseri21.karshomar.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aminyaseri21.karshomar.core.common.JalaliDateUtils
import com.aminyaseri21.karshomar.core.database.AdvanceEntity
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import com.aminyaseri21.karshomar.core.domain.SalaryCalculator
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
    onBack: () -> Unit,
    showSummaryInitially: Boolean = false
) {
    var selectedDateText by remember {
        mutableStateOf(JalaliDateUtils.format(LocalDate.now()))
    }

    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var editingAdvance by remember { mutableStateOf<AdvanceEntity?>(null) }
    var deletingAdvance by remember { mutableStateOf<AdvanceEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val formatter = remember {
        NumberFormat.getNumberInstance(Locale("fa", "IR"))
    }

    fun money(value: Long): String {
        return "${formatter.format(value)} تومان"
    }

    fun parsePersianDate(value: String): LocalDate? {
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

    val selectedDate = parsePersianDate(selectedDateText)

    val filteredRecords = selectedDate?.let { date ->
        records.filter { !it.date.isAfter(date) }
    } ?: emptyList()

    val salary = SalaryCalculator.calculateMonth(
        records = filteredRecords,
        dailyWage = settings.dailyWage,
        overtimeMultiplier = settings.overtimeMultiplier
    )

    val totalAdvances = selectedDate?.let { date ->
        advances.filter { advance ->
            parsePersianDate(advance.date)?.let {
                !it.isAfter(date)
            } ?: false
        }.sumOf { it.amount }
    } ?: 0L

    val netPayable = salary.totalPay - totalAdvances

    val workedDays = filteredRecords.count {
        it.status == AttendanceStatus.WORKED
    }

    val totalMinutes = filteredRecords
        .filter { it.status == AttendanceStatus.WORKED }
        .sumOf { it.workedMinutes }

    val durationText =
        "${formatter.format(totalMinutes / 60)} ساعت و " +
        "${formatter.format(totalMinutes % 60)} دقیقه"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBack) {
                Text("بازگشت")
            }

            Text(
                text = if (showSummaryInitially) {
                    "خلاصه کارکرد"
                } else {
                    "مدیریت مالی و حقوق"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = selectedDateText,
            onValueChange = { selectedDateText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("محاسبه تا تاریخ شمسی") },
            placeholder = { Text("1405/01/01") },
            singleLine = true,
            isError = selectedDate == null
        )

        if (selectedDate == null) {
            Text(
                text = "تاریخ را با قالب سال/ماه/روز وارد کنید.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        FinanceSummaryCard(
            title = "حقوق محاسبه‌شده",
            value = money(salary.totalPay)
        )

        FinanceSummaryCard(
            title = "مجموع مساعده پرداخت‌شده",
            value = money(totalAdvances)
        )

        FinanceSummaryCard(
            title = "مانده حقوق",
            value = money(netPayable),
            emphasized = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "خلاصه کارکرد تا تاریخ انتخابی",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FinanceInfoRow(
                    "روزهای ثبت‌شده کاری",
                    formatter.format(workedDays)
                )

                FinanceInfoRow(
                    "مجموع ساعات کارکرد",
                    durationText
                )

                FinanceInfoRow(
                    "اضافه‌کاری",
                    "${formatter.format(salary.overtimeMinutes / 60)} ساعت و " +
                        "${formatter.format(salary.overtimeMinutes % 60)} دقیقه"
                )

                FinanceInfoRow(
                    "حقوق عادی",
                    money(salary.regularPay)
                )

                FinanceInfoRow(
                    "مبلغ اضافه‌کاری",
                    money(salary.overtimePay)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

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
                }
            ) {
                Text("ثبت مساعده")
            }

            Text(
                text = "لیست مساعده‌ها",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (advances.isEmpty()) {
            Text(
                text = "هنوز مساعده‌ای ثبت نشده است.",
                modifier = Modifier.padding(vertical = 16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            advances.forEach { advance ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = money(advance.amount),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "تاریخ: ${advance.date}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        if (advance.note.isNotBlank()) {
                            Text(
                                text = advance.note,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    editingAdvance = advance
                                    amountText = advance.amount.toString()
                                    noteText = advance.note
                                    selectedDateText = advance.date
                                    showForm = true
                                    errorMessage = ""
                                }
                            ) {
                                Text("ویرایش")
                            }

                            TextButton(
                                onClick = {
                                    deletingAdvance = advance
                                }
                            ) {
                                Text(
                                    "حذف",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = {
                Text(
                    if (editingAdvance == null) {
                        "ثبت مساعده جدید"
                    } else {
                        "ویرایش مساعده"
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it.filter(Char::isDigit)
                        },
                        label = { Text("مبلغ به تومان") },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = selectedDateText,
                        onValueChange = {
                            selectedDateText = it
                        },
                        label = { Text("تاریخ شمسی") },
                        placeholder = { Text("1405/01/01") },
                        singleLine = true,
                        isError = parsePersianDate(selectedDateText) == null
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("توضیحات (اختیاری)") },
                        minLines = 2
                    )

                    if (errorMessage.isNotBlank()) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amount = amountText.toLongOrNull()
                        val validDate = parsePersianDate(selectedDateText)

                        if (amount == null || amount <= 0) {
                            errorMessage = "مبلغ معتبر وارد کنید."
                        } else if (validDate == null) {
                            errorMessage = "تاریخ شمسی معتبر وارد کنید."
                        } else {
                            val date = JalaliDateUtils.format(validDate)

                            if (editingAdvance == null) {
                                onAddAdvance(
                                    amount,
                                    date,
                                    noteText.trim()
                                )
                            } else {
                                onUpdateAdvance(
                                    editingAdvance!!.id,
                                    amount,
                                    date,
                                    noteText.trim()
                                )
                            }

                            showForm = false
                            editingAdvance = null
                        }
                    }
                ) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    deletingAdvance?.let { advance ->
        AlertDialog(
            onDismissRequest = { deletingAdvance = null },
            title = { Text("حذف مساعده") },
            text = {
                Text("آیا از حذف این مساعده اطمینان دارید؟")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAdvance(advance.id)
                        deletingAdvance = null
                    }
                ) {
                    Text(
                        "حذف",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingAdvance = null }
                ) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun FinanceSummaryCard(
    title: String,
    value: String,
    emphasized: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (emphasized) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                color = if (emphasized) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FinanceInfoRow(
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
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
