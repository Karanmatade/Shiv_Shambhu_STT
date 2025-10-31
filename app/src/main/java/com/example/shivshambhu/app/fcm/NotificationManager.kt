package com.example.shivshambhu.app.fcm

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationManager @Inject constructor() {

    companion object {
        private const val TAG = "NotificationManager"
    }

    /**
     * Get the current FCM token
     */
    suspend fun getFCMToken(): Result<String> {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            Log.d(TAG, "FCM Token retrieved: $token")
            Result.success(token)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get FCM token", e)
            Result.failure(e)
        }
    }

    /**
     * Subscribe to a topic for targeted notifications
     */
    suspend fun subscribeToTopic(topic: String): Result<Unit> {
        return try {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
            Log.d(TAG, "Subscribed to topic: $topic")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to subscribe to topic: $topic", e)
            Result.failure(e)
        }
    }

    /**
     * Unsubscribe from a topic
     */
    suspend fun unsubscribeFromTopic(topic: String): Result<Unit> {
        return try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
            Log.d(TAG, "Unsubscribed from topic: $topic")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to unsubscribe from topic: $topic", e)
            Result.failure(e)
        }
    }

    /**
     * Subscribe to default topics based on user preferences
     */
    suspend fun subscribeToDefaultTopics() {
        subscribeToTopic("all_users")
        subscribeToTopic("android_users")
        subscribeToTopic("offers")
    }

    /**
     * Subscribe to category-specific topics
     */
    suspend fun subscribeToCategoryTopic(category: String) {
        val normalizedCategory = category.lowercase().replace(" ", "_")
        subscribeToTopic("category_$normalizedCategory")
    }

    /**
     * Unsubscribe from category topic
     */
    suspend fun unsubscribeFromCategoryTopic(category: String) {
        val normalizedCategory = category.lowercase().replace(" ", "_")
        unsubscribeFromTopic("category_$normalizedCategory")
    }
}

/**
 * Notification types for handling different notification scenarios
 */
enum class NotificationType {
    ORDER_UPDATE,
    PRICE_DROP,
    OFFER,
    CART_REMINDER,
    NEW_ARRIVAL,
    BACK_IN_STOCK,
    DELIVERY_UPDATE,
    GENERIC
}

/**
 * Data class for notification data
 */
data class NotificationData(
    val type: NotificationType,
    val title: String,
    val body: String,
    val imageUrl: String? = null,
    val screen: String? = null,
    val itemId: String? = null,
    val additionalData: Map<String, String> = emptyMap()
)
