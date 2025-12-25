package com.ahmedn.nightmodemax

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class HeadlightReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            startService(context)
        }
    }

    private fun startService(context: Context) {
        val serviceIntent = Intent(context, HeadlightService::class.java)
        context.startForegroundService(serviceIntent)
    }
}
