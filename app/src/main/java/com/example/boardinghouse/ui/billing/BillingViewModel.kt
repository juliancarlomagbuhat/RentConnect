
package com.example.boardinghouse.ui.billing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.billing.BillingRecord
import com.example.boardinghouse.data.billing.BillingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BillingViewModel : ViewModel() {

    private val repository = BillingRepository()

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

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> =
        _successMessage.asStateFlow()

    fun loadBillingRecords() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _billingRecords.value =
                    repository.getBillingRecords()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load billing records."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createBillingRecord(
        tenantId: String,
        roomId: String?,
        title: String,
        description: String,
        amountDue: Double,
        dueDate: String
    ) {
        viewModelScope.launch {
            _errorMessage.value = null
            _successMessage.value = null

            try {
                repository.createBillingRecord(
                    tenantId = tenantId,
                    roomId = roomId,
                    title = title,
                    description = description,
                    amountDue = amountDue,
                    dueDate = dueDate
                )

                _successMessage.value =
                    "Billing record created successfully."

                loadBillingRecords()

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to create billing record."
            }
        }
    }

    fun updatePayment(
        billingId: String,
        amountReceived: Double,
        amountDue: Double
    ) {
        viewModelScope.launch {
            _errorMessage.value = null
            _successMessage.value = null

            try {
                repository.updatePayment(
                    billingId = billingId,
                    amountReceived = amountReceived,
                    amountDue = amountDue
                )

                _successMessage.value =
                    "Payment status updated successfully."

                loadBillingRecords()

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to update payment."
            }
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
