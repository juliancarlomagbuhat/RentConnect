
package com.example.boardinghouse.ui.landlord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.house.CreatedHouse
import com.example.boardinghouse.data.house.HouseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HouseViewModel : ViewModel() {

    private val repository = HouseRepository()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _createdHouse = MutableStateFlow<CreatedHouse?>(null)
    val createdHouse: StateFlow<CreatedHouse?> = _createdHouse.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadMyHouse() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _createdHouse.value = repository.getMyHouse()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load boarding house."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createHouse(name: String, address: String) {
        if (name.isBlank()) {
            _errorMessage.value = "Boarding house name is required."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _createdHouse.value = repository.createHouse(
                    name = name,
                    address = address
                )
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to create boarding house."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
