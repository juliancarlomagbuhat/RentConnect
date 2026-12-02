package com.example.boardinghouse.ui.presence

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.boardinghouse.core.ble.BleBeaconController
import com.example.boardinghouse.core.ble.BleBeaconService
import androidx.compose.ui.graphics.Color

@Composable
fun BeaconSetupCard(houseId: String) {
    val context = LocalContext.current
    var status by remember { mutableStateOf(BleBeaconController.status(context).first) }
    var message by remember { mutableStateOf(BleBeaconController.status(context).second) }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    fun refreshStatus() {
        val latest = BleBeaconController.status(context)
        status = latest.first
        message = latest.second
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == BleBeaconService.ACTION_STATUS_CHANGED) {
                    status = intent.getStringExtra(BleBeaconService.EXTRA_STATUS)
                        ?: BleBeaconService.STATUS_ERROR
                    message = intent.getStringExtra(BleBeaconService.EXTRA_MESSAGE)
                }
            }
        }
        val filter = IntentFilter(BleBeaconService.ACTION_STATUS_CHANGED)
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = results.values.all { it }
        if (allGranted) {
            permissionMessage = null
            runCatching { BleBeaconController.start(context, houseId) }
                .onFailure { permissionMessage = it.message ?: "Unable to start beacon service." }
            refreshStatus()
        } else {
            permissionMessage = "Bluetooth permissions are required to broadcast the boarding-house beacon."
        }
    }

    LaunchedEffect(Unit) { refreshStatus() }

    val isRunning = status == BleBeaconService.STATUS_RUNNING
    val isStarting = status == BleBeaconService.STATUS_STARTING
    val isConfigured = status == BleBeaconService.STATUS_RUNNING ||
            status == BleBeaconService.STATUS_STARTING ||
            (status == BleBeaconService.STATUS_ERROR && message != null)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Boarding-house BLE beacon", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = when (status) {
                        BleBeaconService.STATUS_RUNNING -> "● Beacon broadcasting"
                        BleBeaconService.STATUS_STARTING -> "● Starting beacon…"
                        BleBeaconService.STATUS_ERROR -> "● Beacon needs attention"
                        BleBeaconService.STATUS_STOPPED -> "● Beacon stopped"
                        else -> "● This device is not configured as the beacon"
                    },
                    modifier = Modifier.weight(1f),
                    color = when (status) {
                        BleBeaconService.STATUS_RUNNING -> Color(0xFF15803D)
                        BleBeaconService.STATUS_ERROR -> Color(0xFFB45309)
                        else -> Color(0xFF6B7280)
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (!message.isNullOrBlank()) {
                Text(message.orEmpty(), color = Color(0xFFB45309), fontSize = 12.sp)
            }
            if (!permissionMessage.isNullOrBlank()) {
                Text(permissionMessage.orEmpty(), color = Color(0xFFB91C1C), fontSize = 12.sp)
            }
            if (isRunning || isStarting) {
                OutlinedButton(
                    onClick = {
                        BleBeaconController.stop(context)
                        status = BleBeaconService.STATUS_STOPPED
                        message = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Stop beacon on this tablet") }
            } else {
                Button(
                    onClick = {
                        val requiredPermissions = if (Build.VERSION.SDK_INT >= 31) {
                            arrayOf(
                                Manifest.permission.BLUETOOTH_ADVERTISE,
                                Manifest.permission.BLUETOOTH_CONNECT
                            )
                        } else emptyArray()

                        val missing = requiredPermissions.filter {
                            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
                        }
                        if (missing.isEmpty()) {
                            runCatching { BleBeaconController.start(context, houseId) }
                                .onFailure { permissionMessage = it.message ?: "Unable to start beacon service." }
                            refreshStatus()
                        } else {
                            permissionLauncher.launch(missing.toTypedArray())
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF11796F))
                ) {
                    Text(if (isConfigured) "Retry beacon" else "Set up this tablet as beacon")
                }
            }
        }
    }
}
