package com.example.boardinghouse.data.enrollment

import android.content.Context
import android.os.Build
import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class TenantDeviceEnrollmentRepository(context: Context) {
    private val appContext = context.applicationContext
    suspend fun enroll(token: String, consentVersion: String = "1.0") {
        require(token.matches(Regex("^[a-fA-F0-9]{64}$"))) {
            "The enrollment QR code contains an invalid token."
        }
        val label = listOf(Build.MANUFACTURER, Build.MODEL)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" ")
            .take(100)
            .ifBlank { "Android device" }

        val result = SupabaseProvider.client.postgrest.rpc(
            function = "complete_device_enrollment",
            parameters = buildJsonObject {
                put("p_token", token)
                put("p_device_label", label)
                put("p_device_instance_id", DeviceInstallationId.get(appContext))
                put("p_consent_confirmed", true)
                put("p_consent_version", consentVersion)
            }
        )
        // The SQL function returns a row. Decode it to ensure the RPC response is valid.
        result.decodeList<kotlinx.serialization.json.JsonObject>().also {
            if (it.isEmpty()) throw IllegalStateException("The server did not confirm device registration.")
        }
    }
}
