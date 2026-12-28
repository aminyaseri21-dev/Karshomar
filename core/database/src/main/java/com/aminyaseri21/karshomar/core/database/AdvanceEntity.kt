
package com.aminyaseri21.karshomar.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "advances")
data class AdvanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Long,
    val date: String,
    val note: String = ""
)
