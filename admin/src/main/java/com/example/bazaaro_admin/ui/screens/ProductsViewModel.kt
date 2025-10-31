package com.example.bazaaro_admin.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazaaro_admin.data.SampleProductsData
import com.example.bazaaro_admin.data.model.Product
import com.example.bazaaro_admin.data.model.Rating
import com.example.bazaaro_admin.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {
    
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products = _products.asStateFlow()

	// Filters and sorting state
	val searchQuery = MutableStateFlow("")
	val selectedCategory = MutableStateFlow("All")
	val sortOption = MutableStateFlow(ProductSortOption.TITLE_AZ)

	// Derived categories from loaded products
	val categories = products
		.map { productsList ->
			listOf("All") + productsList.map { it.category }.distinct().sorted()
		}
		.stateIn(
			viewModelScope,
			SharingStarted.WhileSubscribed(5_000),
			emptyList()
		)

	// Combined filtered products
	val filteredProducts = combine(products, searchQuery, selectedCategory, sortOption) { list, query, category, sort ->
		var result = list
		if (query.isNotBlank()) {
			val q = query.trim().lowercase()
			result = result.filter {
				it.title.lowercase().contains(q) ||
				it.description.lowercase().contains(q) ||
				it.category.lowercase().contains(q)
			}
		}
		if (category != "All") {
			result = result.filter { it.category == category }
		}
		when (sort) {
			ProductSortOption.TITLE_AZ -> result = result.sortedBy { it.title.lowercase() }
			ProductSortOption.PRICE_LOW_HIGH -> result = result.sortedBy { it.price }
			ProductSortOption.PRICE_HIGH_LOW -> result = result.sortedByDescending { it.price }
			ProductSortOption.RATING_HIGH_LOW -> result = result.sortedByDescending { it.rating.rate }
		}
		result
	}
		.stateIn(
			viewModelScope,
			SharingStarted.WhileSubscribed(5_000),
			emptyList()
		)
    
    fun loadProducts() {
        viewModelScope.launch {
            repository.getProducts().collect {
                _products.value = it
            }
        }
    }
    
    fun addProduct(product: Product) {
        viewModelScope.launch {
            repository.addProduct(product)
        }
    }
    
    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
        }
    }
    
    fun deleteProduct(productId: Int) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }
    
    fun loadSampleProducts() {
        viewModelScope.launch {
            val sampleProducts = SampleProductsData.getSampleProducts()
            sampleProducts.forEach { product ->
                repository.addProduct(product)
            }
        }
    }

	// Updaters
	fun updateSearchQuery(value: String) {
		searchQuery.value = value
	}

	fun selectCategory(value: String) {
		selectedCategory.value = value
	}

	fun selectSort(option: ProductSortOption) {
		sortOption.value = option
	}

	// Bulk actions
	val selectedProductIds = MutableStateFlow<Set<Int>>(emptySet())

	fun toggleProductSelection(id: Int) {
		selectedProductIds.value = selectedProductIds.value.toMutableSet().also { set ->
			if (set.contains(id)) set.remove(id) else set.add(id)
		}
	}

	fun clearSelection() {
		selectedProductIds.value = emptySet()
	}

	fun bulkUpdatePrice(deltaPercent: Double) {
		viewModelScope.launch {
			_products.value.filter { selectedProductIds.value.contains(it.id) }.forEach { product ->
				val newPrice = (product.price * (1.0 + deltaPercent / 100.0)).coerceAtLeast(0.0)
				repository.updateProduct(product.copy(price = newPrice))
			}
		}
	}

	fun importProductsFromCsv(rows: List<Map<String, String>>) {
		viewModelScope.launch {
			rows.forEach { row ->
				val id = row["id"]?.toIntOrNull() ?: (System.currentTimeMillis() % 100000).toInt()
				val product = Product(
					id = id,
					title = row["title"].orEmpty(),
					description = row["description"].orEmpty(),
					category = row["category"].orEmpty(),
					image = row["image"].orEmpty(),
					price = row["price"]?.toDoubleOrNull() ?: 0.0,
					rating = Rating(
						count = row["rating.count"]?.toIntOrNull() ?: 0,
						rate = row["rating.rate"]?.toDoubleOrNull() ?: 0.0
					)
				)
				repository.addProduct(product)
			}
		}
	}
}

enum class ProductSortOption {
	TITLE_AZ,
	PRICE_LOW_HIGH,
	PRICE_HIGH_LOW,
	RATING_HIGH_LOW
}