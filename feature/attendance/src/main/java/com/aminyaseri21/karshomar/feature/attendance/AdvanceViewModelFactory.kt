package com.aminyaseri21.karshomar.feature.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.aminyaseri21.karshomar.core.data.AdvanceRepository

class AdvanceViewModelFactory(
    private val repository: AdvanceRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(AdvanceViewModel::class.java)) {
            return AdvanceViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
