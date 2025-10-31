package com.example.shivshambhu.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val transactionId: String, // Razorpay transaction ID
    val orderId: String, // Our order ID
    val userId: String,
    val amount: Double,
    val currency: String = "INR",
    val status: TransactionStatus,
    val paymentMethod: String, // UPI, Card, Wallet, etc.
    val timestamp: Long = System.currentTimeMillis(),
    val razorpayPaymentId: String? = null,
    val razorpayOrderId: String? = null,
    val razorpaySignature: String? = null,
    val errorCode: String? = null,
    val errorDescription: String? = null
)

enum class TransactionStatus {
    PENDING,
    SUCCESS,
    FAILED,
    REFUNDED
}

data class PaymentRequest(
    val orderId: String,
    val amount: Double,
    val currency: String = "INR",
    val description: String,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String
)

data class PaymentResponse(
    val success: Boolean,
    val transactionId: String?,
    val razorpayPaymentId: String?,
    val razorpayOrderId: String?,
    val razorpaySignature: String?,
    val errorMessage: String? = null
)
