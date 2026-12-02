package com.example.boardinghouse.data.house

import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class CreatedHouse(
    val id: String,
    val name: String,
    val address: String? = null,
    @SerialName("invite_code")
    val inviteCode: String
)

class HouseRepository {

    suspend fun createHouse(name: String, address: String): CreatedHouse {
        require(name.isNotBlank()) {
            "Boarding house name is required."
        }

        return SupabaseProvider.client
            .postgrest
            .rpc(
                function = "create_boarding_house",
                parameters = buildJsonObject {
                    put("p_name", name.trim())
                    put("p_address", address.trim())
                }
            )
            .decodeSingle<CreatedHouse>()
    }

    suspend fun getMyHouse(): CreatedHouse? {
        val userId = SupabaseProvider.client.auth
            .currentUserOrNull()?.id
            ?: throw Exception("You must be signed in.")

        return SupabaseProvider.client
            .from("boarding_houses")
            .select {
                filter {
                    eq("landlord_id", userId)
                }
            }
            .decodeList<CreatedHouse>()
            .firstOrNull()
    }
}
