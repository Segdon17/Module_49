package com.example.module_49

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import androidx.work.ForegroundInfo

object NotificationHelper {
    const val CHANNEL_ID = "weather_channel"
    const val NOTIFICATION_ID = 1001

    fun createForegroundInfo(context: Context, message: String): ForegroundInfo {
        val notification = buildNotification(context, message, ongoing = true)
        return ForegroundInfo(
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC  // Importante para Android 15+
        )
    }

    fun updateNotification(context: Context, message: String, ongoing: Boolean = true) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = buildNotification(context, message, ongoing)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(context: Context, message: String, ongoing: Boolean): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Weather Forecast")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(ongoing)
            .build()
    }
}