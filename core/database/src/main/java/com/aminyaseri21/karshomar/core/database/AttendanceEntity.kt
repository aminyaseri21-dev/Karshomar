
package com.aminyaseri21.karshomar.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_records")
data class AttendanceEntity(

    @PrimaryKey
    val date: String,

    val status: String,

    val workedMinutes: Int = 0
)
