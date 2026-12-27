
package com.aminyaseri21.karshomar.core.domain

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
        overtimeMultiplier: Double
    ): SalaryBreakdown {

        require(dailyWage >= 0)
        require(overtimeMultiplier >= 0.0)

        if (record.status != AttendanceStatus.WORKED) {
            return SalaryBreakdown(
                regularMinutes = 0,
                overtimeMinutes = 0,
                regularPay = 0,
                overtimePay = 0
            )
        }

        val regularMinutes = minOf(
            record.workedMinutes,
            NORMAL_DAILY_MINUTES.toInt()
        )

        val overtimeMinutes = maxOf(
            0,
            record.workedMinutes - NORMAL_DAILY_MINUTES.toInt()
        )

        val regularPay = (
            dailyWage * regularMinutes / NORMAL_DAILY_MINUTES
        )

        val overtimePay = (
            dailyWage.toDouble() *
                overtimeMinutes /
                NORMAL_DAILY_MINUTES *
                overtimeMultiplier
            ).toLong()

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
        overtimeMultiplier: Double
    ): SalaryBreakdown {

        val dailyResults = records.map {
            calculateDay(
                record = it,
                dailyWage = dailyWage,
                overtimeMultiplier = overtimeMultiplier
            )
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
