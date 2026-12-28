package com.aminyaseri21.karshomar.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AdvanceDao {

    @Query("SELECT * FROM advances ORDER BY date DESC, id DESC")
    fun getAllAdvances(): Flow<List<AdvanceEntity>>

    @Query(
        """
        SELECT * FROM advances
        WHERE date >= :startDate AND date <= :endDate
        ORDER BY date ASC, id ASC
        """
    )
    fun getAdvancesBetween(
        startDate: String,
        endDate: String
    ): Flow<List<AdvanceEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM advances")
    fun getTotalAdvanceAmount(): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0) FROM advances
        WHERE date <= :endDate
        """
    )
    suspend fun getTotalAdvanceAmountUntil(endDate: String): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(advance: AdvanceEntity): Long

    @Update
    suspend fun update(advance: AdvanceEntity)

    @Query("DELETE FROM advances WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM advances")
    suspend fun deleteAll()
}
