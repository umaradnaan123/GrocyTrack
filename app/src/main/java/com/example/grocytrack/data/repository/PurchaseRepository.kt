package com.example.grocytrack.data.repository

import com.example.grocytrack.data.dao.PurchaseDao
import com.example.grocytrack.data.entity.PurchaseItemEntity
import com.example.grocytrack.domain.model.PurchaseItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PurchaseRepository @Inject constructor(
    private val purchaseDao: PurchaseDao
) {

    private fun PurchaseItemEntity.toDomain(): PurchaseItem = PurchaseItem(
        id = id,
        date = date,
        name = name,
        category = category,
        quantity = quantity,
        unit = unit,
        price = price,
        quality = quality,
        notes = notes,
        photoUri = photoUri,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun PurchaseItem.toEntity(): PurchaseItemEntity = PurchaseItemEntity(
        id = id,
        date = date,
        name = name,
        category = category,
        quantity = quantity,
        unit = unit,
        price = price,
        quality = quality,
        notes = notes,
        photoUri = photoUri,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    suspend fun insertPurchase(item: PurchaseItem): Long = withContext(Dispatchers.IO) {
        purchaseDao.insertPurchase(item.toEntity())
    }

    suspend fun updatePurchase(item: PurchaseItem) = withContext(Dispatchers.IO) {
        purchaseDao.updatePurchase(item.toEntity())
    }

    suspend fun deletePurchase(id: Long) = withContext(Dispatchers.IO) {
        purchaseDao.deletePurchaseById(id)
    }

    suspend fun getPurchaseById(id: Long): PurchaseItem? = withContext(Dispatchers.IO) {
        purchaseDao.getPurchaseById(id)?.toDomain()
    }

    fun getPurchaseByIdFlow(id: Long): Flow<PurchaseItem?> {
        return purchaseDao.getPurchaseByIdFlow(id).map { it?.toDomain() }
    }

    fun getAllPurchases(): Flow<List<PurchaseItem>> {
        return purchaseDao.getAllPurchases().map { list -> list.map { it.toDomain() } }
    }

    fun getPurchasesByDate(date: String): Flow<List<PurchaseItem>> {
        return purchaseDao.getPurchasesByDate(date).map { list -> list.map { it.toDomain() } }
    }

    fun getPurchasesByMonth(monthPrefix: String): Flow<List<PurchaseItem>> {
        return purchaseDao.getPurchasesByMonth(monthPrefix).map { list -> list.map { it.toDomain() } }
    }

    fun getDatesWithPurchasesInMonth(monthPrefix: String): Flow<List<String>> {
        return purchaseDao.getDatesWithPurchasesInMonth(monthPrefix)
    }

    fun getNameSuggestions(query: String): Flow<List<String>> {
        return purchaseDao.getNameSuggestions(query)
    }

    fun getAllUniqueNames(): Flow<List<String>> {
        return purchaseDao.getAllUniqueNames()
    }

    fun searchPurchases(
        nameQuery: String?,
        category: String?,
        startDate: String?,
        endDate: String?,
        minPrice: Double?,
        maxPrice: Double?,
        quality: String?
    ): Flow<List<PurchaseItem>> {
        return purchaseDao.searchPurchases(
            nameQuery = nameQuery?.takeIf { it.isNotBlank() },
            category = category?.takeIf { it.isNotBlank() },
            startDate = startDate?.takeIf { it.isNotBlank() },
            endDate = endDate?.takeIf { it.isNotBlank() },
            minPrice = minPrice,
            maxPrice = maxPrice,
            quality = quality?.takeIf { it.isNotBlank() }
        ).map { list -> list.map { it.toDomain() } }
    }

    fun getDailySpendingTotal(date: String): Flow<Double> {
        return purchaseDao.getDailySpendingTotal(date).map { it ?: 0.0 }
    }

    fun getMonthlySpendingTotal(monthPrefix: String): Flow<Double> {
        return purchaseDao.getMonthlySpendingTotal(monthPrefix).map { it ?: 0.0 }
    }

    fun getDailyItemCount(date: String): Flow<Int> {
        return purchaseDao.getDailyItemCount(date)
    }

    fun getMonthlyItemCount(monthPrefix: String): Flow<Int> {
        return purchaseDao.getMonthlyItemCount(monthPrefix)
    }

    fun getRecentPurchases(limit: Int = 10): Flow<List<PurchaseItem>> {
        return purchaseDao.getRecentPurchases(limit).map { list -> list.map { it.toDomain() } }
    }

    suspend fun clearAllPurchases() = withContext(Dispatchers.IO) {
        purchaseDao.clearAllPurchases()
    }
}
