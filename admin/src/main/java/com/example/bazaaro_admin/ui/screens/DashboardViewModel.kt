package com.example.bazaaro_admin.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazaaro_admin.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QueryStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {
    
    private val _dashboardData = MutableStateFlow(DashboardData())
    val dashboardData = _dashboardData.asStateFlow()
    val quickActions = listOf(
        QuickAction("Add Product", Icons.Default.Add, AdminQuickAction.ADD_PRODUCT),
        QuickAction("Export Orders", Icons.Default.IosShare, AdminQuickAction.EXPORT_ORDERS),
        QuickAction("Manage Users", Icons.Default.People, AdminQuickAction.MANAGE_USERS),
        QuickAction("View Analytics", Icons.Default.QueryStats, AdminQuickAction.VIEW_ANALYTICS)
    )

    // Revenue series for a simple line chart (by day for last 7 days)
    val revenueSeries = MutableStateFlow<List<RevenuePoint>>(emptyList())
    
    fun loadDashboardData() {
        viewModelScope.launch {
            try {
                // Combine all data streams
                combine(
                    repository.getOrders(),
                    repository.getProducts(),
                    repository.getUsers()
                ) { orders, products, users ->
                    Log.d("DashboardViewModel", "Received: ${orders.size} orders, ${products.size} products, ${users.size} users")
                    
                    // Calculate total revenue from all orders
                    val totalRevenue = orders.sumOf { it.totalAmount }
                    
                    // Get recent orders (top 5)
                    val recentOrders = orders.take(5).map { order ->
                        // Get user name from users list
                        val user = users.find { it.userId == order.userId }
                        val customerName = user?.name ?: user?.email?.substringBefore("@") ?: "Unknown Customer"
                        
                        RecentOrder(
                            orderId = order.orderId.takeLast(8).uppercase(),
                            customer = customerName,
                            amount = order.totalAmount,
                            status = order.orderStatus
                        )
                    }
                    
                    val data = DashboardData(
                        totalRevenue = totalRevenue,
                        activeUsers = users.size,
                        totalOrders = orders.size,
                        totalProducts = products.size,
                        recentOrders = recentOrders
                    )

                    // Build last 7 days revenue points
                    val now = System.currentTimeMillis()
                    val dayMillis = 24L * 60 * 60 * 1000
                    val points = (6 downTo 0).map { i ->
                        val dayStart = now - i * dayMillis
                        val dayEnd = dayStart + dayMillis
                        val dayRevenue = orders.filter { it.orderDate in dayStart until dayEnd }.sumOf { it.totalAmount }
                        RevenuePoint(label = i, revenue = dayRevenue)
                    }

                    revenueSeries.value = points
                    data
                }.collect { data ->
                    Log.d("DashboardViewModel", "Updating dashboard: Revenue=₹${data.totalRevenue}, Orders=${data.totalOrders}")
                    _dashboardData.value = data
                }
            } catch (e: Exception) {
                Log.e("DashboardViewModel", "Error loading dashboard data: ${e.message}", e)
            }
        }
    }
}

data class QuickAction(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val action: AdminQuickAction
)

enum class AdminQuickAction { ADD_PRODUCT, EXPORT_ORDERS, MANAGE_USERS, VIEW_ANALYTICS }

data class RevenuePoint(val label: Int, val revenue: Double)

data class DashboardData(
    val totalRevenue: Double = 0.0,
    val activeUsers: Int = 0,
    val totalOrders: Int = 0,
    val totalProducts: Int = 0,
    val recentOrders: List<RecentOrder> = emptyList()
)

data class RecentOrder(
    val orderId: String,
    val customer: String,
    val amount: Double,
    val status: String
)