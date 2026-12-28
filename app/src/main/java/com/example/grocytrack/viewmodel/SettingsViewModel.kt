package com.example.grocytrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grocytrack.data.repository.PurchaseRepository
import com.example.grocytrack.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val currency: String = "₹",
    val defaultUnit: String = "kg",
    val theme: String = "System",
    val appVersion: String = "1.0.0"
)

sealed interface SettingsEvent {
    data class ShowToast(val message: String) : SettingsEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val purchaseRepository: PurchaseRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<SettingsEvent>()
    val events: SharedFlow<SettingsEvent> = _events.asSharedFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.currencyFlow,
        settingsRepository.defaultUnitFlow,
        settingsRepository.themeFlow
    ) { currency, defaultUnit, theme ->
        SettingsUiState(
            currency = currency,
            defaultUnit = defaultUnit,
            theme = theme,
            appVersion = "1.0.0"
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun updateCurrency(currency: String) {
        viewModelScope.launch {
            settingsRepository.setCurrency(currency)
        }
    }

    fun updateDefaultUnit(unit: String) {
        viewModelScope.launch {
            settingsRepository.setDefaultUnit(unit)
        }
    }

    fun updateTheme(theme: String) {
        viewModelScope.launch {
            settingsRepository.setTheme(theme)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            settingsRepository.clearSearchHistory()
            _events.emit(SettingsEvent.ShowToast("Search history cleared"))
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            purchaseRepository.clearAllPurchases()
            settingsRepository.clearSearchHistory()
            _events.emit(SettingsEvent.ShowToast("All local purchase data cleared"))
        }
    }
}
