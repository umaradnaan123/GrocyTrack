package com.example.grocytrack.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grocytrack.data.repository.PurchaseRepository
import com.example.grocytrack.data.repository.SettingsRepository
import com.example.grocytrack.domain.model.ItemQuality
import com.example.grocytrack.domain.model.PurchaseCategory
import com.example.grocytrack.domain.model.PurchaseItem
import com.example.grocytrack.domain.model.PurchaseUnit
import com.example.grocytrack.utils.DateUtils
import com.example.grocytrack.utils.FileUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddEditUiState(
    val itemId: Long = 0,
    val date: String = DateUtils.todayString(),
    val name: String = "",
    val category: String = PurchaseCategory.VEGETABLES.displayName,
    val quantity: String = "1",
    val unit: String = "kg",
    val price: String = "",
    val quality: String = ItemQuality.GOOD.displayName,
    val notes: String = "",
    val photoUri: String? = null,
    val nameError: String? = null,
    val quantityError: String? = null,
    val priceError: String? = null,
    val isSaving: Boolean = false,
    val currency: String = "₹",
    val nameSuggestions: List<String> = emptyList()
)

sealed interface AddEditEvent {
    object SaveSuccess : AddEditEvent
    data class ShowToast(val message: String) : AddEditEvent
}

@HiltViewModel
class AddEditViewModel @Inject constructor(
    private val repository: PurchaseRepository,
    private val settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val editItemId: Long = savedStateHandle.get<Long>("itemId") ?: 0L
    private val passedDate: String? = savedStateHandle.get<String>("date")

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AddEditEvent>()
    val events: SharedFlow<AddEditEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val currency = settingsRepository.currencyFlow.first()
            val defaultUnit = settingsRepository.defaultUnitFlow.first()

            if (editItemId > 0L) {
                val item = repository.getPurchaseById(editItemId)
                if (item != null) {
                    _uiState.value = _uiState.value.copy(
                        itemId = item.id,
                        date = item.date,
                        name = item.name,
                        category = item.category,
                        quantity = if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString(),
                        unit = item.unit,
                        price = if (item.price % 1.0 == 0.0) item.price.toInt().toString() else item.price.toString(),
                        quality = item.quality,
                        notes = item.notes ?: "",
                        photoUri = item.photoUri,
                        currency = currency
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    date = passedDate ?: DateUtils.todayString(),
                    unit = defaultUnit,
                    currency = currency
                )
            }
        }

        viewModelScope.launch {
            repository.getAllUniqueNames().collect { names ->
                _uiState.value = _uiState.value.copy(nameSuggestions = names)
            }
        }
    }

    fun onNameChange(newName: String) {
        _uiState.value = _uiState.value.copy(
            name = newName,
            nameError = if (newName.trim().isEmpty()) "Item name is required" else null
        )
    }

    fun onCategoryChange(newCategory: String) {
        _uiState.value = _uiState.value.copy(category = newCategory)
    }

    fun onQuantityChange(newQuantity: String) {
        val error = when {
            newQuantity.trim().isEmpty() -> "Quantity is required"
            newQuantity.toDoubleOrNull() == null -> "Enter a valid number"
            (newQuantity.toDoubleOrNull() ?: 0.0) <= 0.0 -> "Quantity must be greater than 0"
            else -> null
        }
        _uiState.value = _uiState.value.copy(quantity = newQuantity, quantityError = error)
    }

    fun onUnitChange(newUnit: String) {
        _uiState.value = _uiState.value.copy(unit = newUnit)
    }

    fun onPriceChange(newPrice: String) {
        val error = when {
            newPrice.trim().isEmpty() -> null // Price can be empty during typing
            newPrice.toDoubleOrNull() == null -> "Enter a valid price"
            (newPrice.toDoubleOrNull() ?: 0.0) < 0.0 -> "Price cannot be negative"
            else -> null
        }
        _uiState.value = _uiState.value.copy(price = newPrice, priceError = error)
    }

    fun onQualityChange(newQuality: String) {
        _uiState.value = _uiState.value.copy(quality = newQuality)
    }

    fun onNotesChange(newNotes: String) {
        _uiState.value = _uiState.value.copy(notes = newNotes)
    }

    fun onDateChange(newDate: String) {
        _uiState.value = _uiState.value.copy(date = newDate)
    }

    fun onPhotoSelected(context: Context, uri: Uri) {
        viewModelScope.launch {
            val savedPath = FileUtils.saveImageToInternalStorage(context, uri)
            if (savedPath != null) {
                // If there was an old photo that wasn't previously persisted in DB, cleanup
                _uiState.value = _uiState.value.copy(photoUri = savedPath)
            } else {
                _events.emit(AddEditEvent.ShowToast("Failed to process photo"))
            }
        }
    }

    fun onRemovePhoto() {
        _uiState.value = _uiState.value.copy(photoUri = null)
    }

    fun savePurchase() {
        val state = _uiState.value
        val name = state.name.trim()
        val quantity = state.quantity.toDoubleOrNull()
        val price = if (state.price.isBlank()) 0.0 else state.price.toDoubleOrNull()

        var hasError = false
        var nameErr: String? = null
        var qtyErr: String? = null
        var priceErr: String? = null

        if (name.isEmpty()) {
            nameErr = "Item name is required"
            hasError = true
        }

        if (quantity == null || quantity <= 0.0) {
            qtyErr = "Enter a valid quantity > 0"
            hasError = true
        }

        if (price == null || price < 0.0) {
            priceErr = "Price cannot be negative"
            hasError = true
        }

        if (hasError) {
            _uiState.value = state.copy(
                nameError = nameErr,
                quantityError = qtyErr,
                priceError = priceErr
            )
            return
        }

        if (state.isSaving) return // prevent duplicate saves

        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            try {
                val now = DateUtils.currentTimestamp()
                val purchase = PurchaseItem(
                    id = state.itemId,
                    date = state.date,
                    name = name,
                    category = state.category,
                    quantity = quantity!!,
                    unit = state.unit,
                    price = price!!,
                    quality = state.quality,
                    notes = state.notes.trim().ifEmpty { null },
                    photoUri = state.photoUri,
                    createdAt = now,
                    updatedAt = now
                )

                if (state.itemId > 0L) {
                    repository.updatePurchase(purchase)
                } else {
                    repository.insertPurchase(purchase)
                }
                _events.emit(AddEditEvent.SaveSuccess)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isSaving = false)
                _events.emit(AddEditEvent.ShowToast("Failed to save purchase: ${e.message}"))
            }
        }
    }
}
