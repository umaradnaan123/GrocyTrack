package com.example.grocytrack.viewmodel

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
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class CalendarUiState(
    val selectedDate: String = DateUtils.todayString(),
    val currentMonth: YearMonth = YearMonth.now(),
    val datesWithPurchases: Set<String> = emptySet(),
    val selectedDatePurchases: List<PurchaseItem> = emptyList(),
    val selectedDateTotal: Double = 0.0,
    val selectedDateItemCount: Int = 0,
    val monthlyTotal: Double = 0.0,
    val recentPurchases: List<PurchaseItem> = emptyList(),
    val currency: String = "₹"
)

private data class MonthData(
    val datesWithPurchases: List<String>,
    val monthlyTotal: Double
)

private data class SelectedDateData(
    val datePurchases: List<PurchaseItem>,
    val recentPurchases: List<PurchaseItem>
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: PurchaseRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(DateUtils.todayString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    private val currencyFlow = settingsRepository.currencyFlow

    private val monthDataFlow = _currentMonth.flatMapLatest { month ->
        val prefix = DateUtils.getMonthPrefix(month)
        combine(
            repository.getDatesWithPurchasesInMonth(prefix),
            repository.getMonthlySpendingTotal(prefix)
        ) { dates, total ->
            MonthData(dates, total)
        }
    }

    private val selectedDatePurchasesFlow = _selectedDate.flatMapLatest { date ->
        combine(
            repository.getPurchasesByDate(date),
            repository.getRecentPurchases(5)
        ) { dateItems, recent ->
            SelectedDateData(dateItems, recent)
        }
    }

    val uiState: StateFlow<CalendarUiState> = combine(
        _selectedDate,
        _currentMonth,
        monthDataFlow,
        selectedDatePurchasesFlow,
        currencyFlow
    ) { selectedDate, currentMonth, monthData, dateData, currency ->
        val dateTotal = dateData.datePurchases.sumOf { it.price }
        val dateCount = dateData.datePurchases.size
        CalendarUiState(
            selectedDate = selectedDate,
            currentMonth = currentMonth,
            datesWithPurchases = monthData.datesWithPurchases.toSet(),
            selectedDatePurchases = dateData.datePurchases,
            selectedDateTotal = dateTotal,
            selectedDateItemCount = dateCount,
            monthlyTotal = monthData.monthlyTotal,
            recentPurchases = dateData.recentPurchases,
            currency = currency
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState()
    )

    fun onDateSelected(date: String) {
        _selectedDate.value = date
        try {
            val parsedDate = LocalDate.parse(date)
            val monthOfDate = YearMonth.of(parsedDate.year, parsedDate.month)
            if (monthOfDate != _currentMonth.value) {
                _currentMonth.value = monthOfDate
            }
        } catch (_: Exception) {}
    }

    fun onPreviousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    fun onNextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun deletePurchase(id: Long) {
        viewModelScope.launch {
            repository.deletePurchase(id)
        }
    }
}
