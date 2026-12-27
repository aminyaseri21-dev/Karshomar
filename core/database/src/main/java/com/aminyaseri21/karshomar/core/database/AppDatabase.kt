
package com.aminyaseri21.karshomar.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AttendanceEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun attendanceDao(): AttendanceDao
}
