package com.example.shivshambhu.app.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.shivshambhu.R
import com.example.shivshambhu.app.MainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "FCMService"
        private const val CHANNEL_ID = "shivshambhu_notifications"
        private const val CHANNEL_NAME = "ShivShambhu Notifications"
        private const val CHANNEL_DESCRIPTION = "Notifications for orders, offers, and updates"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed FCM token: $token")
        
        // TODO: Send token to your server
        // This is where you would typically send the token to your backend
        // to associate it with the user's account for targeted notifications
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        
        Log.d(TAG, "From: ${message.from}")

        // Check if message contains a notification payload
        message.notification?.let { notification ->
            val title = notification.title ?: "Bazaaro"
            val body = notification.body ?: ""
            val imageUrl = notification.imageUrl?.toString()
            
            showNotification(title, body, imageUrl, message.data)
        }

        // Check if message contains a data payload
        if (message.data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: ${message.data}")
            handleDataPayload(message.data)
        }
    }

    private fun handleDataPayload(data: Map<String, String>) {
        // Handle different notification types
        when (data["type"]) {
            "order_update" -> {
                val orderId = data["order_id"]
                val status = data["status"]
                showNotification(
                    "Order Update",
                    "Your order #$orderId is now $status",
                    data = data
                )
            }
            "price_drop" -> {
                val productName = data["product_name"]
                val newPrice = data["new_price"]
                showNotification(
                    "Price Drop Alert! 🎉",
                    "$productName is now only ₹$newPrice",
                    data = data
                )
            }
            "offer" -> {
                val offerTitle = data["offer_title"]
                val discount = data["discount"]
                showNotification(
                    offerTitle ?: "Special Offer!",
                    "Get $discount% off on your favorite items",
                    data = data
                )
            }
            "cart_reminder" -> {
                showNotification(
                    "Don't forget your cart! 🛒",
                    "You have items waiting in your cart",
                    data = data
                )
            }
            else -> {
                // Generic notification
                val title = data["title"] ?: "Bazaaro"
                val body = data["body"] ?: "You have a new notification"
                showNotification(title, body, data = data)
            }
        }
    }

    private fun showNotification(
        title: String,
        body: String,
        imageUrl: String? = null,
        data: Map<String, String> = emptyMap()
    ) {
        createNotificationChannel()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            
            // Add navigation data if available
            data["screen"]?.let { screen ->
                putExtra("navigate_to", screen)
                data["id"]?.let { id ->
                    putExtra("item_id", id)
                }
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))

        // Add large image if URL provided
        // Note: For production, you'd want to load this asynchronously
        // using a library like Glide or Coil

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
