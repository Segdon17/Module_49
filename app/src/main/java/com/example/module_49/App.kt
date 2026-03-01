package com.example.module_49

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NotificationHelper.CHANNEL_ID,
                "Weather Channel",
                NotificationManager.IMPORTANCE_LOW // Para ongoing no queremos sonido fuerte
            ).apply {
                description = "Channel for weather forecast notifications"
                setSound(null, null) // Sin sonido para no molestar
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
}