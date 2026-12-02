package com.example.boardinghouse.core.ble

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

object BleBeaconController {
    fun start(context: Context, houseId: String) {
        val appContext = context.applicationContext
        BleBeaconConfigStore(appContext).saveHouse(houseId)
        val intent = Intent(appContext, BleBeaconService::class.java).apply {
            action = BleBeaconService.ACTION_START
        }
        ContextCompat.startForegroundService(appContext, intent)
    }

    fun stop(context: Context) {
        val appContext = context.applicationContext
        val intent = Intent(appContext, BleBeaconService::class.java).apply {
            action = BleBeaconService.ACTION_STOP
        }
        appContext.startService(intent)
    }

    fun status(context: Context): Pair<String, String?> {
        val preferences = context.getSharedPreferences(
            BleBeaconService.STATUS_PREFS,
            Context.MODE_PRIVATE
        )
        return (preferences.getString(BleBeaconService.KEY_STATUS, null)
            ?: if (BleBeaconConfigStore(context).isEnabled()) BleBeaconService.STATUS_STARTING
            else BleBeaconService.STATUS_NOT_CONFIGURED) to
                preferences.getString(BleBeaconService.KEY_MESSAGE, null)
    }

    fun restartAfterBoot(context: Context) {
        val store = BleBeaconConfigStore(context)
        val houseId = store.houseId()
        if (store.isEnabled() && !houseId.isNullOrBlank()) {
            val intent = Intent(context, BleBeaconService::class.java).apply {
                action = BleBeaconService.ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
