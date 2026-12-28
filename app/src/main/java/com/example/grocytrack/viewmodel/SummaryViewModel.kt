package com.example.grocytrack.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grocytrack.data.repository.PurchaseRepository
import com.example.grocytrack.data.repository.SettingsRepository
import com.example.grocytrack.domain.model.PurchaseItem
import com.example.grocytrack.utils.CsvExporter
import com.example.grocytrack.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

data class CategoryExpense(
    val category: String,
    val totalAmount: Double,
    val itemCount: Int,
    val percentage: Float
)

data class DayExpense(
    val day: Int,
    val date: String,
    val amount: Double
)

data class FrequentItem(
    val name: String,
    val count: Int,
    val totalSpent: Double
)

data class SummaryUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val totalSpending: Double = 0.0,
    val totalItemsPurchased: Int = 0,
    val averageDailySpending: Double = 0.0,
    val highestSpendingDay: DayExpense? = null,
    val lowestSpendingDay: DayExpense? = null,
    val categoryExpenses: List<CategoryExpense> = emptyList(),
    val dailyExpenses: List<DayExpense> = emptyList(),
    val mostFrequentItems: List<FrequentItem> = emptyList(),
    val purchases: List<PurchaseItem> = emptyList(),
    val currency: String = "₹",
    val isExporting: Boolean = false
)

sealed interface SummaryEvent {
    data class ShowToast(val message: String) : SummaryEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val repository: PurchaseRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    private val _events = MutableSharedFlow<SummaryEvent>()
    val events: SharedFlow<SummaryEvent> = _events.asSharedFlow()

    private val purchasesFlow = _currentMonth.flatMapLatest { month ->
        repository.getPurchasesByMonth(DateUtils.getMonthPrefix(month))
    }

    val uiState: StateFlow<SummaryUiState> = combine(
        _currentMonth,
        purchasesFlow,
        settingsRepository.currencyFlow
    ) { month, purchases, currency ->
        calculateSummary(month, purchases, currency)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SummaryUiState()
    )

    fun onPreviousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    fun onNextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun setMonth(yearMonth: YearMonth) {
        _currentMonth.value = yearMonth
    }

    private fun calculateSummary(
        month: YearMonth,
        purchases: List<PurchaseItem>,
        currency: String
    ): SummaryUiState {
        val totalSpending = purchases.sumOf { it.price }
        val totalItems = purchases.size
        val daysInMonth = month.lengthOfMonth()
        val averageDailySpending = if (daysInMonth > 0) totalSpending / daysInMonth else 0.0

        // Daily expenses map for all days of this month
        val dailyGroups = purchases.groupBy { it.date }
        val dailyExpenses = (1..daysInMonth).map { day ->
            val dateStr = String.format("%04d-%02d-%02d", month.year, month.monthValue, day)
            val dayItems = dailyGroups[dateStr] ?: emptyList()
            DayExpense(
                day = day,
                date = dateStr,
                amount = dayItems.sumOf { it.price }
            )
        }

        val daysWithSpending = dailyExpenses.filter { it.amount > 0 }
        val highestDay = daysWithSpending.maxByOrNull { it.amount }
        val lowestDay = daysWithSpending.minByOrNull { it.amount }

        // Category breakdown
        val categoryGroups = purchases.groupBy { it.category }
        val categoryExpenses = categoryGroups.map { (cat, items) ->
            val amount = items.sumOf { it.price }
            CategoryExpense(
                category = cat,
                totalAmount = amount,
                itemCount = items.size,
                percentage = if (totalSpending > 0) (amount / totalSpending * 100).toFloat() else 0f
            )
        }.sortedByDescending { it.totalAmount }

        // Most frequent items
        val itemGroups = purchases.groupBy { it.name.trim().lowercase() }
        val mostFrequent = itemGroups.map { (_, items) ->
            FrequentItem(
                name = items.first().name,
                count = items.size,
                totalSpent = items.sumOf { it.price }
            )
        }.sortedByDescending { it.count }.take(5)

        return SummaryUiState(
            currentMonth = month,
            totalSpending = totalSpending,
            totalItemsPurchased = totalItems,
            averageDailySpending = averageDailySpending,
            highestSpendingDay = highestDay,
            lowestSpendingDay = lowestDay,
            categoryExpenses = categoryExpenses,
            dailyExpenses = dailyExpenses,
            mostFrequentItems = mostFrequent,
            purchases = purchases,
            currency = currency
        )
    }

    fun exportToCsv(context: Context) {
        val state = uiState.value
        if (state.purchases.isEmpty()) {
            viewModelScope.launch {
                _events.emit(SummaryEvent.ShowToast("No purchases found for ${DateUtils.formatMonthYear(state.currentMonth)} to export"))
            }
            return
        }

        viewModelScope.launch {
            try {
                val monthLabel = DateUtils.formatMonthYear(state.currentMonth)
                val csvFile = CsvExporter.exportPurchasesToCsv(
                    context = context,
                    monthLabel = monthLabel,
                    purchases = state.purchases
                )
                CsvExporter.shareCsvFile(context, csvFile, "Grocery Log - $monthLabel")
            } catch (e: Exception) {
                _events.emit(SummaryEvent.ShowToast("Failed to export: ${e.message}"))
            }
        }
    }
}
