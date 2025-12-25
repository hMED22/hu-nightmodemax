package com.ahmedn.nightmodemax

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class HeadlightService : Service() {

    private var receiver: BroadcastReceiver? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundService()
        registerHeadlightReceiver()
    }

    private fun startForegroundService() {
        val channelId = "HeadlightServiceChannel"
        val channel = NotificationChannel(
            channelId,
            "Headlight Monitor Service",
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Night Mode Max")
            .setContentText("Monitoring headlight status...")
            .setSmallIcon(android.R.drawable.ic_menu_day) // Use an appropriate icon
            .build()

        startForeground(1, notification)
    }

    private fun registerHeadlightReceiver() {
        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == "AUTONAVI_STANDARD_BROADCAST_RECV") {
                    val key = "EXTRA_HEADLIGHT_STATE"
                    if (intent.hasExtra(key)) {
                        val headlightState = intent.getIntExtra(key, -1)
                        if (headlightState == 1 || headlightState == 0) {
                            NightModeHelper.setNightMode(context, headlightState == 1)
                        }
                    }
                }
            }
        }
        val filter = IntentFilter("AUTONAVI_STANDARD_BROADCAST_RECV")
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
    }

    override fun onDestroy() {
        super.onDestroy()
        receiver?.let { unregisterReceiver(it) }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }
}
