package com.example.boardinghouse.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class SignedInViewModel @Inject constructor() : ViewModel() {
    private val repository = AuthRepository()
    fun signOut(onDone: () -> Unit) { viewModelScope.launch { runCatching { repository.signOut() }; onDone() } }
}
