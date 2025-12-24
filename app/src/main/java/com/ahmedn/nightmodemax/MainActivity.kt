package com.ahmedn.nightmodemax

import android.app.UiModeManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedn.nightmodemax.ui.theme.NightModeMaxTheme

private const val TAG = "NightModeMax"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NightModeMaxTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NightModeScreen()
                }
            }
        }
    }
}

@Composable
fun NightModeScreen() {
    val context = LocalContext.current
    var statusText by remember { mutableStateOf("") }

    // Function to update status text
    fun updateStatus() {
        statusText = getStatusText(context)
    }

    // Effect to register BroadcastReceiver
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val key = "EXTRA_HEADLIGHT_STATE"
                if (intent?.action == "AUTONAVI_STANDARD_BROADCAST_RECV" && intent.hasExtra(key)) {
                    val headlightState = intent.getIntExtra(key, -1)

                    if (headlightState == 1 || headlightState == 0) {
                        setNightMode(context!!, headlightState == 1)
                        updateStatus()
                    } else {
                        Log.w(TAG, "Ignored: Expected Int (0 or 1), got $headlightState (or wrong type)")
                    }
                }
            }
        }

        val filter = IntentFilter("AUTONAVI_STANDARD_BROADCAST_RECV")
        
        context.registerReceiver(receiver, filter)

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    LaunchedEffect(Unit) {
        updateStatus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = statusText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            fontSize = 16.sp
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                setNightMode(context, true)
                updateStatus()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text("🌙 Enable Night Mode", fontSize = 18.sp, modifier = Modifier.padding(8.dp))
        }

        Button(
            onClick = {
                setNightMode(context, false)
                updateStatus()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text("☀️ Disable Night Mode", fontSize = 18.sp, modifier = Modifier.padding(8.dp))
        }

        OutlinedButton(
            onClick = { updateStatus() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🔄 Check Status", fontSize = 18.sp, modifier = Modifier.padding(8.dp))
        }
    }
}

private fun setNightMode(context: Context, enable: Boolean) {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
    val uiManagerMode = if (enable) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO

    try {
        uiModeManager.nightMode = uiManagerMode
        Log.i(TAG, "Night mode " + (if (enable) "enabled" else "disabled"))
    } catch (e: Exception) {
        Log.e(TAG, "Error: ${e.message}", e)
    }
}

private fun getStatusText(context: Context): String {
    return try {
        val currentUiMode = context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
        val currentModeString = if (currentUiMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) "Night" else "Day"

        "Current UI mode: $currentModeString"
    } catch (e: Exception) {
        "Error reading status: ${e.message}"
    }
}
