package com.example.project_ballin

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import coil3.Uri
import com.google.api.Context
import kotlin.jvm.java

/**
 * A class that builds and send out a notification
 *
 * Sources:
 * Title: Create a notification
 * Author: Android
 * Last Updated: 2026-11-18
 * https://developer.android.com/develop/ui/compose/notifications/create-notification
 *
 * Title: Notification runtime permission
 * Author: Android
 * Last Updated: 2026-10-28
 * https://developer.android.com/develop/ui/compose/notifications/notification-permission
 * */

class NotificationBuilder {

    /**
     * Builds a notification Builder and returns it
     *
     * @param title: The notification's title
     * @param content: The notification's content,
     * @param channelID: The ID of the notification channel
     * @return a Notification Compat Builder
     *
     * */

    @Composable
    fun BuildNotif(title: String, content: String, channelID: String): NotificationCompat.Builder{

        val builder = NotificationCompat.Builder(LocalContext.current, channelID)
            .setSmallIcon(com.google.maps.android.ktx.R.drawable.common_google_signin_btn_icon_light)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)


        return builder
    }

    /**
     * Opens a channel for notifications
     * @param context: the composable context for the channel
     * @param channelID; the ID of the channel
     *
     * */

    @Composable
    fun CreateNotifChannel(context: android.content.Context, channelID: String){
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val name = context.getString(com.google.maps.android.compose.R.string.common_google_play_services_notification_channel_name)
            val descriptionText = "Default Description"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelID, name, importance).apply {
                description = descriptionText
            }

            val notificationManager: NotificationManager =
                context.getSystemService(NotificationManager::class.java) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Creates and sends out a notification using the builder
     * @param notifID the ID of the notification
     * @param context: the composable context of the notification
     * @param builder: the builder object that creates the notification
     *
     * */

    @Composable
    fun Notify(notifID: Int, context: android.content.Context = LocalContext.current, builder: NotificationCompat.Builder){
        with(NotificationManagerCompat.from(context)) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                return@with
            }
            // notificationId is a unique int for each notification that you must define.
            notify(notifID, builder.build())
        }
    }

}