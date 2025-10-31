package com.example.shivshambhu.data.repository

import com.example.shivshambhu.data.local.SearchHistoryDao
import com.example.shivshambhu.data.model.Product
import com.example.shivshambhu.data.model.SearchFilter
import com.example.shivshambhu.data.model.SearchHistoryEntity
import com.example.shivshambhu.data.model.SortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SearchRepository @Inject constructor(
    private val productsRepository: ProductsRepository,
    private val searchHistoryDao: SearchHistoryDao
) {
    
    suspend fun searchProducts(filter: SearchFilter): Result<List<Product>> {
        return try {
            productsRepository.getAllProducts().map { products ->
                var filtered = products
                
                // Apply text search
                if (filter.query.isNotBlank()) {
                    filtered = filtered.filter { product ->
                        product.title.contains(filter.query, ignoreCase = true) ||
                        product.description.contains(filter.query, ignoreCase = true) ||
                        product.category.contains(filter.query, ignoreCase = true)
                    }
                    
                    // Save to search history
                    saveSearchHistory(filter.query, filtered.size)
                }
                
                // Apply category filter
                if (filter.categories.isNotEmpty()) {
                    filtered = filtered.filter { it.category in filter.categories }
                }
                
                // Apply price filter
                filter.minPrice?.let { min ->
                    filtered = filtered.filter { it.price >= min }
                }
                filter.maxPrice?.let { max ->
                    filtered = filtered.filter { it.price <= max }
                }
                
                // Apply rating filter
                filter.minRating?.let { min ->
                    filtered = filtered.filter { it.rating.rate >= min }
                }
                
                // Apply sorting
                filtered = when (filter.sortBy) {
                    SortOption.PRICE_LOW_TO_HIGH -> filtered.sortedBy { it.price }
                    SortOption.PRICE_HIGH_TO_LOW -> filtered.sortedByDescending { it.price }
                    SortOption.RATING -> filtered.sortedByDescending { it.rating.rate }
                    SortOption.POPULARITY -> filtered.sortedByDescending { it.rating.count }
                    SortOption.NEWEST -> filtered.sortedByDescending { it.id }
                    SortOption.DISCOUNT -> filtered.sortedByDescending { 
                        // Calculate discount percentage based on category
                        when (it.category.lowercase()) {
                            "jerseys" -> 20
                            "polo shirts" -> 15
                            else -> 10
                        }
                    }
                    SortOption.RELEVANCE -> filtered // Default ordering
                }
                
                filtered
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun saveSearchHistory(query: String, resultCount: Int) {
        searchHistoryDao.insertSearch(
            SearchHistoryEntity(
                query = query,
                resultCount = resultCount
            )
        )
    }
    
    fun getSearchHistory(): Flow<List<SearchHistoryEntity>> {
        return searchHistoryDao.getRecentSearches()
    }
    
    suspend fun deleteSearchHistory(query: String) {
        searchHistoryDao.deleteSearch(query)
    }
    
    suspend fun clearSearchHistory() {
        searchHistoryDao.clearHistory()
    }
    
    fun getSearchSuggestions(query: String): Flow<List<SearchHistoryEntity>> {
        return searchHistoryDao.searchSuggestions(query)
    }
}
