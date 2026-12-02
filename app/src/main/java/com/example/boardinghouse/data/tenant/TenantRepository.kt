
package com.example.boardinghouse.data.tenant

import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class Tenant(
    val id: String,
    @SerialName("full_name")
    val fullName: String,
    @SerialName("house_id")
    val houseId: String
)

@Serializable
data class TenantAssignment(
    val id: String,
    @SerialName("tenant_id")
    val tenantId: String,
    @SerialName("room_id")
    val roomId: String,
    @SerialName("start_date")
    val startDate: String,
    @SerialName("end_date")
    val endDate: String? = null
)

@Serializable
data class TenantRoom(
    val id: String,
    @SerialName("room_number")
    val roomNumber: String,
    @SerialName("monthly_rent")
    val monthlyRent: Double,
    @SerialName("is_active")
    val isActive: Boolean
)

@Serializable
private data class LandlordHouse(
    val id: String
)

class TenantRepository {

    private suspend fun getLandlordHouseId(): String {
        val userId = SupabaseProvider.client.auth
            .currentUserOrNull()?.id
            ?: throw Exception("You must be signed in.")

        val house = SupabaseProvider.client
            .from("boarding_houses")
            .select {
                filter {
                    eq("landlord_id", userId)
                }
            }
            .decodeList<LandlordHouse>()
            .firstOrNull()
            ?: throw Exception("No boarding house found.")

        return house.id
    }

    suspend fun getTenants(): List<Tenant> {
        val houseId = getLandlordHouseId()

        return SupabaseProvider.client
            .from("profiles")
            .select {
                filter {
                    eq("house_id", houseId)
                    eq("role", "tenant")
                }
            }
            .decodeList<Tenant>()
    }

    suspend fun getActiveRooms(): List<TenantRoom> {
        val houseId = getLandlordHouseId()

        return SupabaseProvider.client
            .from("rooms")
            .select {
                filter {
                    eq("house_id", houseId)
                    eq("is_active", true)
                }
            }
            .decodeList<TenantRoom>()
    }

    suspend fun getActiveAssignments(): List<TenantAssignment> {
        val assignments = SupabaseProvider.client
            .from("tenant_assignments")
            .select()
            .decodeList<TenantAssignment>()

        return assignments.filter { it.endDate == null }
    }

    suspend fun assignTenantToRoom(tenantId: String, roomId: String) {
        SupabaseProvider.client
            .postgrest
            .rpc(
                function = "assign_tenant_to_room",
                parameters = buildJsonObject {
                    put("p_tenant_id", tenantId)
                    put("p_room_id", roomId)
                }
            )
    }
}
