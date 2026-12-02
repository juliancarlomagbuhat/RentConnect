package com.example.boardinghouse.core.ble

import android.content.Context
import java.util.UUID


class BleBeaconConfigStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun saveHouse(houseId: String) {
        require(houseId.isNotBlank()) { "Boarding house ID is required." }
        preferences.edit()
            .putString(KEY_HOUSE_ID, houseId)
            .putString(KEY_SERVICE_UUID, serviceUuidFor(houseId).toString())
            .putBoolean(KEY_ENABLED, true)
            .apply()
    }

    fun houseId(): String? = preferences.getString(KEY_HOUSE_ID, null)

    fun serviceUuid(): UUID? {
        val stored = preferences.getString(KEY_SERVICE_UUID, null)
        return stored?.let { runCatching { UUID.fromString(it) }.getOrNull() }
            ?: houseId()?.let(::serviceUuidFor)
    }

    fun isEnabled(): Boolean = preferences.getBoolean(KEY_ENABLED, false)

    fun setEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "rentconnect_ble_beacon"
        private const val KEY_HOUSE_ID = "house_id"
        private const val KEY_SERVICE_UUID = "service_uuid"
        private const val KEY_ENABLED = "beacon_enabled"

        /** Stable per-house identifier. It is an identifier, not an authentication secret. */
        fun serviceUuidFor(houseId: String): UUID = UUID.nameUUIDFromBytes(
            "com.example.rentconnect.presence:$houseId".toByteArray(Charsets.UTF_8)
        )
    }
}
