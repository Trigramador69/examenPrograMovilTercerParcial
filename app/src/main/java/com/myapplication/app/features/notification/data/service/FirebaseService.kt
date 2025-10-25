package com.myapplication.app.features.notification.data.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.myapplication.app.MainActivity
import com.myapplication.app.R
import kotlin.collections.component1
import kotlin.collections.component2

class FirebaseService : FirebaseMessagingService() {
    companion object {
        const val TAG = "FirebaseService"
        private const val PENDING_INTENT_REQUEST_CODE = 12345
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "Mensaje recibido: ${remoteMessage.data}")

        val data = remoteMessage.data

        data.forEach { (key, value) ->
            Log.d(TAG, "Data: $key = $value")
        }

        showNotification(remoteMessage, data)
    }

    private fun showNotification(remoteMessage: RemoteMessage, data: Map<String, String>) {
        createNotificationChannel()

        val title = remoteMessage.notification?.title ?: getString(R.string.app_name)
        val body = remoteMessage.notification?.body ?: ""

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK

            putExtra("navigateTo", data["navigateTo"])
            putExtra("click_action", data["click_action"])

            data["deep_link"]?.let { deepLink ->
                this.data = android.net.Uri.parse(deepLink)
                action = Intent.ACTION_VIEW
            }

            Log.d(TAG, "Intent creado - navigateTo: ${data["navigateTo"]}, click_action: ${data["click_action"]}")
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            PENDING_INTENT_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, "default_channel")
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(generateNotificationId(), notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "default_channel",
                "Notificaciones principales",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para notificaciones principales"
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    private fun generateRequestCode(): Int {
        return System.currentTimeMillis().toInt() and 0xffff
    }
    private fun generateNotificationId(): Int {
        return System.currentTimeMillis().toInt() and 0xffff
    }
}