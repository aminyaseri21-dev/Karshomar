package com.aminyaseri21.karshomar.feature.salary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aminyaseri21.karshomar.core.data.repository.AdvanceRepository
import com.aminyaseri21.karshomar.core.database.AdvanceEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdvanceViewModel(
    private val repository: AdvanceRepository
) : ViewModel() {

    val advances = repository.getAllAdvances()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addAdvance(
        amount: Long,
        date: String,
        note: String = ""
    ) {
        if (amount <= 0 || date.isBlank()) return

        viewModelScope.launch {
            repository.addAdvance(
                AdvanceEntity(
                    amount = amount,
                    date = date,
                    note = note.trim()
                )
            )
        }
    }

    fun updateAdvance(
        id: Long,
        amount: Long,
        date: String,
        note: String = ""
    ) {
        if (id <= 0 || amount <= 0 || date.isBlank()) return

        viewModelScope.launch {
            repository.updateAdvance(
                AdvanceEntity(
                    id = id,
                    amount = amount,
                    date = date,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteAdvance(id: Long) {
        if (id <= 0) return

        viewModelScope.launch {
            repository.deleteAdvance(id)
        }
    }
}
