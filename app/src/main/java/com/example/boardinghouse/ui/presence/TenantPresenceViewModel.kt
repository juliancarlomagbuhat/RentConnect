package com.example.boardinghouse.ui.presence

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.presence.TenantPresenceRecord
import com.example.boardinghouse.data.presence.TenantPresenceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TenantPresenceViewModel : ViewModel() {

    private val repository = TenantPresenceRepository()

    private val _tenants = MutableStateFlow<List<TenantPresenceRecord>>(emptyList())
    val tenants: StateFlow<List<TenantPresenceRecord>> = _tenants.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadPresence(houseId: String) {
        if (_isLoading.value) return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _tenants.value = repository.getTenantPresence(houseId)
            } catch (e: Exception) {
                // Keep technical response details out of the landlord-facing UI.
                _errorMessage.value =
                    "Unable to load tenant presence. Check your connection and confirm that the presence SQL setup has been applied in Supabase."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
