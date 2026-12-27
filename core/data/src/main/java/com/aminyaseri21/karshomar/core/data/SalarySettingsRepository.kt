
package com.aminyaseri21.karshomar.core.data

import com.aminyaseri21.karshomar.core.database.SalarySettingsDao
import com.aminyaseri21.karshomar.core.database.SalarySettingsEntity
import com.aminyaseri21.karshomar.core.domain.SalarySettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SalarySettingsRepository(
    private val salarySettingsDao: SalarySettingsDao
) {

    fun getSettings(): Flow<SalarySettings> {
        return salarySettingsDao.getSettings().map { entity ->
            entity?.toDomain() ?: SalarySettings()
        }
    }

    suspend fun getSettingsOnce(): SalarySettings {
        return salarySettingsDao.getSettingsOnce()?.toDomain()
            ?: SalarySettings()
    }

    suspend fun saveSettings(settings: SalarySettings) {
        salarySettingsDao.saveSettings(
            SalarySettingsEntity(
                id = 1,
                dailyWage = settings.dailyWage,
                normalDailyMinutes = settings.normalDailyMinutes,
                overtimeMultiplier = settings.overtimeMultiplier
            )
        )
    }

    private fun SalarySettingsEntity.toDomain(): SalarySettings {
        return SalarySettings(
            dailyWage = dailyWage,
            normalDailyMinutes = normalDailyMinutes,
            overtimeMultiplier = overtimeMultiplier
        )
    }
}
