package com.example.boardinghouse.data.announcement

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AnnouncementViewModel : ViewModel() {

    private val repository = AnnouncementRepository()

    private val _announcements =
        MutableStateFlow<List<Announcement>>(emptyList())
    val announcements: StateFlow<List<Announcement>> =
        _announcements.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _announcementImageUrls =
        MutableStateFlow<Map<String, String>>(emptyMap())
    val announcementImageUrls: StateFlow<Map<String, String>> =
        _announcementImageUrls.asStateFlow()

    fun loadAnnouncements() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _announcements.value = repository.getAnnouncements()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load announcements."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createAnnouncement(
        title: String,
        body: String,
        context: Context,
        imageUri: Uri?
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                require(title.isNotBlank()) {
                    "Announcement title is required."
                }
                require(body.isNotBlank()) {
                    "Announcement body is required."
                }

                repository.createAnnouncement(
                    title = title,
                    body = body,
                    context = context,
                    imageUri = imageUri
                )

                _successMessage.value =
                    "Announcement published successfully."
                _announcements.value = repository.getAnnouncements()
                refreshAnnouncementImageCache()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to publish announcement."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateAnnouncement(
        announcement: Announcement,
        title: String,
        body: String,
        context: Context,
        newImageUri: Uri?,
        removeExistingImage: Boolean
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                require(title.isNotBlank()) {
                    "Announcement title is required."
                }
                require(body.isNotBlank()) {
                    "Announcement details are required."
                }

                repository.updateAnnouncement(
                    announcement = announcement,
                    title = title,
                    body = body,
                    context = context,
                    newImageUri = newImageUri,
                    removeExistingImage = removeExistingImage
                )

                // Remove the old signed URL. The screen/list can request a fresh
                // URL for the updated image path.
                _announcementImageUrls.value =
                    _announcementImageUrls.value - announcement.id

                _announcements.value = repository.getAnnouncements()
                refreshAnnouncementImageCache()

                _successMessage.value =
                    "Announcement updated successfully."
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to update announcement."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAnnouncementImage(announcement: Announcement) {
        val imagePath = announcement.imagePath ?: return

        // Avoid generating another URL if one is already loaded.
        if (_announcementImageUrls.value.containsKey(announcement.id)) {
            return
        }

        viewModelScope.launch {
            try {
                val imageUrl = repository.getAnnouncementImageUrl(imagePath)

                _announcementImageUrls.value =
                    _announcementImageUrls.value + (announcement.id to imageUrl)
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load announcement image."
            }
        }
    }

    fun loadAnnouncementImages(announcements: List<Announcement>) {
        announcements.forEach { announcement ->
            if (announcement.imagePath != null) {
                loadAnnouncementImage(announcement)
            }
        }
    }

    private fun refreshAnnouncementImageCache() {
        // Drop cached URLs for records whose image is now null.
        val imageIds = _announcements.value
            .filter { it.imagePath != null }
            .map { it.id }
            .toSet()

        _announcementImageUrls.value =
            _announcementImageUrls.value.filterKeys { it in imageIds }

        loadAnnouncementImages(_announcements.value)
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
