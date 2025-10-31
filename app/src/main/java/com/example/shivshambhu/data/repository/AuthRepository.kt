package com.example.shivshambhu.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    
    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser
    
    fun isUserLoggedIn(): Boolean {
        return currentUser != null
    }
    
    suspend fun signUp(
        email: String,
        password: String,
        displayName: String
    ): Result<FirebaseUser> {
        return try {
            Log.d("AuthRepository", "Starting signup process for $email")
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            
            // Update display name
            user?.let {
                Log.d("AuthRepository", "User created with UID: ${it.uid}")
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(displayName)
                    .build()
                it.updateProfile(profileUpdates).await()
                
                // Save user data to Firestore
                saveUserToFirestore(it, displayName)
            }
            
            if (user != null) {
                Log.d("AuthRepository", "Signup completed successfully for ${user.email}")
                Result.success(user)
            } else {
                Log.e("AuthRepository", "Failed to create user - no user returned")
                Result.failure(Exception("Failed to create user"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Signup failed with exception: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    private suspend fun saveUserToFirestore(user: FirebaseUser, displayName: String) {
        try {
            Log.d("AuthRepository", "Saving user data to Firestore for UID: ${user.uid}")
            val userData = hashMapOf(
                "userId" to user.uid,
                "email" to (user.email ?: ""),
                "name" to displayName,
                "phoneNumber" to (user.phoneNumber ?: ""),
                "photoUrl" to (user.photoUrl?.toString() ?: ""),
                "isEmailVerified" to user.isEmailVerified,
                "accountStatus" to "active",
                "userType" to "customer",
                "totalOrders" to 0,
                "totalSpent" to 0.0,
                "createdAt" to System.currentTimeMillis(),
                "lastLoginAt" to System.currentTimeMillis(),
                "lastUpdatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection("users")
                .document(user.uid)
                .set(userData)
                .await()
            
            Log.d("AuthRepository", "User data saved to Firestore successfully")
        } catch (e: Exception) {
            Log.e("AuthRepository", "Failed to save user to Firestore: ${e.message}", e)
            // Don't rethrow - we don't want to fail the signup process if Firestore save fails
        }
    }
    
    suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
        return try {
            Log.d("AuthRepository", "Starting signin process for $email")
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user
            
            // Update last login time
            user?.let {
                Log.d("AuthRepository", "User signed in with UID: ${it.uid}")
                updateLastLoginTime(it)
            }
            
            if (user != null) {
                Log.d("AuthRepository", "Signin completed successfully for ${user.email}")
                Result.success(user)
            } else {
                Log.e("AuthRepository", "Failed to sign in - no user returned")
                Result.failure(Exception("Failed to sign in"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Signin failed with exception: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    private suspend fun updateLastLoginTime(user: FirebaseUser) {
        try {
            Log.d("AuthRepository", "Updating last login time for UID: ${user.uid}")
            
            // Check if user document exists
            val userDoc = firestore.collection("users")
                .document(user.uid)
                .get()
                .await()
            
            if (userDoc.exists()) {
                // Update existing document
                firestore.collection("users")
                    .document(user.uid)
                    .update(
                        mapOf(
                            "lastLoginAt" to System.currentTimeMillis(),
                            "lastUpdatedAt" to System.currentTimeMillis()
                        )
                    )
                    .await()
                Log.d("AuthRepository", "Last login time updated successfully")
            } else {
                // Create new document for existing user (migration case)
                Log.d("AuthRepository", "User document doesn't exist, creating it")
                val userData = hashMapOf(
                    "userId" to user.uid,
                    "email" to (user.email ?: ""),
                    "name" to (user.displayName ?: "User"),
                    "phoneNumber" to (user.phoneNumber ?: ""),
                    "photoUrl" to (user.photoUrl?.toString() ?: ""),
                    "isEmailVerified" to user.isEmailVerified,
                    "accountStatus" to "active",
                    "userType" to "customer",
                    "totalOrders" to 0,
                    "totalSpent" to 0.0,
                    "createdAt" to System.currentTimeMillis(),
                    "lastLoginAt" to System.currentTimeMillis(),
                    "lastUpdatedAt" to System.currentTimeMillis()
                )
                
                firestore.collection("users")
                    .document(user.uid)
                    .set(userData)
                    .await()
                Log.d("AuthRepository", "User document created successfully")
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Failed to update last login time: ${e.message}", e)
            // Don't rethrow - we don't want to fail the signin process if Firestore update fails
        }
    }
    
    fun signOut() {
        Log.d("AuthRepository", "User signing out")
        firebaseAuth.signOut()
    }
    
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            Log.d("AuthRepository", "Sending password reset email to $email")
            firebaseAuth.sendPasswordResetEmail(email).await()
            Log.d("AuthRepository", "Password reset email sent successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AuthRepository", "Password reset failed with exception: ${e.message}", e)
            Result.failure(e)
        }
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
    
    // Call this to ensure current user is in Firestore (for migration)
    suspend fun syncCurrentUserToFirestore() {
        currentUser?.let { user ->
            try {
                Log.d("AuthRepository", "Syncing current user to Firestore: ${user.uid}")
                val userDoc = firestore.collection("users")
                    .document(user.uid)
                    .get()
                    .await()
                
                if (!userDoc.exists()) {
                    val userData = hashMapOf(
                        "userId" to user.uid,
                        "email" to (user.email ?: ""),
                        "name" to (user.displayName ?: "User"),
                        "phoneNumber" to (user.phoneNumber ?: ""),
                        "photoUrl" to (user.photoUrl?.toString() ?: ""),
                        "isEmailVerified" to user.isEmailVerified,
                        "accountStatus" to "active",
                        "userType" to "customer",
                        "totalOrders" to 0,
                        "totalSpent" to 0.0,
                        "createdAt" to System.currentTimeMillis(),
                        "lastLoginAt" to System.currentTimeMillis(),
                        "lastUpdatedAt" to System.currentTimeMillis()
                    )
                    
                    firestore.collection("users")
                        .document(user.uid)
                        .set(userData)
                        .await()
                    Log.d("AuthRepository", "Current user synced to Firestore successfully")
                } else {
                    Log.d("AuthRepository", "User already exists in Firestore")
                    // Update last login time for existing users
                    firestore.collection("users")
                        .document(user.uid)
                        .update(
                            mapOf(
                                "lastLoginAt" to System.currentTimeMillis(),
                                "lastUpdatedAt" to System.currentTimeMillis()
                            )
                        )
                        .await()
                }
            } catch (e: Exception) {
                Log.e("AuthRepository", "Failed to sync user to Firestore: ${e.message}", e)
            }
        }
    }
}