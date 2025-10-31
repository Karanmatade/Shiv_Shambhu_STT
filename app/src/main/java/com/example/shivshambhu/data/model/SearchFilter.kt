package com.example.shivshambhu.data.model

// Search-specific filter (simplified version of ProductFilter for search screen)
data class SearchFilter(
    val query: String = "",
    val categories: List<String> = emptyList(),
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val minRating: Double? = null,
    val sortBy: SortOption = SortOption.RELEVANCE,
    val inStock: Boolean? = null
)
