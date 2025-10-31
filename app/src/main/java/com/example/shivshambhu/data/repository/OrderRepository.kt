package com.example.shivshambhu.data.repository

import com.example.shivshambhu.data.local.OrderDao
import com.example.shivshambhu.data.model.Order
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepository @Inject constructor(
    private val orderDao: OrderDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val ordersCollection = firestore.collection("orders")
    
    /**
     * Save order to both Firebase Firestore (cloud) and Room database (local)
     */
    suspend fun saveOrder(order: Order): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid
            android.util.Log.d("OrderRepository", "=== SAVE ORDER DEBUG ===")
            android.util.Log.d("OrderRepository", "User ID: $userId")
            android.util.Log.d("OrderRepository", "Order ID: ${order.orderId}")
            
            if (userId == null) {
                android.util.Log.e("OrderRepository", "ERROR: User not logged in!")
                return Result.failure(Exception("User not logged in"))
            }
            
            // Prepare order data for Firestore
            val orderData = hashMapOf(
                "orderId" to order.orderId,
                "userId" to userId,
                "items" to order.items,
                "totalAmount" to order.totalAmount,
                "orderDate" to order.orderDate,
                "deliveryAddress" to order.deliveryAddress,
                "paymentMethod" to order.paymentMethod,
                "orderStatus" to order.orderStatus,
                "estimatedDelivery" to order.estimatedDelivery
            )
            
            android.util.Log.d("OrderRepository", "Saving to Firestore...")
            
            // Save to Firebase Firestore
            ordersCollection
                .document(order.orderId)
                .set(orderData)
                .await()
            
            android.util.Log.d("OrderRepository", "✅ Saved to Firestore successfully!")
            
            // Save to local Room database
            orderDao.insertOrder(order.copy(userId = userId))
            
            android.util.Log.d("OrderRepository", "✅ Saved to Room successfully!")
            
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("OrderRepository", "❌ ERROR saving order: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Get orders from Firebase Firestore (real-time updates)
     */
    fun getUserOrders(): Flow<List<Order>> = callbackFlow {
        val userId = auth.currentUser?.uid
        
        android.util.Log.d("OrderRepository", "=== FETCH ORDERS DEBUG ===")
        android.util.Log.d("OrderRepository", "Fetching orders for User ID: $userId")
        
        if (userId == null) {
            android.util.Log.e("OrderRepository", "ERROR: User not logged in, cannot fetch orders")
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        
        val listener = ordersCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("OrderRepository", "❌ ERROR fetching orders: ${error.message}", error)
                    // Don't crash, just send empty list
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                
                android.util.Log.d("OrderRepository", "Snapshot received: ${snapshot?.documents?.size ?: 0} documents")
                
                val orders = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        android.util.Log.d("OrderRepository", "Processing document: ${doc.id}")
                        Order(
                            id = 0, // Room auto-generates
                            orderId = doc.getString("orderId") ?: "",
                            userId = doc.getString("userId") ?: "",
                            items = doc.getString("items") ?: "[]",
                            totalAmount = doc.getDouble("totalAmount") ?: 0.0,
                            orderDate = doc.getLong("orderDate") ?: 0L,
                            deliveryAddress = doc.getString("deliveryAddress") ?: "",
                            paymentMethod = doc.getString("paymentMethod") ?: "",
                            orderStatus = doc.getString("orderStatus") ?: "Placed",
                            estimatedDelivery = doc.getString("estimatedDelivery") ?: ""
                        )
                    } catch (e: Exception) {
                        android.util.Log.e("OrderRepository", "Error parsing document ${doc.id}: ${e.message}")
                        null
                    }
                }?.sortedByDescending { it.orderDate } ?: emptyList()
                
                android.util.Log.d("OrderRepository", "✅ Returning ${orders.size} orders")
                trySend(orders)
            }
        
        awaitClose { listener.remove() }
    }
    
    /**
     * Get orders from local database (offline fallback)
     */
    fun getUserOrdersLocal(): Flow<List<Order>> {
        val userId = auth.currentUser?.uid ?: ""
        return orderDao.getUserOrders(userId)
    }
    
    /**
     * Fetch a single order by ID from Firebase (used for invoice fallback)
     */
    suspend fun getOrderById(orderId: String): Order? {
        return try {
            val doc = ordersCollection.document(orderId).get().await()
            if (!doc.exists()) return null
            Order(
                id = 0,
                orderId = doc.getString("orderId") ?: orderId,
                userId = doc.getString("userId") ?: "",
                items = doc.getString("items") ?: "[]",
                totalAmount = doc.getDouble("totalAmount") ?: 0.0,
                orderDate = doc.getLong("orderDate") ?: 0L,
                deliveryAddress = doc.getString("deliveryAddress") ?: "",
                paymentMethod = doc.getString("paymentMethod") ?: "",
                orderStatus = doc.getString("orderStatus") ?: "Placed",
                estimatedDelivery = doc.getString("estimatedDelivery") ?: ""
            )
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Fetch latest order for current user
     */
    suspend fun getLatestOrderForCurrentUser(): Order? {
        return try {
            val userId = auth.currentUser?.uid ?: return null
            val snapshot = ordersCollection
                .whereEqualTo("userId", userId)
                .orderBy("orderDate", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()
            val doc = snapshot.documents.firstOrNull() ?: return null
            Order(
                id = 0,
                orderId = doc.getString("orderId") ?: doc.id,
                userId = doc.getString("userId") ?: userId,
                items = doc.getString("items") ?: "[]",
                totalAmount = doc.getDouble("totalAmount") ?: 0.0,
                orderDate = doc.getLong("orderDate") ?: 0L,
                deliveryAddress = doc.getString("deliveryAddress") ?: "",
                paymentMethod = doc.getString("paymentMethod") ?: "",
                orderStatus = doc.getString("orderStatus") ?: "Placed",
                estimatedDelivery = doc.getString("estimatedDelivery") ?: ""
            )
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Update order status in Firebase
     */
    suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit> {
        return try {
            ordersCollection
                .document(orderId)
                .update("orderStatus", newStatus)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update order items JSON and total amount (auto-repair for invoices)
     */
    suspend fun updateOrderItems(orderId: String, itemsJson: String, totalAmount: Double): Result<Unit> {
        return try {
            ordersCollection
                .document(orderId)
                .update(mapOf(
                    "items" to itemsJson,
                    "totalAmount" to totalAmount
                ))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete order from both Firebase and local database
     */
    suspend fun deleteOrder(order: Order): Result<Unit> {
        return try {
            // Delete from Firebase
            ordersCollection
                .document(order.orderId)
                .delete()
                .await()
            
            // Delete from local database
            orderDao.deleteOrder(order)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
