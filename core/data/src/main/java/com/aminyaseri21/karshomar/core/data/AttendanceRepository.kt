
package com.aminyaseri21.karshomar.core.data

import com.aminyaseri21.karshomar.core.database.AttendanceDao
import com.aminyaseri21.karshomar.core.database.AttendanceEntity
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class AttendanceRepository(
    private val attendanceDao: AttendanceDao
) {

    fun getAllRecords(): Flow<List<AttendanceRecord>> {
        return attendanceDao.getAllRecords().map { records ->
            records.map { it.toDomain() }
        }
    }

    suspend fun getRecordByDate(
        date: LocalDate
    ): AttendanceRecord? {
        return attendanceDao
            .getRecordByDate(date.toString())
            ?.toDomain()
    }

    fun getRecordsBetween(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<AttendanceRecord>> {
        return attendanceDao.getRecordsBetween(
            startDate = startDate.toString(),
            endDate = endDate.toString()
        ).map { records ->
            records.map { it.toDomain() }
        }
    }

    suspend fun saveRecord(record: AttendanceRecord) {
        attendanceDao.insertOrUpdate(
            AttendanceEntity(
                date = record.date.toString(),
                status = record.status.name,
                workedMinutes = record.workedMinutes
            )
        )
    }

    suspend fun deleteRecord(date: LocalDate) {
        attendanceDao.deleteByDate(date.toString())
    }

    suspend fun deleteAllRecords() {
        attendanceDao.deleteAll()
    }

    private fun AttendanceEntity.toDomain(): AttendanceRecord {
        return AttendanceRecord(
            date = LocalDate.parse(date),
            status = AttendanceStatus.valueOf(status),
            workedMinutes = workedMinutes
        )
    }
}
