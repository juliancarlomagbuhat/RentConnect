package com.example.boardinghouse.data.presence

import android.content.Context
import com.example.boardinghouse.data.enrollment.DeviceInstallationId
import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class TenantBlePresenceRepository(context: Context) {
    private val appContext = context.applicationContext

    suspend fun reportDetection(houseId: String, beaconId: String, rssi: Int) {
        require(houseId.isNotBlank()) { "The assigned boarding house could not be identified." }
        SupabaseProvider.client.postgrest.rpc(
            function = "report_tenant_presence_detection",
            parameters = buildJsonObject {
                put("p_house_id", houseId)
                put("p_device_instance_id", DeviceInstallationId.get(appContext))
                put("p_beacon_id", beaconId)
                put("p_rssi", rssi)
            }
        )
    }
}
