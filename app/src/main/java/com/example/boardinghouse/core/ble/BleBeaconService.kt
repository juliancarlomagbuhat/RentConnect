package com.example.boardinghouse.core.ble

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.content.Context
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.ParcelUuid
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.boardinghouse.MainActivity
import com.example.boardinghouse.R

class BleBeaconService : Service() {

    private val config by lazy { BleBeaconConfigStore(applicationContext) }
    private var advertiser: BluetoothLeAdvertiser? = null
    private var advertiseCallback: AdvertiseCallback? = null

    private val bluetoothStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != BluetoothAdapter.ACTION_STATE_CHANGED) return
            when (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)) {
                BluetoothAdapter.STATE_OFF -> {
                    stopCurrentAdvertising()
                    updateStatus(STATUS_ERROR, "Bluetooth is turned off. Turn it on to resume the beacon.")
                    updateNotification("Bluetooth is off • turn it on to resume broadcasting")
                }
                BluetoothAdapter.STATE_ON -> {
                    if (config.isEnabled() && advertiseCallback == null) beginAdvertising()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        ContextCompat.registerReceiver(
            this,
            bluetoothStateReceiver,
            IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopBeacon(clearConfiguration = true)
                return START_NOT_STICKY
            }
            ACTION_START, null -> {
                if (!config.isEnabled() || config.houseId().isNullOrBlank()) {
                    updateStatus(STATUS_NOT_CONFIGURED)
                    stopSelf(startId)
                    return START_NOT_STICKY
                }
                startAsForeground()
                beginAdvertising()
            }
            else -> return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun startAsForeground() {
        val notification = buildNotification("Preparing boarding-house beacon…")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun beginAdvertising() {
        try {
            val manager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val adapter: BluetoothAdapter = manager.adapter
                ?: return fail("This device does not have Bluetooth.")

            if (!adapter.isEnabled) {
                updateStatus(STATUS_ERROR, "Bluetooth is turned off. Turn it on to resume the beacon.")
                updateNotification("Bluetooth is off • turn it on to resume broadcasting")
                return
            }
            if (!adapter.isMultipleAdvertisementSupported) {
                return fail("This device does not support BLE advertising.")
            }

            val bleAdvertiser = adapter.bluetoothLeAdvertiser
                ?: return fail("BLE advertising is unavailable on this device.")

            val serviceUuid = config.serviceUuid()
                ?: return fail("Beacon identity is missing. Set up this tablet again.")

            stopCurrentAdvertising()

            val settings = AdvertiseSettings.Builder()
                .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_POWER)
                .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
                .setConnectable(false)
                .setTimeout(0)
                .build()

            val data = AdvertiseData.Builder()
                .addServiceUuid(ParcelUuid(serviceUuid))
                .setIncludeDeviceName(false)
                .setIncludeTxPowerLevel(false)
                .build()

            val callback = object : AdvertiseCallback() {
                override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
                    updateStatus(STATUS_RUNNING)
                    updateNotification("Beacon active • boarding-house identifier is broadcasting")
                }

                override fun onStartFailure(errorCode: Int) {
                    val message = when (errorCode) {
                        ADVERTISE_FAILED_ALREADY_STARTED -> "BLE advertising is already running."
                        ADVERTISE_FAILED_DATA_TOO_LARGE -> "Beacon data exceeds the Bluetooth advertising limit."
                        ADVERTISE_FAILED_FEATURE_UNSUPPORTED -> "BLE advertising is not supported."
                        ADVERTISE_FAILED_INTERNAL_ERROR -> "Android reported an internal BLE advertising error."
                        ADVERTISE_FAILED_TOO_MANY_ADVERTISERS -> "Too many BLE advertisers are active on this device."
                        else -> "BLE advertising failed (code $errorCode)."
                    }
                    fail(message)
                }
            }

            advertiser = bleAdvertiser
            advertiseCallback = callback
            updateStatus(STATUS_STARTING)
            bleAdvertiser.startAdvertising(settings, data, callback)
        } catch (_: SecurityException) {
            fail("Bluetooth advertising permission is missing. Reopen RentConnect and grant the requested permission.")
        } catch (error: Exception) {
            fail(error.message ?: "Unable to start the BLE beacon.")
        }
    }

    private fun stopCurrentAdvertising() {
        val currentAdvertiser = advertiser
        val currentCallback = advertiseCallback
        if (currentAdvertiser != null && currentCallback != null) {
            runCatching { currentAdvertiser.stopAdvertising(currentCallback) }
        }
        advertiseCallback = null
        advertiser = null
    }

    private fun fail(message: String) {
        updateStatus(STATUS_ERROR, message)
        stopCurrentAdvertising()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun stopBeacon(clearConfiguration: Boolean) {
        stopCurrentAdvertising()
        if (clearConfiguration) config.clear() else config.setEnabled(false)
        updateStatus(STATUS_STOPPED)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun updateStatus(status: String, message: String? = null) {
        getSharedPreferences(STATUS_PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_STATUS, status)
            .putString(KEY_MESSAGE, message)
            .apply()
        sendBroadcast(Intent(ACTION_STATUS_CHANGED).setPackage(packageName).apply {
            putExtra(EXTRA_STATUS, status)
            putExtra(EXTRA_MESSAGE, message)
        })
    }

    private fun updateNotification(message: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification(message))
    }

    private fun buildNotification(message: String): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle("RentConnect BLE Beacon")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(openApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "RentConnect BLE Beacon",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Keeps the designated boarding-house BLE beacon running." }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopCurrentAdvertising()
        runCatching { unregisterReceiver(bluetoothStateReceiver) }
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.example.boardinghouse.ble.START"
        const val ACTION_STOP = "com.example.boardinghouse.ble.STOP"
        const val ACTION_STATUS_CHANGED = "com.example.boardinghouse.ble.STATUS_CHANGED"
        const val EXTRA_STATUS = "status"
        const val EXTRA_MESSAGE = "message"

        const val STATUS_NOT_CONFIGURED = "NOT_CONFIGURED"
        const val STATUS_STARTING = "STARTING"
        const val STATUS_RUNNING = "RUNNING"
        const val STATUS_STOPPED = "STOPPED"
        const val STATUS_ERROR = "ERROR"

        const val STATUS_PREFS = "rentconnect_ble_status"
        const val KEY_STATUS = "status"
        const val KEY_MESSAGE = "message"

        private const val CHANNEL_ID = "rentconnect_ble_beacon_channel"
        private const val NOTIFICATION_ID = 7314
    }
}
