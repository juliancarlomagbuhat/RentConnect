package com.example.boardinghouse.ui.landlord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.room.BoardingRoom
import com.example.boardinghouse.data.room.RoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoomViewModel : ViewModel() {

    private val repository = RoomRepository()

    private val _rooms = MutableStateFlow<List<BoardingRoom>>(emptyList())
    val rooms: StateFlow<List<BoardingRoom>> = _rooms.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    fun loadRooms(houseId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _rooms.value = repository.getRooms(houseId)
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to load rooms."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addRoom(
        houseId: String,
        roomNumber: String,
        monthlyRent: String
    ) {
        val rent = monthlyRent.toDoubleOrNull()

        if (roomNumber.isBlank()) {
            _errorMessage.value = "Room number is required."
            return
        }

        if (rent == null || rent <= 0) {
            _errorMessage.value = "Enter a valid monthly rent."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                repository.addRoom(
                    houseId = houseId,
                    roomNumber = roomNumber,
                    monthlyRent = rent
                )

                _rooms.value = repository.getRooms(houseId)
                _successMessage.value = "Room added successfully!"
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to add room."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateRoom(
        roomId: String,
        roomNumber: String,
        monthlyRent: String,
        isActive: Boolean,
        houseId: String
    ) {
        val rent = monthlyRent.toDoubleOrNull()

        if (roomNumber.isBlank()) {
            _errorMessage.value = "Room number is required."
            return
        }

        if (rent == null || rent <= 0) {
            _errorMessage.value = "Enter a valid monthly rent."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                repository.updateRoom(
                    roomId = roomId,
                    roomNumber = roomNumber,
                    monthlyRent = rent,
                    isActive = isActive
                )

                _rooms.value = repository.getRooms(houseId)
                _successMessage.value = "Room updated successfully!"
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to update room."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
