package com.example.shivshambhu.utils

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * One-time helper to migrate existing Firebase Auth users to Firestore
 * This ensures all users appear in the admin app
 */
object UserMigrationHelper {
    
    /**
     * Syncs the currently logged-in user to Firestore
     * Call this once when the app starts to ensure the user is in Firestore
     */
    suspend fun syncCurrentUserToFirestore(
        auth: FirebaseAuth,
        firestore: FirebaseFirestore
    ): Result<Unit> {
        return try {
            val currentUser = auth.currentUser
            
            if (currentUser == null) {
                Log.d("UserMigration", "No user logged in, skipping sync")
                return Result.success(Unit)
            }
            
            Log.d("UserMigration", "Syncing user: ${currentUser.email}")
            
            // Check if user document already exists
            val userDoc = firestore.collection("users")
                .document(currentUser.uid)
                .get()
                .await()
            
            if (userDoc.exists()) {
                Log.d("UserMigration", "User already exists in Firestore, updating last login")
                // Update last login time
                firestore.collection("users")
                    .document(currentUser.uid)
                    .update("lastLoginAt", System.currentTimeMillis())
                    .await()
            } else {
                Log.d("UserMigration", "Creating new Firestore document for user")
                // Create new document
                val userData = hashMapOf(
                    "userId" to currentUser.uid,
                    "email" to (currentUser.email ?: ""),
                    "name" to (currentUser.displayName ?: "User"),
                    "createdAt" to (currentUser.metadata?.creationTimestamp ?: System.currentTimeMillis()),
                    "lastLoginAt" to System.currentTimeMillis()
                )
                
                firestore.collection("users")
                    .document(currentUser.uid)
                    .set(userData)
                    .await()
                
                Log.d("UserMigration", "User synced successfully: ${currentUser.email}")
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserMigration", "Failed to sync user: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Gets user info for display
     */
    fun getCurrentUserInfo(auth: FirebaseAuth): UserInfo? {
        val user = auth.currentUser ?: return null
        return UserInfo(
            uid = user.uid,
            email = user.email ?: "",
            displayName = user.displayName ?: "User",
            createdAt = user.metadata?.creationTimestamp ?: 0L,
            lastSignIn = user.metadata?.lastSignInTimestamp ?: 0L
        )
    }
}

data class UserInfo(
    val uid: String,
    val email: String,
    val displayName: String,
    val createdAt: Long,
    val lastSignIn: Long
)
