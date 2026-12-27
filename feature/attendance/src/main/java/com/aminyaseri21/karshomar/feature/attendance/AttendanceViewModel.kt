
package com.aminyaseri21.karshomar.feature.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aminyaseri21.karshomar.core.data.AttendanceRepository
import com.aminyaseri21.karshomar.core.domain.AttendanceRecord
import com.aminyaseri21.karshomar.core.domain.AttendanceStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class AttendanceViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _records =
        MutableStateFlow<List<AttendanceRecord>>(emptyList())

    val records: StateFlow<List<AttendanceRecord>> =
        _records.asStateFlow()

    init {
        observeRecords()
    }

    private fun observeRecords() {
        viewModelScope.launch {
            repository.getAllRecords().collect { result ->
                _records.value = result
            }
        }
    }

    fun saveWorkDay(
        date: LocalDate,
        workedMinutes: Int
    ) {
        require(workedMinutes > 0)

        viewModelScope.launch {
            repository.saveRecord(
                AttendanceRecord(
                    date = date,
                    status = AttendanceStatus.WORKED,
                    workedMinutes = workedMinutes
                )
            )
        }
    }

    fun saveFullWorkDay(date: LocalDate) {
        saveWorkDay(
            date = date,
            workedMinutes = 480
        )
    }

    fun saveStatus(
        date: LocalDate,
        status: AttendanceStatus
    ) {
        viewModelScope.launch {
            repository.saveRecord(
                AttendanceRecord(
                    date = date,
                    status = status,
                    workedMinutes = 0
                )
            )
        }
    }

    fun deleteRecord(date: LocalDate) {
        viewModelScope.launch {
            repository.deleteRecord(date)
        }
    }

    fun getRecord(date: LocalDate): AttendanceRecord? {
        return _records.value.firstOrNull {
            it.date == date
        }
    }
}
