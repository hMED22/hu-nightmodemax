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
        val OBSERVER_URI: Uri = Uri.withAppendedPath(URI, COLUMN_NAME)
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
                    val nameIndex = it.getColumnIndex("name")
                    val valueIndex = it.getColumnIndex("value")

                    if (nameIndex != -1 && valueIndex != -1) {
                        do {
                            val name = it.getString(nameIndex)
                            if (name == COLUMN_NAME) {
                                val status = it.getInt(valueIndex)
                                Log.d(TAG, "Headlight status: $status")
                                NightModeHelper.setNightMode(context, status == 1)
                                return
                            }
                        } while (it.moveToNext())
                        Log.w(TAG, "Key $COLUMN_NAME not found in provider rows")
                    } else {
                        Log.e(TAG, "Expected columns 'name' and 'value' not found. Available: ${it.columnNames.joinToString()}")
                    }
                } else {
                    Log.w(TAG, "Cursor is empty")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking headlight status", e)
        }
    }
}
