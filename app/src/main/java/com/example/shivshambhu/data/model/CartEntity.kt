package com.example.shivshambhu.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.shivshambhu.utils.DiscountUtils

@Entity(tableName = "cart_table")
data class CartEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo("image") val image: String,
    @ColumnInfo("price") val price: Double, // This is the discounted price
    @ColumnInfo("title") val title: String,
    @ColumnInfo("category") val category: String,
    @ColumnInfo("quantity") val quantity: Int
) {
    // Calculate original price from discounted price
    val originalPrice: Double
        get() {
            val discountPercentage = DiscountUtils.getDiscountPercentage(category)
            return price / (1 - discountPercentage / 100.0)
        }
    
    val discountAmount: Double
        get() = originalPrice - price
}