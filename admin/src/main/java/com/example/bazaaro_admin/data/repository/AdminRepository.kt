package com.example.bazaaro_admin.data.repository

import android.util.Log
import com.example.bazaaro_admin.data.model.Product
import com.example.bazaaro_admin.data.model.Rating
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AdminRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val productsCollection = firestore.collection("products")
    private val ordersCollection = firestore.collection("orders")
    private val usersCollection = firestore.collection("users")
    
    fun getProducts(): Flow<List<Product>> = callbackFlow {
        Log.d("AdminRepository", "Setting up products listener")
        val listener = productsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("AdminRepository", "Error fetching products: ${error.message}", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                
                val products = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Product(
                            category = doc.getString("category") ?: "",
                            description = doc.getString("description") ?: "",
                            id = doc.getLong("id")?.toInt() ?: 0,
                            image = doc.getString("image") ?: "",
                            price = doc.getDouble("price") ?: 0.0,
                            rating = Rating(
                                count = doc.getLong("rating.count")?.toInt() ?: 0,
                                rate = doc.getDouble("rating.rate") ?: 0.0
                            ),
                            title = doc.getString("title") ?: ""
                        )
                    } catch (e: Exception) {
                        Log.e("AdminRepository", "Error parsing product: ${e.message}", e)
                        null
                    }
                } ?: emptyList()
                
                Log.d("AdminRepository", "Sending ${products.size} products")
                trySend(products)
            }
        
        awaitClose { 
            Log.d("AdminRepository", "Removing products listener")
            listener.remove() 
        }
    }
    
    fun getOrders(): Flow<List<AdminOrder>> = callbackFlow {
        Log.d("AdminRepository", "Setting up orders listener")
        val listener = ordersCollection
            .orderBy("orderDate", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("AdminRepository", "Error fetching orders: ${error.message}", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                
                val orders = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        // Parse the order data exactly as it's stored in Firebase
                        AdminOrder(
                            orderId = doc.getString("orderId") ?: doc.id,
                            userId = doc.getString("userId") ?: "",
                            items = doc.getString("items") ?: "[]",
                            totalAmount = doc.getDouble("totalAmount") ?: 0.0,
                            orderDate = doc.getLong("orderDate") ?: System.currentTimeMillis(),
                            deliveryAddress = doc.getString("deliveryAddress") ?: "",
                            paymentMethod = doc.getString("paymentMethod") ?: "",
                            orderStatus = doc.getString("orderStatus") ?: "Placed",
                            estimatedDelivery = doc.getString("estimatedDelivery") ?: ""
                        )
                    } catch (e: Exception) {
                        Log.e("AdminRepository", "Error parsing order: ${e.message}", e)
                        e.printStackTrace()
                        null
                    }
                } ?: emptyList()
                
                Log.d("AdminRepository", "Sending ${orders.size} orders")
                trySend(orders)
            }
        
        awaitClose { 
            Log.d("AdminRepository", "Removing orders listener")
            listener.remove() 
        }
    }
    
    fun getOrdersByUser(userId: String): Flow<List<AdminOrder>> = callbackFlow {
        Log.d("AdminRepository", "Setting up orders listener for user: $userId")
        val listener = ordersCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("AdminRepository", "Error fetching orders by user: ${error.message}", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val orders = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        AdminOrder(
                            orderId = doc.getString("orderId") ?: doc.id,
                            userId = doc.getString("userId") ?: "",
                            items = doc.getString("items") ?: "[]",
                            totalAmount = doc.getDouble("totalAmount") ?: 0.0,
                            orderDate = doc.getLong("orderDate") ?: System.currentTimeMillis(),
                            deliveryAddress = doc.getString("deliveryAddress") ?: "",
                            paymentMethod = doc.getString("paymentMethod") ?: "",
                            orderStatus = doc.getString("orderStatus") ?: "Placed",
                            estimatedDelivery = doc.getString("estimatedDelivery") ?: ""
                        )
                    } catch (e: Exception) {
                        Log.e("AdminRepository", "Error parsing user order: ${e.message}", e)
                        null
                    }
                }?.sortedByDescending { it.orderDate } ?: emptyList()
                trySend(orders)
            }
        awaitClose { listener.remove() }
    }
    
    fun getUsers(): Flow<List<AdminUser>> = callbackFlow {
        Log.d("AdminRepository", "Setting up users listener")
        
        // First, try to get users from Firebase Auth
        try {
            Log.d("AdminRepository", "Fetching users from Firebase Authentication")
            val authUsers = mutableListOf<AdminUser>()
            
            // Note: Firebase Admin SDK is needed to list all users
            // For now, we'll rely on Firestore, but sync Firebase Auth users to Firestore
            
            // Fetch users from Firestore users collection with real-time updates
            val listener = usersCollection
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("AdminRepository", "Error fetching users: ${error.message}", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    
                    Log.d("AdminRepository", "Received users snapshot with ${snapshot?.size()} documents")
                    
                    val users = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            Log.d("AdminRepository", "Parsing user document: ${doc.id}")
                            // Try to get the most relevant fields
                            val email = doc.getString("email") 
                                ?: doc.getString("userEmail") 
                                ?: "No email provided"
                            
                            val name = doc.getString("name") 
                                ?: doc.getString("displayName") 
                                ?: doc.getString("userName")
                                ?: email.substringBefore("@")
                            
                            val registrationDate = doc.getLong("createdAt") 
                                ?: doc.getLong("registrationDate") 
                                ?: doc.getLong("created_at")
                                ?: System.currentTimeMillis()
                            
                            val lastLogin = doc.getLong("lastLoginAt") 
                                ?: doc.getLong("lastLogin") 
                                ?: doc.getLong("last_login_at")
                                ?: doc.getLong("lastSignInTime")
                                ?: registrationDate
                            
                            val adminUser = AdminUser(
                                userId = doc.id,
                                email = email,
                                name = name,
                                registrationDate = registrationDate,
                                lastLogin = lastLogin
                            )
                            
                            Log.d("AdminRepository", "Parsed user: ${adminUser.name} (${adminUser.email})")
                            adminUser
                        } catch (e: Exception) {
                            Log.e("AdminRepository", "Error parsing user document ${doc.id}: ${e.message}", e)
                            null
                        }
                    }?.sortedByDescending { it.registrationDate } ?: emptyList()
                    
                    Log.d("AdminRepository", "Sending ${users.size} users")
                    trySend(users)
                }
            
            awaitClose { 
                Log.d("AdminRepository", "Removing users listener")
                listener.remove() 
            }
        } catch (e: Exception) {
            Log.e("AdminRepository", "Error in getUsers: ${e.message}", e)
            trySend(emptyList())
            awaitClose()
        }
    }
    
    // Helper function to manually sync a Firebase Auth user to Firestore
    suspend fun syncAuthUserToFirestore(
        userId: String,
        email: String,
        displayName: String?,
        creationTimestamp: Long,
        lastSignInTimestamp: Long
    ): Result<Unit> {
        return try {
            Log.d("AdminRepository", "Syncing Auth user to Firestore: $email")
            
            // Check if user already exists
            val existingDoc = usersCollection.document(userId).get().await()
            
            if (!existingDoc.exists()) {
                val userData = hashMapOf(
                    "userId" to userId,
                    "email" to email,
                    "name" to (displayName ?: email.substringBefore("@")),
                    "phoneNumber" to "",
                    "photoUrl" to "",
                    "isEmailVerified" to true,
                    "accountStatus" to "active",
                    "userType" to "customer",
                    "totalOrders" to 0,
                    "totalSpent" to 0.0,
                    "createdAt" to creationTimestamp,
                    "lastLoginAt" to lastSignInTimestamp,
                    "lastUpdatedAt" to System.currentTimeMillis()
                )
                
                usersCollection.document(userId).set(userData).await()
                Log.d("AdminRepository", "User synced successfully: $email")
            } else {
                Log.d("AdminRepository", "User already exists in Firestore: $email")
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AdminRepository", "Error syncing user: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun addProduct(product: Product): Result<Unit> {
        return try {
            Log.d("AdminRepository", "Adding product: ${product.title}")
            val productData = hashMapOf(
                "category" to product.category,
                "description" to product.description,
                "id" to product.id,
                "image" to product.image,
                "price" to product.price,
                "rating" to hashMapOf(
                    "count" to product.rating.count,
                    "rate" to product.rating.rate
                ),
                "title" to product.title
            )
            
            productsCollection
                .document(product.id.toString())
                .set(productData)
                .await()
            
            Log.d("AdminRepository", "Product added successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AdminRepository", "Error adding product: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            Log.d("AdminRepository", "Updating product: ${product.title}")
            val productData = hashMapOf(
                "category" to product.category,
                "description" to product.description,
                "id" to product.id,
                "image" to product.image,
                "price" to product.price,
                "rating" to hashMapOf(
                    "count" to product.rating.count,
                    "rate" to product.rating.rate
                ),
                "title" to product.title
            )
            
            productsCollection
                .document(product.id.toString())
                .set(productData)
                .await()
            
            Log.d("AdminRepository", "Product updated successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AdminRepository", "Error updating product: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun deleteProduct(productId: Int): Result<Unit> {
        return try {
            Log.d("AdminRepository", "Deleting product: $productId")
            productsCollection
                .document(productId.toString())
                .delete()
                .await()
            
            Log.d("AdminRepository", "Product deleted successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AdminRepository", "Error deleting product: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit> {
        return try {
            Log.d("AdminRepository", "Updating order status for $orderId to $newStatus")
            ordersCollection
                .document(orderId)
                .update("orderStatus", newStatus)
                .await()
            
            Log.d("AdminRepository", "Order status updated successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AdminRepository", "Error updating order status: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun deleteUser(userId: String): Result<Unit> {
        return try {
            Log.d("AdminRepository", "Deleting user document: $userId")
            usersCollection.document(userId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AdminRepository", "Error deleting user: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteOrder(orderId: String): Result<Unit> {
        return try {
            Log.d("AdminRepository", "Deleting order: $orderId")
            ordersCollection
                .document(orderId)
                .delete()
                .await()
            Log.d("AdminRepository", "Order deleted successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AdminRepository", "Error deleting order: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    fun getActiveUsersCount(): Flow<Int> = callbackFlow {
        // In a real implementation, you would track active users
        // For now, we'll emit a mock value
        Log.d("AdminRepository", "Sending active users count: 42")
        trySend(42)
        awaitClose()
    }
    
    // Test function to manually fetch users once
    suspend fun testFetchUsers(): List<AdminUser> {
        return try {
            Log.d("AdminRepository", "Manually fetching users for test")
            val snapshot = usersCollection.get().await()
            Log.d("AdminRepository", "Received ${snapshot.size()} user documents")
            
            val users = snapshot.documents.mapNotNull { doc ->
                try {
                    Log.d("AdminRepository", "Processing user document: ${doc.id}")
                    // Try to get the most relevant fields
                    val email = doc.getString("email") 
                        ?: doc.getString("userEmail") 
                        ?: "No email provided"
                    
                    val name = doc.getString("name") 
                        ?: doc.getString("displayName") 
                        ?: doc.getString("userName")
                        ?: "Unknown User"
                    
                    val registrationDate = doc.getLong("createdAt") 
                        ?: doc.getLong("registrationDate") 
                        ?: doc.getLong("created_at")
                        ?: System.currentTimeMillis()
                    
                    val lastLogin = doc.getLong("lastLoginAt") 
                        ?: doc.getLong("lastLogin") 
                        ?: doc.getLong("last_login_at")
                        ?: doc.getLong("lastSignInTime")
                        ?: registrationDate
                    
                    AdminUser(
                        userId = doc.id,
                        email = email,
                        name = name,
                        registrationDate = registrationDate,
                        lastLogin = lastLogin
                    )
                } catch (e: Exception) {
                    Log.e("AdminRepository", "Error parsing user document ${doc.id}: ${e.message}", e)
                    null
                }
            }
            
            Log.d("AdminRepository", "Returning ${users.size} users from test fetch")
            users
        } catch (e: Exception) {
            Log.e("AdminRepository", "Error fetching users: ${e.message}", e)
            emptyList()
        }
    }
}

data class AdminOrder(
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

data class AdminUser(
    val userId: String,
    val email: String,
    val name: String,
    val registrationDate: Long,
    val lastLogin: Long
)