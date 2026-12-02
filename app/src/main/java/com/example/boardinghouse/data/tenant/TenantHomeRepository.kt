
package com.example.boardinghouse.data.tenant

import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TenantHomeProfile(
    val id: String,
    @SerialName("full_name")
    val fullName: String,
    @SerialName("house_id")
    val houseId: String
)

@Serializable
data class TenantHomeHouse(
    val id: String,
    val name: String,
    val address: String? = null
)

@Serializable
data class TenantHomeRoom(
    val id: String,
    @SerialName("room_number")
    val roomNumber: String,
    @SerialName("monthly_rent")
    val monthlyRent: Double,
    @SerialName("is_active")
    val isActive: Boolean
)

data class TenantHomeData(
    val profile: TenantHomeProfile,
    val house: TenantHomeHouse,
    val room: TenantHomeRoom?
)

class TenantHomeRepository {

    suspend fun getTenantHomeData(): TenantHomeData {
        val userId = SupabaseProvider.client.auth
            .currentUserOrNull()?.id
            ?: throw Exception("You must be signed in.")

        // Get tenant profile
        val profile = SupabaseProvider.client
            .from("profiles")
            .select {
                filter {
                    eq("id", userId)
                    eq("role", "tenant")
                }
            }
            .decodeSingle<TenantHomeProfile>()

        // Get boarding house
        val house = SupabaseProvider.client
            .from("boarding_houses")
            .select {
                filter {
                    eq("id", profile.houseId)
                }
            }
            .decodeSingle<TenantHomeHouse>()

        // Get current room assignment
        val assignments = SupabaseProvider.client
            .from("tenant_assignments")
            .select {
                filter {
                    eq("tenant_id", userId)
                }
            }
            .decodeList<TenantAssignment>()

        val activeAssignment = assignments.firstOrNull {
            it.endDate == null
        }

        // Get assigned room
        val room = activeAssignment?.let { assignment ->
            SupabaseProvider.client
                .from("rooms")
                .select {
                    filter {
                        eq("id", assignment.roomId)
                    }
                }
                .decodeSingle<TenantHomeRoom>()
        }

        return TenantHomeData(
            profile = profile,
            house = house,
            room = room
        )
    }
}
