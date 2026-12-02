package com.example.boardinghouse.data.enrollment

import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class EnrollmentTokenResponse(
    @SerialName("enrollment_token")
    val enrollmentToken: String,
    @SerialName("expires_at")
    val expiresAt: String
)

class DeviceEnrollmentRepository {
    suspend fun createEnrollmentToken(houseId: String): EnrollmentTokenResponse {
        require(houseId.isNotBlank()) { "Boarding house ID is required." }

        val results = SupabaseProvider.client.postgrest.rpc(
            function = "create_device_enrollment_token",
            parameters = buildJsonObject {
                put("p_house_id", houseId)
            }
        ).decodeList<EnrollmentTokenResponse>()

        return results.singleOrNull()
            ?: throw IllegalStateException("Supabase did not return an enrollment token.")
    }
}
