package com.example.boardinghouse.data.announcement

import android.content.Context
import android.net.Uri
import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Announcement(
    val id: String,

    @SerialName("house_id")
    val houseId: String,

    @SerialName("author_id")
    val authorId: String,

    val title: String,
    val body: String,
    val audience: String,

    @SerialName("room_id")
    val roomId: String? = null,

    @SerialName("created_at")
    val createdAt: String,

    @SerialName("image_path")
    val imagePath: String? = null
)

@Serializable
private data class AnnouncementHouse(
    val id: String
)

@Serializable
private data class NewAnnouncement(
    val id: String,

    @SerialName("house_id")
    val houseId: String,

    @SerialName("author_id")
    val authorId: String,

    val title: String,
    val body: String,
    val audience: String,

    @SerialName("room_id")
    val roomId: String? = null,

    @SerialName("image_path")
    val imagePath: String? = null
)

@Serializable
private data class AnnouncementUpdate(
    val title: String,
    val body: String,

    @SerialName("image_path")
    val imagePath: String?
)

class AnnouncementRepository {

    companion object {
        private const val ANNOUNCEMENT_BUCKET = "announcement-images"
        private const val MAX_IMAGE_SIZE_BYTES = 5 * 1024 * 1024
    }

    suspend fun uploadAnnouncementImage(
        context: Context,
        uri: Uri,
        houseId: String,
        announcementId: String
    ): String {
        val mimeType = context.contentResolver.getType(uri)
            ?: throw Exception("Unable to identify image type.")

        val extension = when (mimeType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> throw Exception("Only JPG, PNG, and WebP images are allowed.")
        }

        val bytes = context.contentResolver
            .openInputStream(uri)
            ?.use { it.readBytes() }
            ?: throw Exception("Unable to read selected image.")

        if (bytes.size > MAX_IMAGE_SIZE_BYTES) {
            throw Exception("Image must not exceed 5 MB.")
        }

        val fileName = "${UUID.randomUUID()}.$extension"
        val imagePath = "$houseId/$announcementId/$fileName"

        SupabaseProvider.client.storage
            .from(ANNOUNCEMENT_BUCKET)
            .upload(imagePath, bytes)

        return imagePath
    }

    suspend fun getAnnouncements(): List<Announcement> {
        return SupabaseProvider.client
            .from("announcements")
            .select()
            .decodeList<Announcement>()
    }

    suspend fun createAnnouncement(
        title: String,
        body: String,
        context: Context,
        imageUri: Uri? = null
    ) {
        val userId = SupabaseProvider.client.auth.currentUserOrNull()?.id
            ?: throw Exception("You must be signed in.")

        val house = SupabaseProvider.client
            .from("boarding_houses")
            .select {
                filter {
                    eq("landlord_id", userId)
                }
            }
            .decodeSingle<AnnouncementHouse>()

        val announcementId = UUID.randomUUID().toString()

        // Upload the image first, if one was selected.
        val imagePath = imageUri?.let { uri ->
            uploadAnnouncementImage(
                context = context,
                uri = uri,
                houseId = house.id,
                announcementId = announcementId
            )
        }

        val announcement = NewAnnouncement(
            id = announcementId,
            houseId = house.id,
            authorId = userId,
            title = title.trim(),
            body = body.trim(),
            audience = "all_tenants",
            imagePath = imagePath
        )

        SupabaseProvider.client
            .from("announcements")
            .insert(announcement)
    }

    /**
     * Updates an existing announcement.
     *
     * - If newImageUri is provided, the new image replaces the old one.
     * - If removeExistingImage is true and no new image is supplied, image_path is cleared.
     * - Otherwise, the existing image is retained.
     *
     * The database row is updated before the previous storage object is deleted so that
     * a failed database update does not leave the announcement pointing to a deleted image.
     */
    suspend fun updateAnnouncement(
        announcement: Announcement,
        title: String,
        body: String,
        context: Context,
        newImageUri: Uri?,
        removeExistingImage: Boolean
    ) {
        val userId = SupabaseProvider.client.auth.currentUserOrNull()?.id
            ?: throw Exception("You must be signed in.")

        if (announcement.authorId != userId) {
            throw Exception("You can only edit announcements created by your account.")
        }

        if (title.isBlank()) {
            throw Exception("Announcement title is required.")
        }

        if (body.isBlank()) {
            throw Exception("Announcement body is required.")
        }

        val previousImagePath = announcement.imagePath

        // Upload first, so the original image remains available if upload fails.
        val replacementImagePath = if (newImageUri != null) {
            uploadAnnouncementImage(
                context = context,
                uri = newImageUri,
                houseId = announcement.houseId,
                announcementId = announcement.id
            )
        } else {
            null
        }

        val updatedImagePath = when {
            newImageUri != null -> replacementImagePath
            removeExistingImage -> null
            else -> previousImagePath
        }

        try {
            SupabaseProvider.client
                .from("announcements")
                .update(
                    AnnouncementUpdate(
                        title = title.trim(),
                        body = body.trim(),
                        imagePath = updatedImagePath
                    )
                ) {
                    filter {
                        eq("id", announcement.id)
                        eq("house_id", announcement.houseId)
                        eq("author_id", userId)
                    }
                }
        } catch (e: Exception) {
            // If the row update failed, remove the newly uploaded image to avoid
            // leaving an unused object in Storage. Keep the original image untouched.
            if (replacementImagePath != null) {
                try {
                    SupabaseProvider.client.storage
                        .from(ANNOUNCEMENT_BUCKET)
                        .delete(replacementImagePath)
                } catch (_: Exception) {
                    // Preserve the original update error.
                }
            }
            throw e
        }

        // The update is saved. Delete the previous image only when it is no longer used.
        if (
            previousImagePath != null &&
            previousImagePath != updatedImagePath
        ) {
            try {
                SupabaseProvider.client.storage
                    .from(ANNOUNCEMENT_BUCKET)
                    .delete(previousImagePath)
            } catch (_: Exception) {
                // The announcement is already updated. A cleanup failure should not
                // make the user think the database update failed.
            }
        }
    }

    suspend fun getAnnouncementImageUrl(imagePath: String): String {
        return SupabaseProvider.client.storage
            .from(ANNOUNCEMENT_BUCKET)
            .createSignedUrl(
                path = imagePath,
                expiresIn = kotlin.time.Duration.parse("1h")
            )
    }
}
