
package com.example.boardinghouse.data.inquiry

import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import io.github.jan.supabase.storage.storage
import java.util.UUID
@Serializable
data class Inquiry(
    val id: String,

    @SerialName("house_id")
    val houseId: String,

    @SerialName("tenant_id")
    val tenantId: String,

    val category: String,
    val subject: String,
    val description: String? = null,
    val status: String,

    val urgency: String = "normal",

    @SerialName("resolved_at")
    val resolvedAt: String? = null,

    @SerialName("created_at")
    val createdAt: String
)

@Serializable
data class InquiryMessage(
    val id: String,
    @SerialName("inquiry_id")
    val inquiryId: String,
    @SerialName("sender_id")
    val senderId: String,
    val message: String,
    @SerialName("created_at")
    val createdAt: String
)

@Serializable
private data class InquiryHouse(
    val id: String
)

@Serializable
private data class InquiryTenantProfile(
    @SerialName("house_id")
    val houseId: String
)
@Serializable
private data class NewInquiry(
    @SerialName("house_id")
    val houseId: String,

    @SerialName("tenant_id")
    val tenantId: String,

    val category: String,
    val subject: String,
    val description: String,
    val urgency: String
)

@Serializable
private data class NewInquiryMessage(
    @SerialName("inquiry_id")
    val inquiryId: String,
    @SerialName("sender_id")
    val senderId: String,
    val message: String
)

@Serializable
private data class NewInquiryImage(
    @SerialName("inquiry_id")
    val inquiryId: String,

    @SerialName("house_id")
    val houseId: String,

    @SerialName("uploader_id")
    val uploaderId: String,

    @SerialName("storage_path")
    val storagePath: String
)
@Serializable
private data class InquiryImageRecord(
    val id: String,
    @SerialName("storage_path")
    val storagePath: String
)
@Serializable
private data class InquiryDetailsUpdate(
    val category: String,
    val subject: String,
    val description: String
)

@Serializable
private data class InquiryStatusUpdate(
    val status: String
)

data class InquiryImageUpload(
    val bytes: ByteArray,
    val extension: String
)

data class InquiryImage(
    val id: String,
    val storagePath: String,
    val bytes: ByteArray
)
class InquiryRepository {

    private suspend fun getCurrentUserId(): String {
        return SupabaseProvider.client.auth
            .currentUserOrNull()?.id
            ?: throw Exception("You must be signed in.")
    }

    private suspend fun getLandlordHouseId(): String {
        val userId = getCurrentUserId()

        return SupabaseProvider.client
            .from("boarding_houses")
            .select {
                filter {
                    eq("landlord_id", userId)
                }
            }
            .decodeSingle<InquiryHouse>()
            .id
    }

    private suspend fun getTenantHouseId(): String {
        val userId = getCurrentUserId()

        return SupabaseProvider.client
            .from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingle<InquiryTenantProfile>()
            .houseId
    }

    suspend fun getInquiries(): List<Inquiry> {
        return SupabaseProvider.client
            .from("inquiries")
            .select()
            .decodeList<Inquiry>()
    }

    // CREATE INQUIRY
    suspend fun createInquiry(
        category: String,
        subject: String,
        description: String,
        urgency: String = "normal"
    ): Inquiry {
        val userId = getCurrentUserId()
        val houseId = getTenantHouseId()

        require(
            category in listOf(
                "plumbing",
                "electrical",
                "internet",
                "maintenance",
                "billing",
                "general",
                "other"
            )
        ) {
            "Invalid inquiry category."
        }

        require(urgency in listOf("low", "normal", "urgent")) {
            "Invalid inquiry urgency."
        }

        require(subject.isNotBlank()) {
            "Subject cannot be empty."
        }

        require(description.isNotBlank()) {
            "Description cannot be empty."
        }

        val inquiry = NewInquiry(
            houseId = houseId,
            tenantId = userId,
            category = category,
            subject = subject.trim(),
            description = description.trim(),
            urgency = urgency
        )

        return SupabaseProvider.client
            .from("inquiries")
            .insert(inquiry) {
                select()
            }
            .decodeSingle<Inquiry>()
    }

    // COMPATIBILITY WITH THE PREVIOUS TWO-FIELD CALL
    suspend fun createInquiry(
        category: String,
        subject: String
    ) {
        createInquiry(category, subject, "No description provided.")
    }

