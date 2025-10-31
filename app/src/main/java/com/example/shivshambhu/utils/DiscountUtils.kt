package com.example.shivshambhu.utils

object DiscountUtils {
    
    /**
     * Get discount percentage based on product category
     * - Jerseys: 20%
     * - Polo Shirts: 15%
     * - Other categories: 10%
     */
    fun getDiscountPercentage(category: String): Int {
        return when (category.lowercase()) {
            "jerseys" -> 20
            "polo shirts" -> 15
            else -> 10
        }
    }
    
    /**
     * Calculate discounted price based on category
     */
    fun getDiscountedPrice(originalPrice: Double, category: String): Double {
        val discountPercentage = getDiscountPercentage(category)
        val discountAmount = originalPrice * (discountPercentage / 100.0)
        return originalPrice - discountAmount
    }
    
    /**
     * Calculate discount amount
     */
    fun getDiscountAmount(originalPrice: Double, category: String): Double {
        val discountPercentage = getDiscountPercentage(category)
        return originalPrice * (discountPercentage / 100.0)
    }
    
    /**
     * Check if product has discount
     */
    fun hasDiscount(category: String): Boolean {
        return getDiscountPercentage(category) > 0
    }
    
    /**
     * Format price with rupee symbol
     */
    fun formatPrice(price: Double): String {
        return "₹${String.format("%.0f", price)}"
    }
    
    /**
     * Get discount badge text
     */
    fun getDiscountBadgeText(category: String): String {
        val percentage = getDiscountPercentage(category)
        return "-$percentage%"
    }
}
