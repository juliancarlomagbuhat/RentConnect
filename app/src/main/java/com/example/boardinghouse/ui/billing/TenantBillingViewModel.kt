
package com.example.boardinghouse.ui.billing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.billing.BillingRecord
import com.example.boardinghouse.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TenantBillingViewModel : ViewModel() {

    private val _billingRecords =
        MutableStateFlow<List<BillingRecord>>(emptyList())
    val billingRecords: StateFlow<List<BillingRecord>> =
        _billingRecords.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    fun loadBillingRecords() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val userId = SupabaseProvider.client.auth
                    .currentUserOrNull()?.id
                    ?: throw Exception("You must be signed in.")

                _billingRecords.value = SupabaseProvider.client
                    .from("billing_records")
                    .select {
                        filter {
                            eq("tenant_id", userId)
                        }
                    }
                    .decodeList<BillingRecord>()

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load billing records."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
