package com.example.shivshambhu.data.repository

import com.example.shivshambhu.data.local.TransactionDao
import com.example.shivshambhu.data.model.Transaction
import com.example.shivshambhu.data.model.TransactionStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    
    fun getUserTransactions(userId: String): Flow<List<Transaction>> {
        return transactionDao.getUserTransactions(userId)
    }
    
    suspend fun getTransactionByOrderId(orderId: String): Transaction? {
        return transactionDao.getTransactionByOrderId(orderId)
    }
    
    suspend fun getTransactionById(transactionId: String): Transaction? {
        return transactionDao.getTransactionById(transactionId)
    }
    
    suspend fun saveTransaction(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }
    
    suspend fun updateTransactionStatus(transactionId: String, status: TransactionStatus) {
        transactionDao.updateTransactionStatus(transactionId, status)
    }
    
    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
    }
    
    fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions()
    }
    
    // Verify Razorpay payment signature
    fun verifyPaymentSignature(
        orderId: String,
        paymentId: String,
        signature: String,
        secret: String
    ): Boolean {
        return try {
            val generatedSignature = generateSignature(orderId, paymentId, secret)
            generatedSignature == signature
        } catch (e: Exception) {
            false
        }
    }
    
    private fun generateSignature(orderId: String, paymentId: String, secret: String): String {
        val payload = "$orderId|$paymentId"
        return try {
            val mac = javax.crypto.Mac.getInstance("HmacSHA256")
            val secretKey = javax.crypto.spec.SecretKeySpec(secret.toByteArray(), "HmacSHA256")
            mac.init(secretKey)
            val hash = mac.doFinal(payload.toByteArray())
            hash.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            ""
        }
    }
}
