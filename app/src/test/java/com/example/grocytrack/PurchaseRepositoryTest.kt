package com.example.grocytrack

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.grocytrack.data.dao.PurchaseDao
import com.example.grocytrack.data.database.AppDatabase
import com.example.grocytrack.data.entity.PurchaseItemEntity
import com.example.grocytrack.data.repository.PurchaseRepository
import com.example.grocytrack.domain.model.ItemQuality
import com.example.grocytrack.domain.model.PurchaseCategory
import com.example.grocytrack.domain.model.PurchaseItem
import com.example.grocytrack.domain.model.PurchaseUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class PurchaseRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: PurchaseDao
    private lateinit var repository: PurchaseRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.purchaseDao()
        repository = PurchaseRepository(dao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun test1_addPurchase() = runBlocking {
        val item = PurchaseItem(
            date = "2026-11-26",
            name = "Tomatoes",
            category = PurchaseCategory.VEGETABLES.displayName,
            quantity = 2.0,
            unit = "kg",
            price = 60.0,
            quality = ItemQuality.EXCELLENT.displayName,
            notes = "Fresh from local market",
            photoUri = null,
            createdAt = "2026-11-26T10:00:00Z",
            updatedAt = "2026-11-26T10:00:00Z"
        )
        val id = repository.insertPurchase(item)
        assertTrue(id > 0)

        val retrieved = repository.getPurchaseById(id)
        assertNotNull(retrieved)
        assertEquals("Tomatoes", retrieved?.name)
        assertEquals(60.0, retrieved?.price ?: 0.0, 0.001)
        assertEquals(2.0, retrieved?.quantity ?: 0.0, 0.001)
        assertNull(retrieved?.photoUri)
    }

    @Test
    fun test2_updatePurchase() = runBlocking {
        val item = PurchaseItem(
            date = "2026-11-26",
            name = "Potatoes",
            category = PurchaseCategory.VEGETABLES.displayName,
            quantity = 3.0,
            unit = "kg",
            price = 90.0,
            quality = ItemQuality.GOOD.displayName,
            createdAt = "2026-11-26T10:00:00Z",
            updatedAt = "2026-11-26T10:00:00Z"
        )
        val id = repository.insertPurchase(item)
        val updatedItem = item.copy(id = id, price = 85.0, quantity = 3.5)
        repository.updatePurchase(updatedItem)

        val retrieved = repository.getPurchaseById(id)
        assertEquals(85.0, retrieved?.price ?: 0.0, 0.001)
        assertEquals(3.5, retrieved?.quantity ?: 0.0, 0.001)
    }

    @Test
    fun test3_deletePurchase() = runBlocking {
        val item = PurchaseItem(
            date = "2026-11-26",
            name = "Onions",
            category = PurchaseCategory.VEGETABLES.displayName,
            quantity = 2.0,
            unit = "kg",
            price = 80.0,
            quality = ItemQuality.AVERAGE.displayName,
            createdAt = "2026-11-26T10:00:00Z",
            updatedAt = "2026-11-26T10:00:00Z"
        )
        val id = repository.insertPurchase(item)
        assertNotNull(repository.getPurchaseById(id))

        repository.deletePurchase(id)
        val afterDelete = repository.getPurchaseById(id)
        assertNull(afterDelete)

        val allPurchases = repository.getAllPurchases().first()
        assertTrue(allPurchases.isEmpty())
    }

    @Test
    fun test4_fetchPurchasesByDate() = runBlocking {
        val date1 = "2026-11-26"
        val date2 = "2026-11-27"

        repository.insertPurchase(PurchaseItem(date = date1, name = "Apple", category = "Fruits", quantity = 1.0, unit = "kg", price = 120.0, quality = "Good", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = date1, name = "Milk", category = "Dairy Products", quantity = 1.0, unit = "L", price = 30.0, quality = "Excellent", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = date2, name = "Bread", category = "Groceries", quantity = 1.0, unit = "pkt", price = 40.0, quality = "Good", createdAt = "", updatedAt = ""))

        val date1Items = repository.getPurchasesByDate(date1).first()
        assertEquals(2, date1Items.size)

        val date2Items = repository.getPurchasesByDate(date2).first()
        assertEquals(1, date2Items.size)
        assertEquals("Bread", date2Items[0].name)
    }

    @Test
    fun test5_searchPurchases() = runBlocking {
        repository.insertPurchase(PurchaseItem(date = "2026-11-26", name = "Green Spinach", category = "Vegetables", quantity = 1.0, unit = "kg", price = 25.0, quality = "Good", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = "2026-11-26", name = "Red Apple", category = "Fruits", quantity = 2.0, unit = "kg", price = 200.0, quality = "Excellent", createdAt = "", updatedAt = ""))

        // Query by name
        val searchByName = repository.searchPurchases("Spinach", null, null, null, null, null, null).first()
        assertEquals(1, searchByName.size)
        assertEquals("Green Spinach", searchByName[0].name)

        // Query by category
        val searchByCategory = repository.searchPurchases(null, "Fruits", null, null, null, null, null).first()
        assertEquals(1, searchByCategory.size)
        assertEquals("Red Apple", searchByCategory[0].name)

        // Query by quality
        val searchByQuality = repository.searchPurchases(null, null, null, null, null, null, "Excellent").first()
        assertEquals(1, searchByQuality.size)
        assertEquals("Red Apple", searchByQuality[0].name)
    }

    @Test
    fun test6_copyPurchase() = runBlocking {
        val original = PurchaseItem(
            date = "2026-11-26",
            name = "Organic Bananas",
            category = "Fruits",
            quantity = 12.0,
            unit = "piece",
            price = 60.0,
            quality = "Good",
            notes = "Dozen bananas",
            photoUri = "file:///dummy/path.jpg",
            createdAt = "2026-11-26T10:00:00Z",
            updatedAt = "2026-11-26T10:00:00Z"
        )
        val originalId = repository.insertPurchase(original)

        // Copy to another date
        val targetDate = "2026-12-01"
        val copy = original.copy(
            id = 0,
            date = targetDate,
            createdAt = "2026-12-01T10:00:00Z",
            updatedAt = "2026-12-01T10:00:00Z"
        )
        val copyId = repository.insertPurchase(copy)

        assertTrue(copyId != originalId)
        val fetchedOriginal = repository.getPurchaseById(originalId)
        val fetchedCopy = repository.getPurchaseById(copyId)

        assertEquals("2026-11-26", fetchedOriginal?.date)
        assertEquals("2026-12-01", fetchedCopy?.date)
        assertEquals(fetchedOriginal?.name, fetchedCopy?.name)
        assertEquals(fetchedOriginal?.photoUri, fetchedCopy?.photoUri)
    }

    @Test
    fun test7_calculateDailySpending() = runBlocking {
        val date = "2026-11-26"
        repository.insertPurchase(PurchaseItem(date = date, name = "Tomatoes", category = "Vegetables", quantity = 2.0, unit = "kg", price = 60.0, quality = "Good", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = date, name = "Potatoes", category = "Vegetables", quantity = 3.0, unit = "kg", price = 90.0, quality = "Good", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = date, name = "Onions", category = "Vegetables", quantity = 2.0, unit = "kg", price = 80.0, quality = "Good", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = date, name = "Milk", category = "Dairy Products", quantity = 1.0, unit = "L", price = 30.0, quality = "Good", createdAt = "", updatedAt = ""))

        val totalSpending = repository.getDailySpendingTotal(date).first()
        assertEquals(260.0, totalSpending, 0.001)

        val count = repository.getDailyItemCount(date).first()
        assertEquals(4, count)
    }

    @Test
    fun test8_calculateMonthlySpending() = runBlocking {
        repository.insertPurchase(PurchaseItem(date = "2026-11-05", name = "A", category = "Groceries", quantity = 1.0, unit = "kg", price = 100.0, quality = "Good", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = "2026-11-15", name = "B", category = "Fruits", quantity = 1.0, unit = "kg", price = 150.0, quality = "Good", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = "2026-12-01", name = "C", category = "Dairy", quantity = 1.0, unit = "L", price = 50.0, quality = "Good", createdAt = "", updatedAt = ""))

        val novTotal = repository.getMonthlySpendingTotal("2026-11").first()
        assertEquals(250.0, novTotal, 0.001)

        val novCount = repository.getMonthlyItemCount("2026-11").first()
        assertEquals(2, novCount)
    }

    @Test
    fun test9_categoryWiseExpenses() = runBlocking {
        val month = "2026-11"
        repository.insertPurchase(PurchaseItem(date = "2026-11-01", name = "V1", category = "Vegetables", quantity = 1.0, unit = "kg", price = 40.0, quality = "Good", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = "2026-11-02", name = "V2", category = "Vegetables", quantity = 1.0, unit = "kg", price = 60.0, quality = "Good", createdAt = "", updatedAt = ""))
        repository.insertPurchase(PurchaseItem(date = "2026-11-03", name = "F1", category = "Fruits", quantity = 1.0, unit = "kg", price = 80.0, quality = "Good", createdAt = "", updatedAt = ""))

        val novPurchases = repository.getPurchasesByMonth(month).first()
        val vegTotal = novPurchases.filter { it.category == "Vegetables" }.sumOf { it.price }
        val fruitTotal = novPurchases.filter { it.category == "Fruits" }.sumOf { it.price }

        assertEquals(100.0, vegTotal, 0.001)
        assertEquals(80.0, fruitTotal, 0.001)
    }

    @Test
    fun test10_emptyDatabaseResults() = runBlocking {
        val emptyList = repository.getAllPurchases().first()
        assertTrue(emptyList.isEmpty())

        val dailyTotal = repository.getDailySpendingTotal("2026-11-26").first()
        assertEquals(0.0, dailyTotal, 0.001)

        val monthlyTotal = repository.getMonthlySpendingTotal("2026-11").first()
        assertEquals(0.0, monthlyTotal, 0.001)

        val nonExistentItem = repository.getPurchaseById(999L)
        assertNull(nonExistentItem)
    }

    @Test
    fun test11_zeroPricePurchase() = runBlocking {
        val freeItem = PurchaseItem(
            date = "2026-11-26",
            name = "Complimentary Coriander",
            category = "Vegetables",
            quantity = 1.0,
            unit = "piece",
            price = 0.0,
            quality = "Good",
            createdAt = "",
            updatedAt = ""
        )
        val id = repository.insertPurchase(freeItem)
        val retrieved = repository.getPurchaseById(id)
        assertNotNull(retrieved)
        assertEquals(0.0, retrieved?.price ?: -1.0, 0.001)
    }
}
