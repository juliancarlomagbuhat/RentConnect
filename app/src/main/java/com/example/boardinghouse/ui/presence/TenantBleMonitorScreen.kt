
package com.example.boardinghouse.ui.presence

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.boardinghouse.core.ble.TenantPresenceMonitoringService
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private val MonitorTeal = Color(0xFF11796F)
private val MonitorIvory = Color(0xFFFFFBF3)
private val MonitorDark = Color(0xFF292524)
private val MonitorSecondary = Color(0xFF625D57)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantBleMonitorScreen(
    onBack: () -> Unit,
    onRegisterDevice: () -> Unit = {},
    viewModel: TenantBleMonitorViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val prefs = remember {
        context.getSharedPreferences(
            TenantPresenceMonitoringService.PREFS,
            Context.MODE_PRIVATE
        )
    }

    var registered by remember {
        mutableStateOf(
            prefs.getBoolean(
                TenantPresenceMonitoringService.KEY_DEVICE_REGISTERED,
                false
            )
        )
    }

    var serviceEnabled by remember {
        mutableStateOf(
            prefs.getBoolean(
                TenantPresenceMonitoringService.KEY_ENABLED,
                false
            )
        )
    }

    var statusMessage by remember {
        mutableStateOf("Monitoring is controlled from this screen.")
    }

    val permissions = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_SCAN)
                add(Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {
            val required = permissions
                .filterNot {
                    it == Manifest.permission.POST_NOTIFICATIONS
                }
                .all {
                    ContextCompat.checkSelfPermission(
                        context,
                        it
                    ) == PackageManager.PERMISSION_GRANTED
                }

            if (required) {
                state.houseId?.let { houseId ->
                    TenantPresenceMonitoringService.start(
                        context,
                        houseId
                    )

                    serviceEnabled = true
                    statusMessage =
                        "Background monitoring started. You can leave this screen."
                }
            } else {
                statusMessage =
                    "Bluetooth permissions are required. Enable them in Android Settings."
            }
        }

    DisposableEffect(lifecycleOwner, context) {
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                registered = prefs.getBoolean(
                    TenantPresenceMonitoringService.KEY_DEVICE_REGISTERED,
                    false
                )

                serviceEnabled = prefs.getBoolean(
                    TenantPresenceMonitoringService.KEY_ENABLED,
                    false
                )
            }
        }

        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(
                c: Context?,
                i: android.content.Intent?
            ) {
                serviceEnabled = prefs.getBoolean(
                    TenantPresenceMonitoringService.KEY_ENABLED,
                    false
                )

                registered = prefs.getBoolean(
                    TenantPresenceMonitoringService.KEY_DEVICE_REGISTERED,
                    false
                )
            }
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(
                TenantPresenceMonitoringService.ACTION_UI_REFRESH
            ),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            runCatching {
                context.unregisterReceiver(receiver)
            }
        }
    }

    Scaffold(
        containerColor = MonitorIvory,
        topBar = {
            BoxWithConstraints {
                // Same responsive TopAppBar margin as the other interfaces.
                val horizontalPadding =
                    if (maxWidth >= 600.dp) 36.dp else 20.dp

                TopAppBar(
                    modifier = Modifier.padding(
                        horizontal = horizontalPadding - 16.dp
                    ),
                    title = {
                        Text(
                            text = "Device & Presence Monitoring",
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = MonitorDark
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MonitorTeal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MonitorIvory,
                        titleContentColor = MonitorDark
                    )
                )
            }
        }
    ) { padding ->

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Match Tenant Management and Inquiry Details.
            val horizontalPadding =
                if (maxWidth >= 600.dp) 36.dp else 20.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPadding)
                    .padding(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        if (!registered) {

                            Text(
                                text = "Register your device first",
                                style = MaterialTheme.typography.titleLarge,
                                color = MonitorDark
                            )

                            Text(
                                text = "Your phone has not been registered yet. Ask your landlord to generate an enrollment QR code, then scan it to link this phone to your boarding house.",
                                color = MonitorSecondary
                            )

                            Button(
                                onClick = onRegisterDevice,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MonitorTeal
                                )
                            ) {
                                Text("Register device using QR code")
                            }

                        } else {

                            Text(
                                text = "Device registered",
                                style = MaterialTheme.typography.titleLarge,
                                color = MonitorTeal
                            )

                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = if (serviceEnabled) {
                                    Color(0xFFE6F2F0)
                                } else {
                                    Color(0xFFF1F5F9)
                                }
                            ) {
                                Text(
                                    text = if (serviceEnabled) {
                                        "Monitoring is ON"
                                    } else {
                                        "Monitoring is OFF"
                                    },
                                    modifier = Modifier.padding(
                                        horizontal = 14.dp,
                                        vertical = 8.dp
                                    ),
                                    color = if (serviceEnabled) {
                                        MonitorTeal
                                    } else {
                                        Color(0xFF475569)
                                    }
                                )
                            }

                            Button(
                                onClick = {
                                    if (serviceEnabled) {

                                        TenantPresenceMonitoringService.stop(
                                            context
                                        )

                                        serviceEnabled = false
                                        statusMessage =
                                            "Stop requested. The monitoring service is shutting down."

                                    } else {

                                        val missing = permissions.filter {
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                it
                                            ) != PackageManager.PERMISSION_GRANTED
                                        }

                                        if (missing.isNotEmpty()) {
                                            permissionLauncher.launch(
                                                missing.toTypedArray()
                                            )
                                        } else {
                                            state.houseId?.let { houseId ->

                                                TenantPresenceMonitoringService.start(
                                                    context,
                                                    houseId
                                                )

                                                serviceEnabled = true
                                                statusMessage =
                                                    "Background monitoring started. You can leave this screen."

                                            } ?: run {
                                                statusMessage =
                                                    "Unable to find your boarding house. Please try again."
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (serviceEnabled) {
                                        Color(0xFFB42318)
                                    } else {
                                        MonitorTeal
                                    }
                                ),
                                enabled = !state.isLoading
                            ) {
                                Text(
                                    text = if (serviceEnabled) {
                                        "Stop Monitoring"
                                    } else {
                                        "Start Monitoring"
                                    },
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Text(
                            text = statusMessage,
                            color = MonitorSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                if (state.isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                state.errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = Color(0xFFB42318)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}
