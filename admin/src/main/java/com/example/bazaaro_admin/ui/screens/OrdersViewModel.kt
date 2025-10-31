package com.example.bazaaro_admin.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazaaro_admin.data.repository.AdminOrder
import com.example.bazaaro_admin.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {
    
    private val _orders = MutableStateFlow<List<AdminOrder>>(emptyList())
    val orders = _orders.asStateFlow()

    // Filters state
    val searchQuery = MutableStateFlow("")
    val selectedStatus = MutableStateFlow("All")
    val statusOptions = listOf("All", "Placed", "Shipped", "Delivered", "Cancelled")
    val dateRange = MutableStateFlow(OrdersRange.LAST_7_DAYS)
    val paymentMethod = MutableStateFlow("All")
    val paymentMethods = listOf("All", "COD", "Card", "UPI", "Wallet")

    // Derived filtered orders
    val filteredOrders = combine(orders, searchQuery, selectedStatus, dateRange, paymentMethod) { list, query, status, range, payMethod ->
        val now = System.currentTimeMillis()
        var result = when (range) {
            OrdersRange.LAST_7_DAYS -> list.filter { it.orderDate >= now - 7L * 24 * 60 * 60 * 1000 }
            OrdersRange.LAST_30_DAYS -> list.filter { it.orderDate >= now - 30L * 24 * 60 * 60 * 1000 }
            OrdersRange.ALL_TIME -> list
        }
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            result = result.filter { order ->
                order.orderId.lowercase().contains(q) ||
                order.userId.lowercase().contains(q) ||
                order.deliveryAddress.lowercase().contains(q) ||
                order.paymentMethod.lowercase().contains(q) ||
                order.orderStatus.lowercase().contains(q)
            }
        }
        if (status != "All") {
            result = result.filter { it.orderStatus == status }
        }
        if (payMethod != "All") {
            result = result.filter { it.paymentMethod.equals(payMethod, ignoreCase = true) }
        }
        result
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    // Totals for current filtered result
    val currentTotals = filteredOrders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )
    
    fun loadOrders() {
        viewModelScope.launch {
            repository.getOrders().collect {
                _orders.value = it
            }
        }
    }
    
    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
        }
    }

    // Updaters
    fun updateSearchQuery(value: String) {
        searchQuery.value = value
    }

    fun selectStatus(value: String) {
        selectedStatus.value = value
    }

    fun deleteOrder(orderId: String) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
        }
    }

    fun selectDateRange(value: OrdersRange) {
        dateRange.value = value
    }

    fun selectPaymentMethod(value: String) {
        paymentMethod.value = value
    }
}

enum class OrdersRange { LAST_7_DAYS, LAST_30_DAYS, ALL_TIME }