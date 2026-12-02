package com.example.boardinghouse.data.auth

import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable
private data class UserRole(
    val role: String
)
class AuthRepository {
    suspend fun signUp(fullName: String, email: String, password: String, role: String, inviteCode: String) {
        require(SupabaseProvider.isConfigured) { "Supabase credentials are missing. Check local.properties." }
        SupabaseProvider.client.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password
            data = buildJsonObject {
                put("full_name", fullName.trim())
                put("role", role)
                if (role == "tenant") put("invite_code", inviteCode.trim().uppercase())
            }
        }
    }

    suspend fun signIn(email: String, password: String) {
        require(SupabaseProvider.isConfigured) { "Supabase credentials are missing. Check local.properties." }
        SupabaseProvider.client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    suspend fun signOut() {
        SupabaseProvider.client.auth.signOut()
    }

    fun isSignedIn(): Boolean = SupabaseProvider.isConfigured &&
        SupabaseProvider.client.auth.currentUserOrNull() != null

    suspend fun getCurrentUserRole(): String {
        val userId = SupabaseProvider.client.auth
            .currentUserOrNull()?.id
            ?: throw Exception("You must be signed in.")

        val profile = SupabaseProvider.client
            .from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingle<UserRole>()

        return profile.role
    }
}
