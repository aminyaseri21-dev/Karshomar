
package com.aminyaseri21.karshomar.core.domain

data class SalarySettings(
    val dailyWage: Long = 1_200_000L,
    val normalDailyMinutes: Int = 480,
    val overtimeMultiplier: Double = 1.0
) {
    init {
        require(dailyWage >= 0)
        require(normalDailyMinutes > 0)
        require(overtimeMultiplier == 1.0) {
            "Overtime must use the normal hourly rate"
        }
    }

    val hourlyWage: Long
        get() = dailyWage / 8
}
