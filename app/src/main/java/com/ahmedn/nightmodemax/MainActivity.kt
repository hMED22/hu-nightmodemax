package com.ahmedn.nightmodemax

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedn.nightmodemax.ui.theme.NightModeMaxTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Ensure service is running if enabled
        if (NightModeHelper.isReceiverEnabled(this)) {
            NightModeHelper.setReceiverEnabled(this, true)
        }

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
    var isReceiverEnabled by remember { mutableStateOf(NightModeHelper.isReceiverEnabled(context)) }

    // Function to update status text
    fun updateStatus() {
        statusText = getStatusText(context)
        isReceiverEnabled = NightModeHelper.isReceiverEnabled(context)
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
        if (NightModeHelper.isProviderMissing) {
             Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = "⚠️ Warning: Content Provider not found on this device. Auto-switch feature will not work.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    
        Text(
            text = statusText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            fontSize = 16.sp
        )

        Text(
            text = "Receiver is " + if (isReceiverEnabled) "Enabled" else "Disabled",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            fontSize = 16.sp,
            color = if (isReceiverEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                NightModeHelper.setNightMode(context, true)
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
                NightModeHelper.setNightMode(context, false)
                updateStatus()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text("☀️ Disable Night Mode", fontSize = 18.sp, modifier = Modifier.padding(8.dp))
        }

        OutlinedButton(
            onClick = {
                val newState = !isReceiverEnabled
                NightModeHelper.setReceiverEnabled(context, newState)
                updateStatus()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = if (isReceiverEnabled) "🚫 Disable Auto-Switch" else "✅ Enable Auto-Switch",
                fontSize = 18.sp,
                modifier = Modifier.padding(8.dp)
            )
        }

        OutlinedButton(
            onClick = { updateStatus() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🔄 Check Status", fontSize = 18.sp, modifier = Modifier.padding(8.dp))
        }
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
