package com.example.boardinghouse.core.ble

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

class BleBeaconBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        try {
            BleBeaconController.restartAfterBoot(context)
        } catch (error: Exception) {
            // Android may restrict background foreground-service starts on some
            // OS/device states. The app can retry when the landlord opens it.
            Log.w("RentConnectBeacon", "Could not restart BLE beacon after boot", error)
        }
    }
}
