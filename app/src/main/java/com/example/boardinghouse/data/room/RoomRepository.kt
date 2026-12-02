package com.example.boardinghouse.data.room

import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BoardingRoom(
    val id: String,
    @SerialName("house_id")
    val houseId: String,
    @SerialName("room_number")
    val roomNumber: String,
    @SerialName("monthly_rent")
    val monthlyRent: Double,
    @SerialName("is_active")
    val isActive: Boolean
)

@Serializable
private data class RoomInsert(
    @SerialName("house_id")
    val houseId: String,
    @SerialName("room_number")
    val roomNumber: String,
    @SerialName("monthly_rent")
    val monthlyRent: Double,
    @SerialName("is_active")
    val isActive: Boolean = true
)

@Serializable
private data class RoomAssignmentStatus(
    @SerialName("end_date")
    val endDate: String? = null
)

class RoomRepository {

    suspend fun getRooms(houseId: String): List<BoardingRoom> {
        return SupabaseProvider.client
            .from("rooms")
            .select {
                filter {
                    eq("house_id", houseId)
                }
            }
            .decodeList<BoardingRoom>()
    }

    suspend fun addRoom(
        houseId: String,
        roomNumber: String,
        monthlyRent: Double
    ) {
        require(roomNumber.isNotBlank()) {
            "Room number is required."
        }
        require(monthlyRent > 0) {
            "Monthly rent must be greater than zero."
        }

        SupabaseProvider.client
            .from("rooms")
            .insert(
                RoomInsert(
                    houseId = houseId,
                    roomNumber = roomNumber.trim(),
                    monthlyRent = monthlyRent,
                    isActive = true
                )
            )
    }

    /**
     * Updates the room's details and availability without deleting its record.
     * A room with a current tenant assignment cannot be made inactive.
     */
    suspend fun updateRoom(
        roomId: String,
        roomNumber: String,
        monthlyRent: Double,
        isActive: Boolean
    ) {
        require(roomNumber.isNotBlank()) {
            "Room number is required."
        }
        require(monthlyRent > 0) {
            "Monthly rent must be greater than zero."
        }

        if (!isActive) {
            val assignments = SupabaseProvider.client
                .from("tenant_assignments")
                .select {
                    filter {
                        eq("room_id", roomId)
                    }
                }
                .decodeList<RoomAssignmentStatus>()

            val hasCurrentTenant = assignments.any { it.endDate == null }

            require(!hasCurrentTenant) {
                "This room still has an assigned tenant. Transfer the tenant or end their assignment before making the room inactive."
            }
        }

        SupabaseProvider.client
            .from("rooms")
            .update(
                {
                    set("room_number", roomNumber.trim())
                    set("monthly_rent", monthlyRent)
                    set("is_active", isActive)
                }
            ) {
                filter {
                    eq("id", roomId)
                }
            }
    }
}
