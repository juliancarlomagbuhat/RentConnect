
package com.example.boardinghouse.ui.inquiry

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.boardinghouse.data.inquiry.Inquiry
import com.example.boardinghouse.data.inquiry.InquiryImage
import com.example.boardinghouse.data.inquiry.InquiryImageUpload
import com.example.boardinghouse.data.inquiry.InquiryMessage
import com.example.boardinghouse.data.inquiry.InquiryRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InquiryViewModel : ViewModel() {

    private val repository = InquiryRepository()

    // INQUIRY STATE

    private val _inquiries =
        MutableStateFlow<List<Inquiry>>(emptyList())

    val inquiries: StateFlow<List<Inquiry>> =
        _inquiries.asStateFlow()

    // INQUIRY IMAGE STATE

    private val _inquiryImages =
        MutableStateFlow<List<InquiryImage>>(emptyList())

    val inquiryImages: StateFlow<List<InquiryImage>> =
        _inquiryImages.asStateFlow()

    private val _isLoadingImages = MutableStateFlow(false)

    val isLoadingImages: StateFlow<Boolean> =
        _isLoadingImages.asStateFlow()

    // MESSAGE STATE (RETAINED FOR LEGACY FUNCTIONS)

    private val _messages =
        MutableStateFlow<List<InquiryMessage>>(emptyList())

    val messages: StateFlow<List<InquiryMessage>> =
        _messages.asStateFlow()

    // GENERAL LOADING AND FEEDBACK STATE

    private val _isLoading = MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)

    val successMessage: StateFlow<String?> =
        _successMessage.asStateFlow()


    // LOAD INQUIRIES

    private suspend fun refreshInquiries() {
        _inquiries.value = repository.getInquiries()
    }

    fun loadInquiries() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                refreshInquiries()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load inquiries."
            } finally {
                _isLoading.value = false
            }
        }
    }


    // LOAD IMAGES FOR A SPECIFIC INQUIRY

    fun loadInquiryImages(inquiryId: String) {
        viewModelScope.launch {
            _isLoadingImages.value = true
            _inquiryImages.value = emptyList()

            try {
                _inquiryImages.value =
                    repository.getInquiryImages(inquiryId)
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load inquiry images."
            } finally {
                _isLoadingImages.value = false
            }
        }
    }


    // CREATE INQUIRY WITH OPTIONAL IMAGES

    fun createInquiry(
        context: Context,
        category: String,
        subject: String,
        description: String,
        urgency: String = "normal",
        imageUris: List<Uri> = emptyList()
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                require(imageUris.size <= 3) {
                    "You can upload a maximum of 3 images."
                }

                // Create the inquiry first.
                val inquiry = repository.createInquiry(
                    category = category,
                    subject = subject,
                    description = description,
                    urgency = urgency
                )

                // Convert selected image URIs into upload objects.
                val images = imageUris.map { uri ->

                    val mimeType =
                        context.contentResolver.getType(uri)
                            ?: throw Exception(
                                "Unable to identify image format."
                            )

                    require(
                        mimeType in listOf(
                            "image/jpeg",
                            "image/png",
                            "image/webp"
                        )
                    ) {
                        "Only JPEG, PNG, and WebP images are supported."
                    }

                    val extension =
                        MimeTypeMap.getSingleton()
                            .getExtensionFromMimeType(mimeType)
                            ?: throw Exception(
                                "Unsupported image format."
                            )

                    val bytes = context.contentResolver
                        .openInputStream(uri)
                        ?.use { it.readBytes() }
                        ?: throw Exception(
                            "Unable to read selected image."
                        )

                    require(bytes.size <= 5 * 1024 * 1024) {
                        "Each image must be 5 MB or smaller."
                    }

                    InquiryImageUpload(
                        bytes = bytes,
                        extension = extension.lowercase()
                    )
                }

                // Upload images through the repository.
                if (images.isNotEmpty()) {
                    repository.uploadInquiryImages(
                        inquiry = inquiry,
                        images = images
                    )
                }

                refreshInquiries()

                _successMessage.value =
                    "Inquiry submitted successfully."

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to submit inquiry."
            } finally {
                _isLoading.value = false
            }
        }
    }


    // EDIT INQUIRY

    fun updateInquiryDetails(
        inquiryId: String,
        category: String,
        subject: String,
        description: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                repository.updateInquiryDetails(
                    inquiryId,
                    category,
                    subject,
                    description
                )

                refreshInquiries()

                _successMessage.value =
                    "Inquiry updated successfully."

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to update inquiry."
            } finally {
                _isLoading.value = false
            }
        }
    }

    // UPDATE INQUIRY DETAILS AND MANAGE ATTACHED IMAGES
    fun updateInquiryDetailsWithImages(
        context: Context,
        inquiry: Inquiry,
        category: String,
        subject: String,
        description: String,
        newImageUris: List<Uri>,
        removedImages: List<InquiryImage>
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                // Get the latest images from the database.
                val currentImages = repository.getInquiryImages(inquiry.id)

                val removedIds = removedImages.map { it.id }.toSet()

                require(removedIds.size == removedImages.size) {
                    "An image was selected for removal more than once."
                }

                require(
                    removedImages.all { removed ->
                        currentImages.any { it.id == removed.id }
                    }
                ) {
                    "One or more images are no longer available. Please refresh."
                }

                // Enforce the maximum of three images.
                val remainingCount = currentImages.count {
                    it.id !in removedIds
                }

                require(remainingCount + newImageUris.size <= 3) {
                    "An inquiry can have a maximum of 3 images."
                }

                // Prepare the new images for upload.
                val uploads = newImageUris.map { uri ->
                    prepareInquiryImageUpload(context, uri)
                }

                // Save the inquiry text and category.
                repository.updateInquiryDetails(
                    inquiryId = inquiry.id,
                    category = category,
                    subject = subject,
                    description = description
                )

                // Remove images marked for deletion first.
                removedImages.forEach { image ->
                    repository.deleteInquiryImage(
                        inquiryId = inquiry.id,
                        imageId = image.id
                    )
                }

// Upload newly selected images after freeing available slots.
                if (uploads.isNotEmpty()) {
                    repository.uploadInquiryImages(
                        inquiry = inquiry,
                        images = uploads
                    )
                }

                // Refresh the inquiry and its attachments.
                refreshInquiries()

                _inquiryImages.value =
                    repository.getInquiryImages(inquiry.id)

                _successMessage.value =
                    "Inquiry updated successfully."

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to update inquiry."

                // Reload attachments in case some operations succeeded
                // before another operation encountered an error.
                runCatching {
                    _inquiryImages.value =
                        repository.getInquiryImages(inquiry.id)
                }

                runCatching {
                    refreshInquiries()
                }

            } finally {
                _isLoading.value = false
            }
        }
    }
    // VALIDATE AND PREPARE A NEW IMAGE
    private fun prepareInquiryImageUpload(
        context: Context,
        uri: Uri
    ): InquiryImageUpload {

        val mimeType = context.contentResolver.getType(uri)
            ?: throw Exception("Unable to identify image format.")

        require(
            mimeType in listOf(
                "image/jpeg",
                "image/png",
                "image/webp"
            )
        ) {
            "Only JPEG, PNG, and WebP images are supported."
        }

        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mimeType)
            ?: throw Exception("Unsupported image format.")

        val bytes = context.contentResolver
            .openInputStream(uri)
            ?.use { it.readBytes() }
            ?: throw Exception("Unable to read selected image.")

        require(bytes.isNotEmpty()) {
            "The selected image is empty."
        }

        require(bytes.size <= 5 * 1024 * 1024) {
            "Each image must be 5 MB or smaller."
        }

        return InquiryImageUpload(
            bytes = bytes,
            extension = extension.lowercase()
        )
    }
    // UPDATE INQUIRY STATUS
    fun updateInquiryStatus(
        inquiryId: String,
        status: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                repository.updateInquiryStatus(
                    inquiryId,
                    status
                )

                refreshInquiries()

                _successMessage.value =
                    "Inquiry status updated successfully."

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to update inquiry."
            } finally {
                _isLoading.value = false
            }
        }
    }


    // LEGACY MESSAGE FUNCTIONS

    fun loadMessages(inquiryId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _messages.value =
                    repository.getMessages(inquiryId)
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load messages."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendMessage(
        inquiryId: String,
        message: String
    ) {
        viewModelScope.launch {
            _errorMessage.value = null
            _successMessage.value = null

            try {
                repository.sendMessage(
                    inquiryId,
                    message
                )

                _successMessage.value =
                    "Message sent successfully."

                loadMessages(inquiryId)

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to send message."
            }
        }
    }


    // CLEAR NOTIFICATIONS

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
