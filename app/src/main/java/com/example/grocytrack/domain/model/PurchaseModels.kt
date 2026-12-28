package com.example.grocytrack.domain.model

enum class PurchaseCategory(val displayName: String) {
    VEGETABLES("Vegetables"),
    FRUITS("Fruits"),
    GROCERIES("Groceries"),
    DAIRY("Dairy Products"),
    HOUSEHOLD("Household Items"),
    OTHER("Other");

    companion object {
        fun fromDisplayName(name: String?): PurchaseCategory {
            return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: OTHER
        }
    }
}

enum class PurchaseUnit(val displayName: String, val shortName: String) {
    KILOGRAM("Kilogram", "kg"),
    GRAM("Gram", "g"),
    LITRE("Litre", "L"),
    MILLILITRE("Millilitre", "ml"),
    PIECE("Piece", "pc"),
    PACKET("Packet", "pkt"),
    DOZEN("Dozen", "dz");

    companion object {
        fun fromString(unit: String?): PurchaseUnit {
            return entries.find { 
                it.displayName.equals(unit, ignoreCase = true) || it.shortName.equals(unit, ignoreCase = true) 
            } ?: KILOGRAM
        }
    }
}

enum class ItemQuality(val displayName: String, val stars: Int) {
    POOR("Poor", 1),
    AVERAGE("Average", 2),
    GOOD("Good", 3),
    EXCELLENT("Excellent", 4);

    companion object {
        fun fromDisplayName(name: String?): ItemQuality {
            return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: GOOD
        }
    }
}

data class PurchaseItem(
    val id: Long = 0,
    val date: String,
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
