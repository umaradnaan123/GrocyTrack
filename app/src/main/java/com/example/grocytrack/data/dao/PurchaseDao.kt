package com.example.grocytrack.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.grocytrack.data.entity.PurchaseItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(item: PurchaseItemEntity): Long

    @Update
    suspend fun updatePurchase(item: PurchaseItemEntity)

    @Delete
    suspend fun deletePurchase(item: PurchaseItemEntity)

    @Query("DELETE FROM purchase_items WHERE id = :id")
    suspend fun deletePurchaseById(id: Long)

    @Query("SELECT * FROM purchase_items WHERE id = :id")
    suspend fun getPurchaseById(id: Long): PurchaseItemEntity?

    @Query("SELECT * FROM purchase_items WHERE id = :id")
    fun getPurchaseByIdFlow(id: Long): Flow<PurchaseItemEntity?>

    @Query("SELECT * FROM purchase_items ORDER BY date DESC, id DESC")
    fun getAllPurchases(): Flow<List<PurchaseItemEntity>>

    @Query("SELECT * FROM purchase_items WHERE date = :date ORDER BY id DESC")
    fun getPurchasesByDate(date: String): Flow<List<PurchaseItemEntity>>

    @Query("SELECT * FROM purchase_items WHERE date LIKE :monthPrefix || '%' ORDER BY date ASC, id ASC")
    fun getPurchasesByMonth(monthPrefix: String): Flow<List<PurchaseItemEntity>>

    @Query("SELECT DISTINCT date FROM purchase_items WHERE date LIKE :monthPrefix || '%'")
    fun getDatesWithPurchasesInMonth(monthPrefix: String): Flow<List<String>>

    @Query("SELECT DISTINCT name FROM purchase_items WHERE name LIKE :query || '%' ORDER BY name ASC LIMIT 10")
    fun getNameSuggestions(query: String): Flow<List<String>>

    @Query("SELECT DISTINCT name FROM purchase_items ORDER BY name ASC")
    fun getAllUniqueNames(): Flow<List<String>>

    @Query("""
        SELECT * FROM purchase_items 
        WHERE (:nameQuery IS NULL OR name LIKE '%' || :nameQuery || '%')
        AND (:category IS NULL OR category = :category)
        AND (:startDate IS NULL OR date >= :startDate)
        AND (:endDate IS NULL OR date <= :endDate)
        AND (:minPrice IS NULL OR price >= :minPrice)
        AND (:maxPrice IS NULL OR price <= :maxPrice)
        AND (:quality IS NULL OR quality = :quality)
        ORDER BY date DESC, id DESC
    """)
    fun searchPurchases(
        nameQuery: String?,
        category: String?,
        startDate: String?,
        endDate: String?,
        minPrice: Double?,
        maxPrice: Double?,
        quality: String?
    ): Flow<List<PurchaseItemEntity>>

    @Query("SELECT SUM(price) FROM purchase_items WHERE date = :date")
    fun getDailySpendingTotal(date: String): Flow<Double?>

    @Query("SELECT SUM(price) FROM purchase_items WHERE date LIKE :monthPrefix || '%'")
    fun getMonthlySpendingTotal(monthPrefix: String): Flow<Double?>

    @Query("SELECT COUNT(*) FROM purchase_items WHERE date = :date")
    fun getDailyItemCount(date: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM purchase_items WHERE date LIKE :monthPrefix || '%'")
    fun getMonthlyItemCount(monthPrefix: String): Flow<Int>

    @Query("SELECT * FROM purchase_items ORDER BY date DESC, id DESC LIMIT :limit")
    fun getRecentPurchases(limit: Int): Flow<List<PurchaseItemEntity>>

    @Query("DELETE FROM purchase_items")
    suspend fun clearAllPurchases()
}
