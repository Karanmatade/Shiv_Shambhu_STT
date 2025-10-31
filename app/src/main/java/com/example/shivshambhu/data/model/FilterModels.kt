package com.example.shivshambhu.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Filter Models
data class ProductFilter(
    val categories: List<String> = emptyList(),
    val priceRange: PriceRange = PriceRange(),
    val ratings: List<Int> = emptyList(),
    val discountPercentage: Int? = null,
    val inStock: Boolean = true,
    val brands: List<String> = emptyList(),
    val sortBy: SortOption = SortOption.RELEVANCE
)

data class PriceRange(
    val min: Float = 0f,
    val max: Float = 10000f
)

enum class SortOption(val displayName: String) {
    RELEVANCE("Relevance"),
    PRICE_LOW_TO_HIGH("Price: Low to High"),
    PRICE_HIGH_TO_LOW("Price: High to Low"),
    RATING("Customer Rating"),
    POPULARITY("Popularity"),
    NEWEST("Newest First"),
    DISCOUNT("Discount: High to Low")
}

// Saved Filter
@Entity(tableName = "saved_filters")
data class SavedFilter(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val filterJson: String,
    val createdAt: Long = System.currentTimeMillis()
)

// Quick Filter Chips
data class QuickFilter(
    val id: String,
    val label: String,
    val icon: String? = null,
    val filter: ProductFilter
)

// Category Analytics
@Entity(tableName = "category_analytics")
data class CategoryAnalytics(
    @PrimaryKey
    val categoryName: String,
    val viewCount: Int = 0,
    val lastViewedAt: Long = System.currentTimeMillis(),
    val purchaseCount: Int = 0,
    val averageTimeSpent: Long = 0,
    val isHot: Boolean = false,
    val isTrending: Boolean = false
)

// Recently Viewed
@Entity(tableName = "recently_viewed")
data class RecentlyViewed(
    @PrimaryKey
    val productId: Int,
    val viewedAt: Long = System.currentTimeMillis(),
    val viewDuration: Long = 0
)

// User Preferences
@Entity(tableName = "user_preferences")
data class UserPreferences(
    @PrimaryKey
    val userId: String,
    val preferredCategories: String = "", // JSON array
    val preferredPriceRange: String = "", // JSON object
    val preferredBrands: String = "", // JSON array
    val lastUpdated: Long = System.currentTimeMillis()
)

// Achievement System
@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val points: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val progress: Int = 0,
    val maxProgress: Int = 100,
    val category: AchievementCategory
)

enum class AchievementCategory {
    EXPLORER,      // Viewing categories/products
    SHOPPER,       // Making purchases
    REVIEWER,      // Rating/reviewing products
    SOCIAL,        // Sharing products
    LOYALTY        // App usage milestones
}

// User Stats for Gamification
@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey
    val userId: String,
    val totalPoints: Int = 0,
    val level: Int = 1,
    val categoriesExplored: Int = 0,
    val productsViewed: Int = 0,
    val ordersPlaced: Int = 0,
    val reviewsWritten: Int = 0,
    val daysActive: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveDate: Long = System.currentTimeMillis()
)

// Search Suggestion
@Entity(tableName = "search_suggestions")
data class SearchSuggestion(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val query: String,
    val frequency: Int = 1,
    val lastSearched: Long = System.currentTimeMillis(),
    val resultCount: Int = 0
)

// Product Recommendation
data class ProductRecommendation(
    val product: Product,
    val score: Float,
    val reason: RecommendationReason
)

enum class RecommendationReason {
    FREQUENTLY_BOUGHT_TOGETHER,
    BASED_ON_BROWSING_HISTORY,
    TRENDING_IN_CATEGORY,
    SIMILAR_TO_VIEWED,
    PERSONALIZED_FOR_YOU,
    BEST_SELLERS,
    NEW_ARRIVALS
}
