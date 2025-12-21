package com.example.nightmodemax

import android.app.UiModeManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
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
import androidx.core.content.ContextCompat
import com.example.nightmodemax.ui.theme.NightModeMaxTheme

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
                if (intent?.action == "AUTONAVI_STANDARD_BROADCAST_RECV") {
                    // "EXTRA_HEADLIGHT_STATE", !z3 -> so if true, headlights are on (Night Mode?)
                    // The snippet says: intent.putExtra("EXTRA_HEADLIGHT_STATE", !z3);
                    // It's ambiguous what !z3 means without context, but usually:
                    // Headlight state TRUE = Night Mode ON
                    // Headlight state FALSE = Night Mode OFF
                    
                    // We'll assume the boolean value directly maps to "Night Mode Enabled"
                    val isHeadlightOn = intent.getBooleanExtra("EXTRA_HEADLIGHT_STATE", false)
                    
                    // Optional: Check KEY_TYPE if needed, snippet has 10017
                    // val keyType = intent.getIntExtra("KEY_TYPE", -1)
                    
                    setNightMode(context!!, isHeadlightOn)
                    updateStatus()
                    
                    Toast.makeText(context, "Received Headlight State: $isHeadlightOn", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val filter = IntentFilter("AUTONAVI_STANDARD_BROADCAST_RECV")
        
        // Register receiver with appropriate flags for Android 14+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }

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
        // Only show toast if triggered manually to avoid spamming from broadcast? 
        // Keeping it for now as per previous logic.
        Toast.makeText(
            context,
            "Night mode " + (if (enable) "enabled" else "disabled"),
            Toast.LENGTH_SHORT
        ).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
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
