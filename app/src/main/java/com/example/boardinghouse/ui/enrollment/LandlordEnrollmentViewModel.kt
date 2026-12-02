package com.example.boardinghouse.ui.enrollment

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.enrollment.DeviceEnrollmentRepository
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

data class EnrollmentQrUiState(
    val isGenerating: Boolean = false,
    val qrBitmap: Bitmap? = null,
    val expiresAt: String? = null,
    val errorMessage: String? = null
)

class LandlordEnrollmentViewModel : ViewModel() {
    private val repository = DeviceEnrollmentRepository()

    private val _state = MutableStateFlow(EnrollmentQrUiState())
    val state: StateFlow<EnrollmentQrUiState> = _state.asStateFlow()

    fun generateQr(houseId: String) {
        if (_state.value.isGenerating) return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isGenerating = true,
                errorMessage = null
            )

            try {
                val response = repository.createEnrollmentToken(houseId)

                // The QR carries a versioned payload. The tenant scanner will
                // validate this shape before submitting the token to Supabase.
                val payload = buildJsonObject {
                    put("type", "rentconnect_device_enrollment")
                    put("version", 1)
                    put("house_id", houseId)
                    put("token", response.enrollmentToken)
                    put("expires_at", response.expiresAt)
                }.toString()

                val bitmap = withContext(Dispatchers.Default) {
                    createQrBitmap(payload)
                }

                _state.value = EnrollmentQrUiState(
                    qrBitmap = bitmap,
                    expiresAt = response.expiresAt
                )
            } catch (error: Exception) {
                _state.value = _state.value.copy(
                    errorMessage = error.message
                        ?.takeIf { it.isNotBlank() }
                        ?.let { "Unable to generate an enrollment QR code. Please check your connection and try again." }
                        ?: "Unable to generate an enrollment QR code. Please try again."
                )
            } finally {
                _state.value = _state.value.copy(isGenerating = false)
            }
        }
    }

    fun clearQr() {
        _state.value = EnrollmentQrUiState()
    }

    private fun createQrBitmap(contents: String): Bitmap {
        val size = 768
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
        )
        val matrix = QRCodeWriter().encode(
            contents,
            BarcodeFormat.QR_CODE,
            size,
            size,
            hints
        )
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(
                    x,
                    y,
                    if (matrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE
                )
            }
        }
        return bitmap
    }
}
