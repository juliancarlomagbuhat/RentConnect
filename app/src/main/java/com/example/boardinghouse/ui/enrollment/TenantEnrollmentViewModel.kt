package com.example.boardinghouse.ui.enrollment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.core.ble.TenantPresenceMonitoringService
import com.example.boardinghouse.data.enrollment.TenantDeviceEnrollmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.int
import java.time.Instant
import java.util.UUID

 data class TenantEnrollmentUiState(
    val scannedHouseId: String? = null,
    val scannedToken: String? = null,
    val expiresAt: String? = null,
    val isRegistering: Boolean = false,
    val isRegistered: Boolean = false,
    val errorMessage: String? = null
)

class TenantEnrollmentViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TenantDeviceEnrollmentRepository(application)
    private val _state = MutableStateFlow(TenantEnrollmentUiState())
    val state: StateFlow<TenantEnrollmentUiState> = _state.asStateFlow()

    fun acceptScannedPayload(raw: String) {
        if (_state.value.scannedToken != null || _state.value.isRegistered) return
        try {
            val root = Json.parseToJsonElement(raw).jsonObject
            val type = root["type"]?.jsonPrimitive?.content
            val version = root["version"]?.jsonPrimitive?.int
            val houseId = root["house_id"]?.jsonPrimitive?.content
            val token = root["token"]?.jsonPrimitive?.content
            val expiry = root["expires_at"]?.jsonPrimitive?.content

            require(type == "rentconnect_device_enrollment") { "This QR code is not a RentConnect enrollment code." }
            require(version == 1) { "This enrollment QR code version is not supported. Generate a new code." }
            require(!houseId.isNullOrBlank() && runCatching { UUID.fromString(houseId) }.isSuccess) {
                "The QR code contains an invalid boarding house ID."
            }
            require(!token.isNullOrBlank() && token.matches(Regex("^[a-fA-F0-9]{64}$"))) {
                "The QR code contains an invalid enrollment token."
            }
            require(!expiry.isNullOrBlank()) { "The QR code is missing its expiration time." }
            val expiryInstant = Instant.parse(expiry)
            require(expiryInstant.isAfter(Instant.now())) { "This enrollment QR code has expired. Ask your landlord to generate a new one." }

            _state.value = _state.value.copy(
                scannedHouseId = houseId,
                scannedToken = token,
                expiresAt = expiry,
                errorMessage = null
            )
        } catch (error: Exception) {
            _state.value = _state.value.copy(
                errorMessage = error.message ?: "Unable to read this enrollment QR code."
            )
        }
    }

    fun registerDevice() {
        val token = _state.value.scannedToken ?: return
        if (_state.value.isRegistering || _state.value.isRegistered) return
        viewModelScope.launch {
            _state.value = _state.value.copy(isRegistering = true, errorMessage = null)
            try {
                repository.enroll(token)
                val houseId = _state.value.scannedHouseId
                    ?: throw IllegalStateException("The boarding house could not be identified.")
                val prefs = getApplication<android.app.Application>().getSharedPreferences(
                    TenantPresenceMonitoringService.PREFS,
                    android.content.Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(TenantPresenceMonitoringService.KEY_HOUSE_ID, houseId)
                    .putBoolean(TenantPresenceMonitoringService.KEY_DEVICE_REGISTERED, true)
                    .apply()
                _state.value = _state.value.copy(isRegistering = false, isRegistered = true)
            } catch (error: Exception) {
                _state.value = _state.value.copy(
                    isRegistering = false,
                    errorMessage = error.message ?: "Device registration failed. Please try again."
                )
            }
        }
    }

    fun scanAgain() {
        _state.value = TenantEnrollmentUiState()
    }
}
