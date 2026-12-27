
package com.aminyaseri21.karshomar.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salary_settings")
data class SalarySettingsEntity(

    @PrimaryKey
    val id: Int = 1,

    val dailyWage: Long = 1_200_000L,

    val normalDailyMinutes: Int = 480,

    val overtimeMultiplier: Double = 1.4
)
