
package com.aminyaseri21.karshomar.feature.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.aminyaseri21.karshomar.core.data.SalarySettingsRepository

class SalarySettingsViewModelFactory(
    private val repository: SalarySettingsRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(
                SalarySettingsViewModel::class.java
            )
        ) {
            return SalarySettingsViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
