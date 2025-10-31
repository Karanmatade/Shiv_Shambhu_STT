package com.example.shivshambhu.data.local

import androidx.room.*
import com.example.shivshambhu.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalyticsDao {
    
    // Category Analytics
    @Query("SELECT * FROM category_analytics ORDER BY viewCount DESC")
    fun getAllCategoryAnalytics(): Flow<List<CategoryAnalytics>>
    
    @Query("SELECT * FROM category_analytics WHERE categoryName = :categoryName")
    suspend fun getCategoryAnalytics(categoryName: String): CategoryAnalytics?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoryAnalytics(analytics: CategoryAnalytics)
    
    @Query("UPDATE category_analytics SET viewCount = viewCount + 1, lastViewedAt = :timestamp WHERE categoryName = :categoryName")
    suspend fun incrementCategoryView(categoryName: String, timestamp: Long)
    
    @Query("SELECT * FROM category_analytics WHERE isHot = 1 ORDER BY viewCount DESC LIMIT 5")
    fun getHotCategories(): Flow<List<CategoryAnalytics>>
    
    @Query("SELECT * FROM category_analytics WHERE isTrending = 1 ORDER BY lastViewedAt DESC LIMIT 5")
    fun getTrendingCategories(): Flow<List<CategoryAnalytics>>
    
    // Recently Viewed
    @Query("SELECT * FROM recently_viewed ORDER BY viewedAt DESC LIMIT :limit")
    fun getRecentlyViewed(limit: Int = 20): Flow<List<RecentlyViewed>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentlyViewed(item: RecentlyViewed)
    
    @Query("DELETE FROM recently_viewed WHERE viewedAt < :timestamp")
    suspend fun deleteOldRecentlyViewed(timestamp: Long)
    
    // Search Suggestions
    @Query("SELECT * FROM search_suggestions WHERE query LIKE :query || '%' ORDER BY frequency DESC, lastSearched DESC LIMIT 10")
    fun getSearchSuggestions(query: String): Flow<List<SearchSuggestion>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchSuggestion(suggestion: SearchSuggestion)
    
    @Query("UPDATE search_suggestions SET frequency = frequency + 1, lastSearched = :timestamp WHERE query = :query")
    suspend fun incrementSearchFrequency(query: String, timestamp: Long)
    
    @Query("SELECT * FROM search_suggestions WHERE query = :query")
    suspend fun getSearchSuggestion(query: String): SearchSuggestion?
    
    // Saved Filters
    @Query("SELECT * FROM saved_filters ORDER BY createdAt DESC")
    fun getAllSavedFilters(): Flow<List<SavedFilter>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedFilter(filter: SavedFilter)
    
    @Delete
    suspend fun deleteSavedFilter(filter: SavedFilter)
    
    // User Preferences
    @Query("SELECT * FROM user_preferences WHERE userId = :userId")
    suspend fun getUserPreferences(userId: String): UserPreferences?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserPreferences(preferences: UserPreferences)
    
    // Achievements
    @Query("SELECT * FROM achievements ORDER BY category, id")
    fun getAllAchievements(): Flow<List<Achievement>>
    
    @Query("SELECT * FROM achievements WHERE isUnlocked = 1 ORDER BY unlockedAt DESC")
    fun getUnlockedAchievements(): Flow<List<Achievement>>
    
    @Query("SELECT * FROM achievements WHERE isUnlocked = 0 AND progress > 0 ORDER BY progress DESC")
    fun getInProgressAchievements(): Flow<List<Achievement>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: Achievement)
    
    @Update
    suspend fun updateAchievement(achievement: Achievement)
    
    // User Stats
    @Query("SELECT * FROM user_stats WHERE userId = :userId")
    suspend fun getUserStats(userId: String): UserStats?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStats)
    
    @Update
    suspend fun updateUserStats(stats: UserStats)
}
