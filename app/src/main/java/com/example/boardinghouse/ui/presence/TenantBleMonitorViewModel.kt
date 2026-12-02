
package com.example.boardinghouse.ui.presence

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.presence.TenantBlePresenceRepository
import com.example.boardinghouse.data.tenant.TenantHomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TenantBleMonitorState(
    val houseId: String? = null,
    val isLoading: Boolean = true,
    val isReporting: Boolean = false,
    val lastReportedAt: String? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class TenantBleMonitorViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val homeRepository = TenantHomeRepository()
    private val presenceRepository =
        TenantBlePresenceRepository(application)

    private val _state =
        MutableStateFlow(TenantBleMonitorState())

    val state: StateFlow<TenantBleMonitorState> =
        _state.asStateFlow()

    init {
        loadHouse()
    }

    private fun loadHouse() {
        viewModelScope.launch {
            try {
                val data = homeRepository.getTenantHomeData()

                _state.value = _state.value.copy(
                    houseId = data.house.id,
                    isLoading = false
                )
            } catch (error: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    errorMessage = error.message
                        ?: "Unable to load your assigned boarding house."
                )
            }
        }
    }

    fun reportDetection(rssi: Int) {
        val houseId = _state.value.houseId ?: return

        if (_state.value.isReporting) return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isReporting = true,
                errorMessage = null
            )

            try {
                presenceRepository.reportDetection(
                    houseId = houseId,
                    beaconId = com.example.boardinghouse.core.ble
                        .BleBeaconConfigStore
                        .serviceUuidFor(houseId)
                        .toString(),
                    rssi = rssi
                )

                _state.value = _state.value.copy(
                    isReporting = false,
                    lastReportedAt = java.time.Instant.now().toString(),
                    infoMessage = "Landlord beacon detected and reported to RentConnect."
                )
            } catch (error: Exception) {
                _state.value = _state.value.copy(
                    isReporting = false,
                    errorMessage = error.message
                        ?: "Beacon detected, but the report could not be saved."
                )
            }
        }
    }
}
