package com.example.nightmodemax

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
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

    LaunchedEffect(Unit) {
        statusText = getStatusText(context)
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
                statusText = getStatusText(context)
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
                statusText = getStatusText(context)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text("☀️ Disable Night Mode", fontSize = 18.sp, modifier = Modifier.padding(8.dp))
        }

        OutlinedButton(
            onClick = { statusText = getStatusText(context) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🔄 Check Status", fontSize = 18.sp, modifier = Modifier.padding(8.dp))
        }
    }
}

private fun setNightMode(context: Context, enable: Boolean) {
    if (!hasWriteSecureSettingsPermission(context)) {
        showPermissionError(context)
        return
    }

    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
    val uiManagerMode = if (enable) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO

    try {
        uiModeManager.nightMode = uiManagerMode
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
    if (!hasWriteSecureSettingsPermission(context)) {
        return "❌ Permission not granted\n\nRun: adb shell pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"
    }

    return try {
        val currentUiMode = context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
        val currentModeString = if (currentUiMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) "Night" else "Day"

        "✅ Permission granted\n\n" +
                "Current UI mode: $currentModeString"
    } catch (e: Exception) {
        "Error reading status: ${e.message}"
    }
}

private fun hasWriteSecureSettingsPermission(context: Context): Boolean {
    return context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
}

private fun showPermissionError(context: Context) {
    Toast.makeText(
        context,
        "Permission required! Run ADB command.",
        Toast.LENGTH_LONG
    ).show()
}
