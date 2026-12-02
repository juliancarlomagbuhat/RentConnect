
package com.example.boardinghouse.ui.landlord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.tenant.Tenant
import com.example.boardinghouse.data.tenant.TenantAssignment
import com.example.boardinghouse.data.tenant.TenantRepository
import com.example.boardinghouse.data.tenant.TenantRoom
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TenantViewModel : ViewModel() {

    private val repository = TenantRepository()

    private val _tenants = MutableStateFlow<List<Tenant>>(emptyList())
    val tenants: StateFlow<List<Tenant>> = _tenants.asStateFlow()

    private val _rooms = MutableStateFlow<List<TenantRoom>>(emptyList())
    val rooms: StateFlow<List<TenantRoom>> = _rooms.asStateFlow()

    private val _assignments =
        MutableStateFlow<List<TenantAssignment>>(emptyList())
    val assignments: StateFlow<List<TenantAssignment>> =
        _assignments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadTenants() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _tenants.value = repository.getTenants()
                _rooms.value = repository.getActiveRooms()
                _assignments.value = repository.getActiveAssignments()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load tenant information."
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun assignTenant(tenantId: String, roomId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                repository.assignTenantToRoom(tenantId, roomId)

                _tenants.value = repository.getTenants()
                _rooms.value = repository.getActiveRooms()
                _assignments.value = repository.getActiveAssignments()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to assign tenant to room."
                _isLoading.value = false
            }
        }
    }
}
