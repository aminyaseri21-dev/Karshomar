
package com.aminyaseri21.karshomar.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SalarySettingsDao {

    @Query("SELECT * FROM salary_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<SalarySettingsEntity?>

    @Query("SELECT * FROM salary_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): SalarySettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: SalarySettingsEntity)
}
