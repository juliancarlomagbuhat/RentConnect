package com.example.boardinghouse.data.enrollment

import android.content.Context
import java.util.UUID

object DeviceInstallationId {
    private const val PREFS = "rentconnect_device_enrollment"
    private const val KEY = "device_instance_id"

    fun get(context: Context): String {
        val preferences = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = preferences.getString(KEY, null)
        if (!existing.isNullOrBlank()) return existing
        return UUID.randomUUID().toString().also { created ->
            preferences.edit().putString(KEY, created).apply()
        }
    }
}
