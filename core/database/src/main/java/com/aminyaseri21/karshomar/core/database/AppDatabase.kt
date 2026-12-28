package com.aminyaseri21.karshomar.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AttendanceEntity::class,
        SalarySettingsEntity::class,
        AdvanceEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun attendanceDao(): AttendanceDao

    abstract fun salarySettingsDao(): SalarySettingsDao

    abstract fun advanceDao(): AdvanceDao
}
