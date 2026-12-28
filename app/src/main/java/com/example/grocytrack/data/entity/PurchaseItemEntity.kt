package com.example.grocytrack.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "purchase_items",
    indices = [
        Index(value = ["date"]),
        Index(value = ["name"]),
        Index(value = ["category"]),
        Index(value = ["quality"])
    ]
)
data class PurchaseItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val name: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val price: Double,
    val quality: String,
    val notes: String? = null,
    val photoUri: String? = null,
    val createdAt: String,
    val updatedAt: String
)
