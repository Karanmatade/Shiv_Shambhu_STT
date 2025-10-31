package com.example.bazaaro_admin.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazaaro_admin.data.repository.AdminRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {
    
    private val _analyticsData = MutableStateFlow(AnalyticsData())
    val analyticsData = _analyticsData.asStateFlow()
    private val gson = Gson()
    
    val dateRange = MutableStateFlow(AnalyticsRange.LAST_7_DAYS)
    
    fun loadAnalytics() {
        viewModelScope.launch {
            try {
                // Combine all data streams
                combine(
                    repository.getOrders(),
                    repository.getProducts(),
                    repository.getUsers(),
                    dateRange
                ) { orders, products, users, range ->
                    Log.d("AnalyticsViewModel", "Received: ${orders.size} orders, ${products.size} products, ${users.size} users")
                    
                    val now = System.currentTimeMillis()
                    val filteredOrders = when (range) {
                        AnalyticsRange.LAST_7_DAYS -> orders.filter { it.orderDate >= now - 7L * 24 * 60 * 60 * 1000 }
                        AnalyticsRange.LAST_30_DAYS -> orders.filter { it.orderDate >= now - 30L * 24 * 60 * 60 * 1000 }
                        AnalyticsRange.ALL_TIME -> orders
                    }

                    // Calculate total revenue
                    val totalRevenue = filteredOrders.sumOf { it.totalAmount }
                    
                    // Calculate total products sold (sum of all quantities in all orders)
                    var totalProductsSold = 0
                    val productSalesMap = mutableMapOf<String, Int>()
                    
                    filteredOrders.forEach { order ->
                        try {
                            // Parse order items JSON
                            val itemsType = object : TypeToken<List<OrderItem>>() {}.type
                            val items: List<OrderItem> = gson.fromJson(order.items, itemsType)
                            
                            items.forEach { item ->
                                totalProductsSold += item.quantity
                                productSalesMap[item.title] = (productSalesMap[item.title] ?: 0) + item.quantity
                            }
                        } catch (e: Exception) {
                            Log.e("AnalyticsViewModel", "Error parsing order items: ${e.message}")
                        }
                    }
                    
                    // Get top 5 selling products
                    val topSellingProducts = productSalesMap.entries
                        .sortedByDescending { it.value }
                        .take(5)
                        .map { TopSellingProduct(it.key, it.value) }
                    
                    AnalyticsData(
                        totalRevenue = totalRevenue,
                        totalOrders = filteredOrders.size,
                        productsSold = totalProductsSold,
                        activeUsers = users.size,
                        topSellingProducts = topSellingProducts
                    )
                }.collect { data ->
                    Log.d("AnalyticsViewModel", "Updating analytics: Revenue=₹${data.totalRevenue}, Products Sold=${data.productsSold}")
                    _analyticsData.value = data
                }
            } catch (e: Exception) {
                Log.e("AnalyticsViewModel", "Error loading analytics: ${e.message}", e)
            }
        }
    }
}

enum class AnalyticsRange { LAST_7_DAYS, LAST_30_DAYS, ALL_TIME }

data class OrderItem(
    val title: String,
    val quantity: Int,
    val price: Double,
    val image: String
)

data class AnalyticsData(
    val totalRevenue: Double = 0.0,
    val totalOrders: Int = 0,
    val productsSold: Int = 0,
    val activeUsers: Int = 0,
    val topSellingProducts: List<TopSellingProduct> = emptyList()
)

data class TopSellingProduct(
    val name: String,
    val sales: Int
)