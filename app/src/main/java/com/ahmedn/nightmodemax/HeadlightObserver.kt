package com.ahmedn.nightmodemax

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.util.Log
import androidx.core.net.toUri

class HeadlightObserver(private val context: Context, handler: Handler) : ContentObserver(handler) {

    companion object {
        val URI: Uri = "content://com.carocean.status.provider/sys".toUri()
        const val COLUMN_NAME = "SYS_LIGHT_CHECK"
        private const val TAG = "HeadlightObserver"
    }

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)
        checkHeadlightStatus()
    }

    fun checkHeadlightStatus() {
        try {
            val cursor = context.contentResolver.query(URI, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val columnIndex = it.getColumnIndex(COLUMN_NAME)
                    if (columnIndex != -1) {
                        val status = it.getInt(columnIndex)
                        Log.d(TAG, "Headlight status: $status")
                        NightModeHelper.setNightMode(context, status == 1)
                    } else {
                        Log.w(TAG, "Column $COLUMN_NAME not found")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking headlight status", e)
        }
    }
}
