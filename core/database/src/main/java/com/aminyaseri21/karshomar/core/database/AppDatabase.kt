
package com.aminyaseri21.karshomar.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AttendanceEntity::class,
        SalarySettingsEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun attendanceDao(): AttendanceDao

    abstract fun salarySettingsDao(): SalarySettingsDao
}