    // EDIT INQUIRY DETAILS
    suspend fun updateInquiryDetails(
        inquiryId: String,
        category: String,
        subject: String,
        description: String
    ) {
        require(category in listOf(
            "maintenance", "billing", "general", "other"
        )) {
            "Invalid inquiry category."
        }

        require(subject.isNotBlank()) {
            "Subject cannot be empty."
        }

        require(description.isNotBlank()) {
            "Description cannot be empty."
        }

        SupabaseProvider.client
            .from("inquiries")
            .update(
                InquiryDetailsUpdate(
                    category = category,
                    subject = subject.trim(),
                    description = description.trim()
                )
            ) {
                filter {
                    eq("id", inquiryId)
                }
            }
    }

    // UPDATE INQUIRY STATUS
    suspend fun updateInquiryStatus(
        inquiryId: String,
        status: String
    ) {
        require(status in listOf(
            "open", "in_progress", "resolved"
        )) {
            "Invalid inquiry status."
        }

        SupabaseProvider.client
            .from("inquiries")
            .update(InquiryStatusUpdate(status)) {
                filter {
                    eq("id", inquiryId)
                }
            }
    }


    // UPLOAD INQUIRY IMAGES

    suspend fun uploadInquiryImages(
        inquiry: Inquiry,
        images: List<InquiryImageUpload>
    ) {
        require(images.size <= 3) {
            "An inquiry can have a maximum of 3 images."
        }

        val userId = getCurrentUserId()
        val bucket = SupabaseProvider.client.storage.from("inquiry-images")

        images.forEach { image ->

            require(
                image.extension.lowercase() in listOf("jpg", "jpeg", "png", "webp")
            ) {
                "Unsupported image format."
            }

            require(image.bytes.size <= 5 * 1024 * 1024) {
                "Each image must be 5 MB or smaller."
            }

            val fileName = "${UUID.randomUUID()}.${image.extension.lowercase()}"
            val storagePath = "${inquiry.houseId}/${inquiry.id}/$fileName"

            bucket.upload(storagePath, image.bytes)

            val metadata = NewInquiryImage(
                inquiryId = inquiry.id,
                houseId = inquiry.houseId,
                uploaderId = userId,
                storagePath = storagePath
            )

            SupabaseProvider.client
                .from("inquiry_images")
                .insert(metadata)
        }
    }


    // GET INQUIRY IMAGES

    suspend fun getInquiryImages(
        inquiryId: String
    ): List<InquiryImage> {

        val records = SupabaseProvider.client
            .from("inquiry_images")
            .select {
                filter {
                    eq("inquiry_id", inquiryId)
                }
            }
            .decodeList<InquiryImageRecord>()

        val bucket = SupabaseProvider.client.storage.from("inquiry-images")

        return records.map { record ->

            val bytes = bucket.downloadAuthenticated(record.storagePath)

            InquiryImage(
                id = record.id,
                storagePath = record.storagePath,
                bytes = bytes
            )
        }
    }

    // DELETE AN EXISTING INQUIRY IMAGE
    suspend fun deleteInquiryImage(
        inquiryId: String,
        imageId: String
    ) {
        // First retrieve the image's storage path.
        val imageRecord = SupabaseProvider.client
            .from("inquiry_images")
            .select {
                filter {
                    eq("id", imageId)
                    eq("inquiry_id", inquiryId)
                }
            }
            .decodeSingle<InquiryImageRecord>()

        // Delete the actual image from Supabase Storage first.
        val bucket = SupabaseProvider.client
            .storage
            .from("inquiry-images")

        bucket.delete(imageRecord.storagePath)

        // Only after Storage deletion succeeds, delete its metadata.
        SupabaseProvider.client
            .from("inquiry_images")
            .delete {
                filter {
                    eq("id", imageId)
                    eq("inquiry_id", inquiryId)
                }
            }
    }

    // EXISTING MESSAGE METHODS
    // These are retained temporarily to avoid breaking
    // the existing ViewModel while we remove chat navigation.

    suspend fun getMessages(
        inquiryId: String
    ): List<InquiryMessage> {
        return SupabaseProvider.client
            .from("inquiry_messages")
            .select {
                filter {
                    eq("inquiry_id", inquiryId)
                }
            }
            .decodeList<InquiryMessage>()
    }

    suspend fun sendMessage(
        inquiryId: String,
        message: String
    ) {
        val userId = getCurrentUserId()

        require(message.isNotBlank()) {
            "Message cannot be empty."
        }

        SupabaseProvider.client
            .from("inquiry_messages")
            .insert(
                NewInquiryMessage(
                    inquiryId = inquiryId,
                    senderId = userId,
                    message = message.trim()
                )
            )
    }
}
