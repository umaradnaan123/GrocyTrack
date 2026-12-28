package com.example.grocytrack.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.grocytrack.data.dao.PurchaseDao
import com.example.grocytrack.data.entity.PurchaseItemEntity

@Database(
    entities = [PurchaseItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun purchaseDao(): PurchaseDao
}
