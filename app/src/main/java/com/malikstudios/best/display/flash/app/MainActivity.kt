package com.malikstudios.best.display.flash.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.malikstudios.best.display.flash.app.data.SettingsPreferences
import com.malikstudios.best.display.flash.app.service.FlashOverlayService
import com.malikstudios.best.display.flash.app.ui.navigation.NavGraph
import com.malikstudios.best.display.flash.app.ui.theme.InDisplayFlashTheme
import com.malikstudios.best.display.flash.app.ui.viewmodel.FlashViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FlashViewModel by viewModels()

    private val overlayPermissionGranted = mutableStateOf(false)

    private val overlayRemovedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == FlashOverlayService.ACTION_OVERLAY_REMOVED) {
                viewModel.stopFlashFromOverlay()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SettingsPreferences.init(this)
        enableEdgeToEdge()
        updateOverlayPermissionState()
        val filter = IntentFilter(FlashOverlayService.ACTION_OVERLAY_REMOVED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(overlayRemovedReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(overlayRemovedReceiver, filter)
        }
        setContent {
            InDisplayFlashTheme {
                if (!overlayPermissionGranted.value) {
                    OverlayPermissionPopup(
                        onContinue = {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")
                            )
                            startActivity(intent)
                        }
                    )
                } else {
                    val navController = rememberNavController()
                    NavGraph(navController = navController, viewModel = viewModel)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(overlayRemovedReceiver)
        } catch (e: Exception) { }
    }

    override fun onResume() {
        super.onResume()
        updateOverlayPermissionState()
    }

    private fun updateOverlayPermissionState() {
        overlayPermissionGranted.value = Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
            Settings.canDrawOverlays(this)
    }
}

@androidx.compose.runtime.Composable
private fun OverlayPermissionPopup(onContinue: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Overlay Permission") },
            text = {
                Text(
                    "To continue with this app please provide overlay permission so that we can show an in-display flash for you."
                )
            },
            confirmButton = {
                Button(onClick = onContinue) {
                    Text("Continue")
                }
            }
        )
    }
}
