package com.example.shivshambhu.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Review(
    val id: String,
    val productId: Int,
    val userId: String,
    val userName: String,
    val userImage: String? = null,
    val rating: Double,
    val title: String,
    val comment: String,
    val images: List<String> = emptyList(),
    val verifiedPurchase: Boolean = false,
    val timestamp: Long,
    val helpful: Int = 0,
    val notHelpful: Int = 0
)

data class ReviewStats(
    val averageRating: Double,
    val totalReviews: Int,
    val ratingDistribution: Map<Int, Int> // 1-5 stars -> count
)
