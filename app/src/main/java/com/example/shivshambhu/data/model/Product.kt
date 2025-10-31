package com.example.shivshambhu.data.model

import com.example.shivshambhu.utils.DiscountUtils
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Product(
    val category: String,
    val description: String,
    val id: Int,
    val image: String,
    val price: Double,
    val rating: Rating,
    val title: String
) {
    // Helper properties for discount calculations
    val discountPercentage: Int
        get() = DiscountUtils.getDiscountPercentage(category)
    
    val discountedPrice: Double
        get() = DiscountUtils.getDiscountedPrice(price, category)
    
    val discountAmount: Double
        get() = DiscountUtils.getDiscountAmount(price, category)
    
    val hasDiscount: Boolean
        get() = DiscountUtils.hasDiscount(category)
}