package com.example.boardinghouse.core.ble

import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.ParcelUuid
import java.util.UUID

class TenantBleScanner(context: Context) {
    private val appContext = context.applicationContext
    private var scanner: BluetoothLeScanner? = null
    private var callback: ScanCallback? = null

    fun start(houseId: String, onDetection: (rssi: Int) -> Unit, onError: (String) -> Unit) {
        stop()
        try {
            val manager = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val adapter = manager.adapter
            if (adapter == null || !adapter.isEnabled) {
                onError("Turn on Bluetooth to scan for your boarding-house beacon.")
                return
            }
            val serviceUuid = BleBeaconConfigStore.serviceUuidFor(houseId)
            val bleScanner = adapter.bluetoothLeScanner
            if (bleScanner == null) {
                onError("BLE scanning is unavailable on this phone.")
                return
            }
            val scanCallback = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    val advertised = result.scanRecord?.serviceUuids.orEmpty()
                    if (advertised.contains(ParcelUuid(serviceUuid))) onDetection(result.rssi)
                }

                override fun onBatchScanResults(results: MutableList<ScanResult>) {
                    results.forEach { result ->
                        if (result.scanRecord?.serviceUuids.orEmpty().contains(ParcelUuid(serviceUuid))) {
                            onDetection(result.rssi)
                        }
                    }
                }

                override fun onScanFailed(errorCode: Int) {
                    onError("Android BLE scan failed (code $errorCode). Stop and try scanning again.")
                    stop()
                }
            }
            val filter = ScanFilter.Builder()
                .setServiceUuid(ParcelUuid(serviceUuid))
                .build()
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            scanner = bleScanner
            callback = scanCallback
            bleScanner.startScan(listOf(filter), settings, scanCallback)
        } catch (_: SecurityException) {
            onError("Bluetooth scan permission was denied. Allow Nearby devices and try again.")
        } catch (error: Exception) {
            onError(error.message ?: "Unable to start BLE scanning.")
        }
    }

    fun stop() {
        val currentScanner = scanner
        val currentCallback = callback
        if (currentScanner != null && currentCallback != null) {
            runCatching { currentScanner.stopScan(currentCallback) }
        }
        scanner = null
        callback = null
    }
}
