
package com.example.boardinghouse.data.billing

import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BillingRecord(
    val id: String,
    @SerialName("house_id")
    val houseId: String,
    @SerialName("tenant_id")
    val tenantId: String,
    @SerialName("room_id")
    val roomId: String? = null,
    val title: String,
    val description: String? = null,
    @SerialName("amount_due")
    val amountDue: Double,
    @SerialName("amount_received")
    val amountReceived: Double,
    @SerialName("due_date")
    val dueDate: String,
    val status: String,
    @SerialName("created_at")
    val createdAt: String,

    @SerialName("paid_at")
    val paidAt: String? = null
)

@Serializable
private data class BillingHouse(
    val id: String
)

@Serializable
private data class NewBillingRecord(
    @SerialName("house_id")
    val houseId: String,
    @SerialName("tenant_id")
    val tenantId: String,
    @SerialName("room_id")
    val roomId: String? = null,
    val title: String,
    val description: String? = null,
    @SerialName("amount_due")
    val amountDue: Double,
    @SerialName("due_date")
    val dueDate: String
)

@Serializable
private data class BillingPaymentUpdate(
    @SerialName("amount_received")
    val amountReceived: Double,
    val status: String
)

class BillingRepository {

    private suspend fun getLandlordHouseId(): String {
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
            .decodeSingle<BillingHouse>()
            .id
    }

    suspend fun getBillingRecords(): List<BillingRecord> {
        return SupabaseProvider.client
            .from("billing_records")
            .select()
            .decodeList<BillingRecord>()
    }

    suspend fun createBillingRecord(
        tenantId: String,
        roomId: String?,
        title: String,
        description: String,
        amountDue: Double,
        dueDate: String
    ) {
        require(amountDue > 0) {
            "Amount due must be greater than zero."
        }

        val houseId = getLandlordHouseId()

        val record = NewBillingRecord(
            houseId = houseId,
            tenantId = tenantId,
            roomId = roomId,
            title = title.trim(),
            description = description.trim().ifBlank { null },
            amountDue = amountDue,
            dueDate = dueDate
        )

        SupabaseProvider.client
            .from("billing_records")
            .insert(record)
    }

    suspend fun updatePayment(
        billingId: String,
        amountReceived: Double,
        amountDue: Double
    ) {
        require(amountReceived >= 0) {
            "Amount received cannot be negative."
        }

        require(amountReceived <= amountDue) {
            "Amount received cannot exceed the amount due."
        }

        val status = when {
            amountReceived >= amountDue -> "paid"
            amountReceived > 0 -> "partial"
            else -> "unpaid"
        }

        SupabaseProvider.client
            .from("billing_records")
            .update(
                BillingPaymentUpdate(
                    amountReceived = amountReceived,
                    status = status
                )
            ) {
                filter {
                    eq("id", billingId)
                }
            }
    }
}
