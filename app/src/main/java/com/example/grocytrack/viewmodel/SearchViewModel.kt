package com.example.grocytrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grocytrack.data.repository.PurchaseRepository
import com.example.grocytrack.data.repository.SettingsRepository
import com.example.grocytrack.domain.model.PurchaseItem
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

data class SearchFilter(
    val query: String = "",
    val category: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val quality: String? = null
)

data class SearchUiState(
    val filter: SearchFilter = SearchFilter(),
    val results: List<PurchaseItem> = emptyList(),
    val totalCount: Int = 0,
    val totalAmount: Double = 0.0,
    val searchHistory: List<String> = emptyList(),
    val currency: String = "₹",
    val isFilterSheetVisible: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: PurchaseRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(SearchFilter())
    val filter: StateFlow<SearchFilter> = _filter.asStateFlow()

    private val _isFilterSheetVisible = MutableStateFlow(false)
    val isFilterSheetVisible: StateFlow<Boolean> = _isFilterSheetVisible.asStateFlow()

    private val searchResultsFlow = _filter.flatMapLatest { f ->
        repository.searchPurchases(
            nameQuery = f.query,
            category = f.category,
            startDate = f.startDate,
            endDate = f.endDate,
            minPrice = f.minPrice,
            maxPrice = f.maxPrice,
            quality = f.quality
        )
    }

    val uiState: StateFlow<SearchUiState> = combine(
        _filter,
        searchResultsFlow,
        settingsRepository.searchHistoryFlow,
        settingsRepository.currencyFlow,
        _isFilterSheetVisible
    ) { filter, results, history, currency, isSheetVisible ->
        SearchUiState(
            filter = filter,
            results = results,
            totalCount = results.size,
            totalAmount = results.sumOf { it.price },
            searchHistory = history,
            currency = currency,
            isFilterSheetVisible = isSheetVisible
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState()
    )

    fun onQueryChange(newQuery: String) {
        _filter.value = _filter.value.copy(query = newQuery)
    }

    fun submitSearch() {
        val query = _filter.value.query.trim()
        if (query.isNotEmpty()) {
            viewModelScope.launch {
                settingsRepository.addSearchHistory(query)
            }
        }
    }

    fun selectHistoryItem(query: String) {
        _filter.value = _filter.value.copy(query = query)
        submitSearch()
    }

    fun setCategoryFilter(category: String?) {
        _filter.value = _filter.value.copy(category = category)
    }

    fun setDateRangeFilter(startDate: String?, endDate: String?) {
        _filter.value = _filter.value.copy(startDate = startDate, endDate = endDate)
    }

    fun setPriceRangeFilter(minPrice: Double?, maxPrice: Double?) {
        _filter.value = _filter.value.copy(minPrice = minPrice, maxPrice = maxPrice)
    }

    fun setQualityFilter(quality: String?) {
        _filter.value = _filter.value.copy(quality = quality)
    }

    fun clearAllFilters() {
        _filter.value = SearchFilter(query = _filter.value.query)
    }

    fun toggleFilterSheet(show: Boolean) {
        _isFilterSheetVisible.value = show
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            settingsRepository.clearSearchHistory()
        }
    }

    fun deletePurchase(id: Long) {
        viewModelScope.launch {
            repository.deletePurchase(id)
        }
    }
}
