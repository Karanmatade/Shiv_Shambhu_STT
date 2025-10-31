package com.example.bazaaro_admin.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    
    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser
    
    fun isUserLoggedIn(): Boolean {
        return currentUser != null
    }
    
    suspend fun adminSignIn(email: String, password: String): Result<FirebaseUser> {
        return try {
            println("Attempting to sign in with email: $email")
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user
            
            if (user != null) {
                println("Authentication successful for user: ${user.email}, UID: ${user.uid}")
                // Check if user is an admin by checking the admins collection
                val adminDoc = firestore.collection("admins")
                    .document(user.uid)
                    .get()
                    .await()
                
                println("Checking admin document for UID: ${user.uid}")
                println("Admin document exists: ${adminDoc.exists()}")
                
                if (adminDoc.exists()) {
                    val isActive = adminDoc.getBoolean("isActive") ?: true
                    val role = adminDoc.getString("role") ?: "admin"
                    
                    if (!isActive) {
                        println("Admin account is deactivated")
                        firebaseAuth.signOut()
                        return Result.failure(Exception("Admin account is deactivated"))
                    }
                    
                    // Update last login time
                    firestore.collection("admins")
                        .document(user.uid)
                        .update(
                            mapOf(
                                "lastLoginAt" to System.currentTimeMillis(),
                                "lastLoginIP" to "N/A" // You can add IP tracking if needed
                            )
                        )
                        .await()
                    
                    println("User is authorized as admin with role: $role")
                    return Result.success(user)
                } else {
                    println("User is not authorized as admin")
                    // Sign out if not an admin
                    firebaseAuth.signOut()
                    return Result.failure(Exception("User is not authorized as admin"))
                }
            } else {
                println("Failed to sign in - no user returned")
                return Result.failure(Exception("Failed to sign in"))
            }
        } catch (e: Exception) {
            println("Exception during sign in: ${e.message}")
            e.printStackTrace()
            // Make sure to sign out on any authentication error
            firebaseAuth.signOut()
            Result.failure(e)
        }
    }
    
    suspend fun getAdminInfo(): AdminInfo? {
        return try {
            val user = currentUser ?: return null
            val adminDoc = firestore.collection("admins")
                .document(user.uid)
                .get()
                .await()
            
            if (adminDoc.exists()) {
                AdminInfo(
                    uid = user.uid,
                    email = adminDoc.getString("email") ?: user.email ?: "",
                    name = adminDoc.getString("name") ?: user.displayName ?: "Admin",
                    role = adminDoc.getString("role") ?: "admin",
                    isActive = adminDoc.getBoolean("isActive") ?: true,
                    createdAt = adminDoc.getLong("createdAt") ?: 0L,
                    lastLoginAt = adminDoc.getLong("lastLoginAt") ?: 0L
                )
            } else {
                null
            }
        } catch (e: Exception) {
            println("Error fetching admin info: ${e.message}")
            null
        }
    }
    
    fun signOut() {
        firebaseAuth.signOut()
    }
    
    fun getUserDisplayName(): String {
        return currentUser?.displayName ?: ""
    }
    
    fun getUserEmail(): String {
        return currentUser?.email ?: ""
    }
    
    fun getUserId(): String {
        return currentUser?.uid ?: ""
    }
}

data class AdminInfo(
    val uid: String,
    val email: String,
    val name: String,
    val role: String,
    val isActive: Boolean,
    val createdAt: Long,
    val lastLoginAt: Long
)