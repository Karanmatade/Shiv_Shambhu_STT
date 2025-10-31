package com.example.bazaaro_admin.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val orderId: String,
    val userId: String,
    val items: String, // JSON string of order items
    val totalAmount: Double,
    val orderDate: Long,
    val deliveryAddress: String,
    val paymentMethod: String,
    val orderStatus: String, // "Placed", "Shipped", "Delivered", "Cancelled"
    val estimatedDelivery: String
)

data class OrderItem(
    val productId: Int,
    val title: String,
    val image: String,
    val price: Double,
    val quantity: Int
)

@Entity(tableName = "addresses")
data class SavedAddress(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String,
    val name: String,
    val phone: String,
    val addressLine: String,
    val city: String,
    val state: String,
    val pincode: String,
    val isDefault: Boolean = false
)