package com.example.boardinghouse.core.ble

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.ParcelUuid
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.boardinghouse.MainActivity
import com.example.boardinghouse.data.presence.TenantBlePresenceRepository
import com.example.boardinghouse.data.presence.TenantPresenceStateRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

class TenantPresenceMonitoringService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var stateRepository: TenantPresenceStateRepository
    private lateinit var detectionRepository: TenantBlePresenceRepository
    private var scanCallback: ScanCallback? = null
    private var houseId: String? = null
    private val lastReportAt = AtomicLong(0L)

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != BluetoothAdapter.ACTION_STATE_CHANGED) return
            val enabled = runCatching { bluetoothAdapter()?.isEnabled == true }.getOrDefault(false)
            if (!enabled) {
                stopBleScan()
                updateServerState("bluetooth_off", false)
                updateNotification("Bluetooth is off. Turn it on to resume monitoring.")
            } else {
                updateServerState("monitoring", true)
                startBleScan()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        stateRepository = TenantPresenceStateRepository(this)
        detectionRepository = TenantBlePresenceRepository(this)
        createNotificationChannel()
        ContextCompat.registerReceiver(
            this, bluetoothReceiver, IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopMonitoringAndReport()
                return START_NOT_STICKY
            }
            ACTION_START, null -> {
                val requestedHouse = intent?.getStringExtra(EXTRA_HOUSE_ID)
                    ?: preferences().getString(KEY_HOUSE_ID, null)
                if (requestedHouse.isNullOrBlank()) {
                    stopSelf(startId)
                    return START_NOT_STICKY
                }
                houseId = requestedHouse
                preferences().edit().putString(KEY_HOUSE_ID, requestedHouse).putBoolean(KEY_ENABLED, true).apply()
                sendBroadcast(Intent(ACTION_UI_REFRESH).setPackage(packageName))
                startAsForeground()
                val adapter = bluetoothAdapter()
                if (adapter?.isEnabled == true) {
                    updateServerState("monitoring", true)
                    startBleScan()
                    updateNotification("Monitoring is active. Your phone checks for the boarding-house beacon.")
                } else {
                    updateServerState("bluetooth_off", false)
                    updateNotification("Bluetooth is off. Turn it on to resume monitoring.")
                }
                return START_STICKY
            }
            else -> return START_NOT_STICKY
        }
    }

    private fun startAsForeground() {
        val notification = buildNotification("Starting automatic presence monitoring…")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
        } else startForeground(NOTIFICATION_ID, notification)
    }

    private fun startBleScan() {
        if (scanCallback != null) return
        val id = houseId ?: return
        try {
            val scanner = bluetoothAdapter()?.bluetoothLeScanner ?: run {
                updateNotification("BLE scanning is unavailable on this phone.")
                return
            }
            val uuid = BleBeaconConfigStore.serviceUuidFor(id)
            val filter = ScanFilter.Builder().setServiceUuid(ParcelUuid(uuid)).build()
            val settings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_POWER).build()
            val callback = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    if (result.scanRecord?.serviceUuids.orEmpty().contains(ParcelUuid(uuid))) {
                        reportDetection(id, uuid.toString(), result.rssi)
                    }
                }
                override fun onBatchScanResults(results: MutableList<ScanResult>) {
                    results.forEach { result ->
                        if (result.scanRecord?.serviceUuids.orEmpty().contains(ParcelUuid(uuid))) {
                            reportDetection(id, uuid.toString(), result.rssi)
                        }
                    }
                }
                override fun onScanFailed(errorCode: Int) {
                    scanCallback = null
                    updateNotification("BLE scanning was interrupted (code $errorCode). Reopen RentConnect to retry.")
                }
            }
            scanCallback = callback
            scanner.startScan(listOf(filter), settings, callback)
        } catch (_: SecurityException) {
            scanCallback = null
            updateServerState("permission_lost", null)
            updateNotification("Bluetooth permission is unavailable. Open RentConnect to restore it.")
        } catch (_: Exception) {
            scanCallback = null
            updateNotification("Unable to start BLE scanning. Open RentConnect to retry.")
        }
    }

    private fun reportDetection(id: String, beaconId: String, rssi: Int) {
        val now = System.currentTimeMillis()
        val previous = lastReportAt.get()
        if (now - previous < REPORT_INTERVAL_MS || !lastReportAt.compareAndSet(previous, now)) return
        scope.launch {
            runCatching { detectionRepository.reportDetection(id, beaconId, rssi) }
                .onSuccess { updateNotification("Boarding-house beacon detected recently. Background monitoring is active.") }
                .onFailure { updateNotification("Beacon detected, but the presence report could not be sent. Check your connection.") }
        }
    }

    private fun updateServerState(status: String, bluetoothEnabled: Boolean?) {
        scope.launch { runCatching { stateRepository.update(status, bluetoothEnabled) } }
    }

    private fun stopMonitoringAndReport() {
        stopBleScan()
        preferences().edit().putBoolean(KEY_ENABLED, false).apply()
        sendBroadcast(Intent(ACTION_UI_REFRESH).setPackage(packageName))
        scope.launch {
            runCatching { stateRepository.update("stopped", bluetoothAdapter()?.isEnabled) }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun stopBleScan() {
        val callback = scanCallback ?: return
        try { bluetoothAdapter()?.bluetoothLeScanner?.stopScan(callback) } catch (_: Exception) { }
        scanCallback = null
    }

    private fun bluetoothAdapter(): BluetoothAdapter? =
        (getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter

    private fun preferences() = getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun buildNotification(message: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 1, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 2, Intent(this, TenantPresenceMonitoringService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle("RentConnect presence monitoring")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_media_pause, "Stop monitoring", stopIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification(message: String) {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification(message))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Presence monitoring", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Keep the explicitly opted-in foreground service alive when the task is swiped away.
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        stopBleScan()
        runCatching { unregisterReceiver(bluetoothReceiver) }
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.example.boardinghouse.presence.START"
        const val ACTION_STOP = "com.example.boardinghouse.presence.STOP"
        const val EXTRA_HOUSE_ID = "house_id"
        const val PREFS = "rentconnect_tenant_presence_service"
        const val KEY_HOUSE_ID = "house_id"
        const val KEY_ENABLED = "monitoring_enabled"
        const val KEY_DEVICE_REGISTERED = "device_registered"
        const val ACTION_UI_REFRESH = "com.example.boardinghouse.presence.UI_REFRESH"
        private const val CHANNEL_ID = "rentconnect_tenant_presence"
        private const val NOTIFICATION_ID = 7315
        private const val REPORT_INTERVAL_MS = 60_000L

        fun start(context: Context, houseId: String) {
            val intent = Intent(context, TenantPresenceMonitoringService::class.java)
                .setAction(ACTION_START).putExtra(EXTRA_HOUSE_ID, houseId)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.startService(Intent(context, TenantPresenceMonitoringService::class.java).setAction(ACTION_STOP))
        }
    }
}
