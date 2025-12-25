package com.ahmedn.nightmodemax

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Boot completed received. App process started.")
            // The Application class (NightModeMaxApp) is initialized automatically,
            // so we don't need to do anything specific here.
        }
    }
}
