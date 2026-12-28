package com.example.grocytrack.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grocytrack.data.repository.PurchaseRepository
import com.example.grocytrack.data.repository.SettingsRepository
import com.example.grocytrack.domain.model.PurchaseItem
import com.example.grocytrack.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DailyUiState(
    val date: String,
    val formattedDate: String,
    val purchases: List<PurchaseItem> = emptyList(),
    val totalSpending: Double = 0.0,
    val itemCount: Int = 0,
    val currency: String = "₹",
    val isLoading: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DailyViewModel @Inject constructor(
    private val repository: PurchaseRepository,
    private val settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val initialDate: String = savedStateHandle.get<String>("date") ?: DateUtils.todayString()
    private val _currentDate = MutableStateFlow(initialDate)
    val currentDate: StateFlow<String> = _currentDate.asStateFlow()

    private val purchasesFlow = _currentDate.flatMapLatest { date ->
        repository.getPurchasesByDate(date)
    }

    val uiState: StateFlow<DailyUiState> = combine(
        _currentDate,
        purchasesFlow,
        settingsRepository.currencyFlow
    ) { date, purchases, currency ->
        DailyUiState(
            date = date,
            formattedDate = DateUtils.formatForDisplay(date),
            purchases = purchases,
            totalSpending = purchases.sumOf { it.price },
            itemCount = purchases.size,
            currency = currency
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailyUiState(
            date = initialDate,
            formattedDate = DateUtils.formatForDisplay(initialDate)
        )
    )

    fun setDate(date: String) {
        _currentDate.value = date
    }

    fun deletePurchase(id: Long) {
        viewModelScope.launch {
            repository.deletePurchase(id)
        }
    }

    fun copyPurchase(item: PurchaseItem, targetDate: String) {
        viewModelScope.launch {
            val copiedItem = item.copy(
                id = 0,
                date = targetDate,
                createdAt = DateUtils.currentTimestamp(),
                updatedAt = DateUtils.currentTimestamp()
            )
            repository.insertPurchase(copiedItem)
        }
    }
}
