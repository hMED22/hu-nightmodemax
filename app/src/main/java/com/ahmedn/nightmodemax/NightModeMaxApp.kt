package com.ahmedn.nightmodemax

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log

class NightModeMaxApp : Application() {

    private var headlightObserver: HeadlightObserver? = null

    override fun onCreate() {
        super.onCreate()
        
        // Check if monitoring should be enabled on startup
        if (NightModeHelper.isReceiverEnabled(this)) {
            startMonitoring()
        }
    }

    fun startMonitoring() {
        if (headlightObserver == null) {
            try {
                // Verify if the provider exists before registering
                val providerClient = contentResolver.acquireContentProviderClient(HeadlightObserver.URI)
                if (providerClient != null) {
                    providerClient.close()
                    
                    headlightObserver = HeadlightObserver(this, Handler(Looper.getMainLooper()))
                    contentResolver.registerContentObserver(
                        HeadlightObserver.OBSERVER_URI,
                        false,
                        headlightObserver!!
                    )
                    // Initial check
                    headlightObserver!!.checkHeadlightStatus()
                    NightModeHelper.isProviderMissing = false
                } else {
                    Log.e("NightModeMaxApp", "Provider not found: ${HeadlightObserver.URI}")
                    NightModeHelper.isProviderMissing = true
                }
            } catch (e: SecurityException) {
                Log.e("NightModeMaxApp", "Security exception accessing provider: ${e.message}")
                NightModeHelper.isProviderMissing = true
            } catch (e: Exception) {
                Log.e("NightModeMaxApp", "Error registering observer: ${e.message}")
                NightModeHelper.isProviderMissing = true
            }
        }
    }

    fun stopMonitoring() {
        headlightObserver?.let {
            contentResolver.unregisterContentObserver(it)
            headlightObserver = null
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        stopMonitoring()
    }
}
