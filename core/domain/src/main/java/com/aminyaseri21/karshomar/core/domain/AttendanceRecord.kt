
package com.aminyaseri21.karshomar.core.domain

import java.time.DayOfWeek
import java.time.LocalDate

enum class AttendanceStatus {
    WORKED,
    ABSENT,
    LEAVE,
    HOLIDAY
}

data class AttendanceRecord(
    val date: LocalDate,
    val status: AttendanceStatus,
    val workedMinutes: Int = 0
) {
    init {
        require(workedMinutes >= 0) {
            "Worked minutes cannot be negative"
        }
    }
}

data class SalaryBreakdown(
    val regularMinutes: Int,
    val overtimeMinutes: Int,
    val regularPay: Long,
    val overtimePay: Long
) {
    val totalPay: Long
        get() = regularPay + overtimePay
}

object SalaryCalculator {

    private const val NORMAL_DAILY_MINUTES = 480L

    fun calculateDay(
        record: AttendanceRecord,
        dailyWage: Long,
        overtimeMultiplier: Double = 1.0
    ): SalaryBreakdown {

        require(dailyWage >= 0)
        require(overtimeMultiplier >= 0.0)

        if (
            record.date.dayOfWeek == DayOfWeek.FRIDAY ||
            record.status != AttendanceStatus.WORKED
        ) {
            return SalaryBreakdown(0, 0, 0, 0)
        }

        val regularMinutes =
            minOf(
                record.workedMinutes,
                NORMAL_DAILY_MINUTES.toInt()
            )

        val overtimeMinutes =
            maxOf(
                0,
                record.workedMinutes - NORMAL_DAILY_MINUTES.toInt()
            )

        val minuteRate =
            dailyWage.toDouble() / NORMAL_DAILY_MINUTES

        val regularPay =
            (regularMinutes * minuteRate).toLong()

        val overtimePay =
            (overtimeMinutes * minuteRate * overtimeMultiplier).toLong()

        return SalaryBreakdown(
            regularMinutes = regularMinutes,
            overtimeMinutes = overtimeMinutes,
            regularPay = regularPay,
            overtimePay = overtimePay
        )
    }

    fun calculateMonth(
        records: List<AttendanceRecord>,
        dailyWage: Long,
        overtimeMultiplier: Double = 1.0
    ): SalaryBreakdown {

        val dailyResults = records.map {
            calculateDay(it, dailyWage, overtimeMultiplier)
        }

        return SalaryBreakdown(
            regularMinutes = dailyResults.sumOf {
                it.regularMinutes
            },
            overtimeMinutes = dailyResults.sumOf {
                it.overtimeMinutes
            },
            regularPay = dailyResults.sumOf {
                it.regularPay
            },
            overtimePay = dailyResults.sumOf {
                it.overtimePay
            }
        )
    }
}
