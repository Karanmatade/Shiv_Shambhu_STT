package com.example.shivshambhu.data.local

import androidx.room.*
import com.example.shivshambhu.data.model.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)
    
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getUserTransactions(userId: String): Flow<List<Transaction>>
    
    @Query("SELECT * FROM transactions WHERE orderId = :orderId")
    suspend fun getTransactionByOrderId(orderId: String): Transaction?
    
    @Query("SELECT * FROM transactions WHERE transactionId = :transactionId")
    suspend fun getTransactionById(transactionId: String): Transaction?
    
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>
    
    @Query("UPDATE transactions SET status = :status WHERE transactionId = :transactionId")
    suspend fun updateTransactionStatus(transactionId: String, status: com.example.shivshambhu.data.model.TransactionStatus)
    
    @Delete
    suspend fun deleteTransaction(transaction: Transaction)
    
    @Query("DELETE FROM transactions WHERE userId = :userId")
    suspend fun deleteUserTransactions(userId: String)
}
