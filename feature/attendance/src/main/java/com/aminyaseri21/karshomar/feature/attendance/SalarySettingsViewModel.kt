
package com.aminyaseri21.karshomar.feature.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aminyaseri21.karshomar.core.data.SalarySettingsRepository
import com.aminyaseri21.karshomar.core.domain.SalarySettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SalarySettingsViewModel(
    private val repository: SalarySettingsRepository
) : ViewModel() {

    private val _settings =
        MutableStateFlow(SalarySettings())

    val settings: StateFlow<SalarySettings> =
        _settings.asStateFlow()

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            repository.getSettings().collect { result ->
                _settings.value = result
            }
        }
    }

    fun saveSettings(settings: SalarySettings) {
        viewModelScope.launch {
            repository.saveSettings(settings)
        }
    }
}
