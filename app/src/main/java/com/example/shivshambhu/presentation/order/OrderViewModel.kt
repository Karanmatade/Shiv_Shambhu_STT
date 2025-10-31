package com.example.shivshambhu.presentation.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shivshambhu.data.model.Order
import com.example.shivshambhu.data.model.OrderItem
import com.example.shivshambhu.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LastPlacedOrderData(
    val order: Order,
    val orderItems: List<OrderItem>,
    val subtotal: Double,
    val discount: Double,
    val deliveryCharges: Double
)

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    // Get orders from Firebase Firestore (real-time updates) with error handling
    val orders: Flow<List<Order>> = orderRepository.getUserOrders()
        .catch { emit(emptyList()) } // If error, show empty list instead of crashing
    
    // Store last placed order data for success screen
    private val _lastPlacedOrder = MutableStateFlow<LastPlacedOrderData?>(null)
    val lastPlacedOrder: StateFlow<LastPlacedOrderData?> = _lastPlacedOrder.asStateFlow()

    /**
     * Save order to Firebase Firestore and local database
     */
    fun saveOrder(order: Order) {
        viewModelScope.launch {
            orderRepository.saveOrder(order)
        }
    }

    /**
     * Update order status
     */
    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            orderRepository.updateOrderStatus(orderId, newStatus)
        }
    }

    /**
     * Delete order from Firebase and local database
     */
    fun deleteOrder(order: Order) {
        viewModelScope.launch {
            orderRepository.deleteOrder(order)
        }
    }
    
    /**
     * Store last placed order data for success screen
     */
    fun setLastPlacedOrder(
        order: Order,
        orderItems: List<OrderItem>,
        subtotal: Double,
        discount: Double,
        deliveryCharges: Double
    ) {
        _lastPlacedOrder.value = LastPlacedOrderData(
            order = order,
            orderItems = orderItems,
            subtotal = subtotal,
            discount = discount,
            deliveryCharges = deliveryCharges
        )
    }
    
    /**
     * Clear last placed order data
     */
    fun clearLastPlacedOrder() {
        _lastPlacedOrder.value = null
    }

    suspend fun fetchOrderById(orderId: String): Order? {
        return orderRepository.getOrderById(orderId)
    }

    suspend fun fetchLatestOrder(): Order? {
        return orderRepository.getLatestOrderForCurrentUser()
    }

    suspend fun repairOrderItems(orderId: String, items: List<com.example.shivshambhu.data.model.OrderItem>): Result<Unit> {
        val total = items.sumOf { it.price * it.quantity }
        val itemsJson = com.google.gson.Gson().toJson(items)
        return orderRepository.updateOrderItems(orderId, itemsJson, total)
    }
}
