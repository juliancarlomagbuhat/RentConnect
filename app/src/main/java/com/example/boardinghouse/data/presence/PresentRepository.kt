package com.example.boardinghouse.data.presence

import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TenantPresenceRecord(
    @SerialName("tenant_id")
    val tenantId: String,
    @SerialName("tenant_name")
    val tenantName: String,
    @SerialName("room_id")
    val roomId: String,
    @SerialName("room_number")
    val roomNumber: String,
    @SerialName("monitoring_enabled")
    val monitoringEnabled: Boolean,
    @SerialName("last_detected_at")
    val lastDetectedAt: String? = null,
    @SerialName("monitoring_status") val monitoringStatus: String = "not_started",
    @SerialName("bluetooth_enabled") val bluetoothEnabled: Boolean? = null,
    @SerialName("effective_status") val effectiveStatus: String = "unknown",
    @SerialName("status_updated_at") val statusUpdatedAt: String? = null
)

@Serializable
private data class TenantPresenceRequest(
    @SerialName("p_house_id")
    val houseId: String
)

class TenantPresenceRepository {

    suspend fun getTenantPresence(houseId: String): List<TenantPresenceRecord> {
        require(houseId.isNotBlank()) { "Boarding house ID is required." }

        return SupabaseProvider.client.postgrest
            .rpc(
                function = "get_landlord_tenant_presence",
                parameters = TenantPresenceRequest(houseId)
            )
            .decodeList<TenantPresenceRecord>()
    }
}
