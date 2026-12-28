package com.aminyaseri21.karshomar.core.data.repository

import com.aminyaseri21.karshomar.core.database.AdvanceDao
import com.aminyaseri21.karshomar.core.database.AdvanceEntity
import kotlinx.coroutines.flow.Flow

class AdvanceRepository(
    private val advanceDao: AdvanceDao
) {

    fun getAllAdvances(): Flow<List<AdvanceEntity>> {
        return advanceDao.getAllAdvances()
    }

    fun getAdvancesBetween(
        startDate: String,
        endDate: String
    ): Flow<List<AdvanceEntity>> {
        return advanceDao.getAdvancesBetween(startDate, endDate)
    }

    fun getTotalAdvanceAmount(): Flow<Long> {
        return advanceDao.getTotalAdvanceAmount()
    }

    suspend fun getTotalAdvanceAmountUntil(endDate: String): Long {
        return advanceDao.getTotalAdvanceAmountUntil(endDate)
    }

    suspend fun addAdvance(advance: AdvanceEntity): Long {
        return advanceDao.insert(advance)
    }

    suspend fun updateAdvance(advance: AdvanceEntity) {
        advanceDao.update(advance)
    }

    suspend fun deleteAdvance(id: Long) {
        advanceDao.deleteById(id)
    }
}
