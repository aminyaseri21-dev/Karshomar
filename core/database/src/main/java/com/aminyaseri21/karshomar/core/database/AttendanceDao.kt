
package com.aminyaseri21.karshomar.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Query(
        "SELECT * FROM attendance_records ORDER BY date DESC"
    )
    fun getAllRecords(): Flow<List<AttendanceEntity>>

    @Query(
        "SELECT * FROM attendance_records WHERE date = :date LIMIT 1"
    )
    suspend fun getRecordByDate(
        date: String
    ): AttendanceEntity?

    @Query(
        """
        SELECT * FROM attendance_records
        WHERE date >= :startDate AND date <= :endDate
        ORDER BY date ASC
        """
    )
    fun getRecordsBetween(
        startDate: String,
        endDate: String
    ): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(
        record: AttendanceEntity
    )

    @Query(
        "DELETE FROM attendance_records WHERE date = :date"
    )
    suspend fun deleteByDate(date: String)

    @Query("DELETE FROM attendance_records")
    suspend fun deleteAll()
}
