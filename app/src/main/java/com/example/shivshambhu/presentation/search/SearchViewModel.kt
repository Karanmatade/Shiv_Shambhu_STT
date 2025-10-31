package com.example.shivshambhu.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shivshambhu.data.model.FavoriteEntity
import com.example.shivshambhu.data.model.Product
import com.example.shivshambhu.data.model.SearchFilter
import com.example.shivshambhu.data.model.SearchHistoryEntity
import com.example.shivshambhu.data.model.SortOption
import com.example.shivshambhu.data.repository.FavoriteRepository
import com.example.shivshambhu.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _searchState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchFilter = MutableStateFlow(SearchFilter())
    val searchFilter: StateFlow<SearchFilter> = _searchFilter.asStateFlow()

    private val _searchHistory = MutableStateFlow<List<SearchHistoryEntity>>(emptyList())
    val searchHistory: StateFlow<List<SearchHistoryEntity>> = _searchHistory.asStateFlow()

    private val _isVoiceSearching = MutableStateFlow(false)
    val isVoiceSearching: StateFlow<Boolean> = _isVoiceSearching.asStateFlow()

    init {
        loadSearchHistory()
        observeSearchQuery()
    }

    @OptIn(FlowPreview::class)
    private fun observeSearchQuery() {
        viewModelScope.launch {
            searchQuery
                .debounce(300) // Wait 300ms after user stops typing
                .distinctUntilChanged()
                .filter { it.isNotBlank() }
                .collect { query ->
                    performSearch(query)
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isEmpty()) {
            _searchState.value = SearchState.Initial
        }
    }

    fun performSearch(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _searchState.value = SearchState.Loading
            
            val filter = _searchFilter.value.copy(query = query)
            searchRepository.searchProducts(filter)
                .onSuccess { products ->
                    _searchState.value = if (products.isEmpty()) {
                        SearchState.Empty(query)
                    } else {
                        SearchState.Success(products)
                    }
                }
                .onFailure { error ->
                    _searchState.value = SearchState.Error(error.message ?: "Unknown error")
                }
        }
    }

    fun updateFilter(filter: SearchFilter) {
        _searchFilter.value = filter
        if (_searchQuery.value.isNotBlank()) {
            performSearch()
        }
    }

    fun updateSortOption(sortOption: SortOption) {
        val newFilter = _searchFilter.value.copy(sortBy = sortOption)
        updateFilter(newFilter)
    }

    fun updatePriceRange(minPrice: Double?, maxPrice: Double?) {
        val newFilter = _searchFilter.value.copy(minPrice = minPrice, maxPrice = maxPrice)
        updateFilter(newFilter)
    }

    fun updateRatingFilter(minRating: Double?) {
        val newFilter = _searchFilter.value.copy(minRating = minRating)
        updateFilter(newFilter)
    }

    fun updateCategoryFilter(categories: List<String>) {
        val newFilter = _searchFilter.value.copy(categories = categories)
        updateFilter(newFilter)
    }

    fun clearFilters() {
        _searchFilter.value = SearchFilter(query = _searchQuery.value)
        performSearch()
    }

    fun toggleFavorite(favoriteEntity: FavoriteEntity) {
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(favoriteEntity)
        }
    }

    fun isFavorite(id: Int): Flow<Boolean> {
        return favoriteRepository.isFavorite(id)
    }

    private fun loadSearchHistory() {
        viewModelScope.launch {
            searchRepository.getSearchHistory().collect { history ->
                _searchHistory.value = history
            }
        }
    }

    fun deleteSearchHistoryItem(query: String) {
        viewModelScope.launch {
            searchRepository.deleteSearchHistory(query)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            searchRepository.clearSearchHistory()
        }
    }

    fun startVoiceSearch() {
        _isVoiceSearching.value = true
    }

    fun stopVoiceSearch() {
        _isVoiceSearching.value = false
    }

    fun handleVoiceSearchResult(result: String) {
        _isVoiceSearching.value = false
        updateSearchQuery(result)
    }
}

sealed class SearchState {
    object Initial : SearchState()
    object Loading : SearchState()
    data class Success(val products: List<Product>) : SearchState()
    data class Empty(val query: String) : SearchState()
    data class Error(val message: String) : SearchState()
}
