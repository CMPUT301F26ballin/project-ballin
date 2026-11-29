package com.example.project_ballin.pushnotifications


import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.project_ballin.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage


/**
 * the class for push notifications, not to be confused with notification which will prob end up being for in app
 * notifcations. there may have been a way to use the same class but its already being used in other places
 * and I don't wanna break it before the deadline
 */
class PushNotification():
    FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        if (currentUserId != null) {
            FirebaseFirestore.getInstance()
                .collection("Entrants")
                .document(currentUserId)
                .update("fcmToken", token)
        }
    }
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
    }

}
