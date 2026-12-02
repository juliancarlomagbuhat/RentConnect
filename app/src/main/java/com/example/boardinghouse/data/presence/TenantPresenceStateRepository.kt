package com.example.boardinghouse.data.presence

import android.content.Context
import com.example.boardinghouse.data.enrollment.DeviceInstallationId
import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class TenantPresenceStateRepository(context: Context) {
    private val appContext = context.applicationContext

    suspend fun update(status: String, bluetoothEnabled: Boolean?) {
        SupabaseProvider.client.postgrest.rpc(
            function = "set_tenant_presence_monitoring_state",
            parameters = buildJsonObject {
                put("p_device_instance_id", DeviceInstallationId.get(appContext))
                put("p_status", status)
                if (bluetoothEnabled == null) put("p_bluetooth_enabled", kotlinx.serialization.json.JsonNull)
                else put("p_bluetooth_enabled", bluetoothEnabled)
            }
        )
    }
}
