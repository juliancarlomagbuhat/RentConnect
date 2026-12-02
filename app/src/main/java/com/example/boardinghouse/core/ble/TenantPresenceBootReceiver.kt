package com.example.boardinghouse.core.ble

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class TenantPresenceBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences(TenantPresenceMonitoringService.PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(TenantPresenceMonitoringService.KEY_ENABLED, false)) return
        val houseId = prefs.getString(TenantPresenceMonitoringService.KEY_HOUSE_ID, null) ?: return
        val serviceIntent = Intent(context, TenantPresenceMonitoringService::class.java)
            .setAction(TenantPresenceMonitoringService.ACTION_START)
            .putExtra(TenantPresenceMonitoringService.EXTRA_HOUSE_ID, houseId)
        runCatching { ContextCompat.startForegroundService(context, serviceIntent) }
    }
}
