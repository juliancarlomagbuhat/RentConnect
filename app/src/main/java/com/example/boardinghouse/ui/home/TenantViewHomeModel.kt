
package com.example.boardinghouse.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.tenant.TenantHomeData
import com.example.boardinghouse.data.tenant.TenantHomeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.UnknownHostException
import java.net.ConnectException
import java.net.SocketTimeoutException

class TenantHomeViewModel : ViewModel() {

    private val repository = TenantHomeRepository()

    private val _homeData = MutableStateFlow<TenantHomeData?>(null)
    val homeData: StateFlow<TenantHomeData?> = _homeData.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadTenantHome() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _homeData.value = repository.getTenantHomeData()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _errorMessage.value = when {
                    e.findCause<UnknownHostException>() != null ||
                            e.findCause<ConnectException>() != null ||
                            e.findCause<SocketTimeoutException>() != null ||
                            e.findCause<IOException>() != null -> {
                        "No internet connection. Please check your Wi-Fi or mobile data and try again."
                    }

                    else -> {
                        "Unable to load your dashboard. Please try again."
                    }
                }

            } finally {
                _isLoading.value = false
            }
        }
    }

    private inline fun <reified T : Throwable> Throwable.findCause(): T? {
        var current: Throwable? = this

        while (current != null) {
            if (current is T) return current
            current = current.cause
        }

        return null
    }
}
