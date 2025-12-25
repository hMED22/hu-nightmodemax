package com.ahmedn.nightmodemax

import android.app.UiModeManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object NightModeHelper {
    private const val TAG = "NightModeMax"

    // Track if the provider is missing to show a warning in the UI
    var isProviderMissing by mutableStateOf(false)

    fun setNightMode(context: Context, enable: Boolean) {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        val uiManagerMode = if (enable) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO

        try {
            uiModeManager.nightMode = uiManagerMode
            Log.i(TAG, "Night mode " + (if (enable) "enabled" else "disabled"))
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}", e)
        }
    }

    fun setReceiverEnabled(context: Context, enabled: Boolean) {
        val componentName = ComponentName(context, BootReceiver::class.java)
        val pm = context.packageManager
        val newState = if (enabled)
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        else
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED

        try {
            // Toggle the Boot Receiver
            pm.setComponentEnabledSetting(
                componentName,
                newState,
                PackageManager.DONT_KILL_APP
            )
            Log.i(TAG, "Receiver component " + (if (enabled) "enabled" else "disabled"))

            // Start or Stop the Monitoring
            val app = context.applicationContext as? NightModeMaxApp
            if (app != null) {
                if (enabled) {
                    app.startMonitoring()
                } else {
                    app.stopMonitoring()
                }
            } else {
                Log.e(TAG, "Application context is not NightModeMaxApp")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error toggling receiver: ${e.message}", e)
        }
    }

    fun isReceiverEnabled(context: Context): Boolean {
        val componentName = ComponentName(context, BootReceiver::class.java)
        val pm = context.packageManager
        val setting = pm.getComponentEnabledSetting(componentName)
        return setting == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                setting == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
    }
}
