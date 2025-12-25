package com.ahmedn.nightmodemax

import android.app.Application
import android.os.Handler
import android.os.Looper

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
            headlightObserver = HeadlightObserver(this, Handler(Looper.getMainLooper()))
            contentResolver.registerContentObserver(
                HeadlightObserver.URI,
                true,
                headlightObserver!!
            )
            // Initial check
            headlightObserver!!.checkHeadlightStatus()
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
