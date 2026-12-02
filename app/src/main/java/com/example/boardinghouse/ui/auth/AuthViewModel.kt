package com.example.boardinghouse.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boardinghouse.data.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val message: String? = null,
    val authenticated: Boolean = false,
    val needsEmailConfirmation: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor() : ViewModel() {

    private val repository = AuthRepository()

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun signIn(email: String, password: String) = launchAuth(
        isRegistration = false
    ) {
        repository.signIn(email.trim(), password)

        _state.value = AuthUiState(
            authenticated = repository.isSignedIn(),
            message = "Login successful."
        )
    }

    fun signUp(
        name: String,
        email: String,
        password: String,
        role: String,
        inviteCode: String
    ) = launchAuth(
        isRegistration = true
    ) {
        repository.signUp(
            fullName = name.trim(),
            email = email.trim(),
            password = password,
            role = role,
            inviteCode = inviteCode.trim()
        )

        val signedIn = repository.isSignedIn()

        _state.value = AuthUiState(
            authenticated = signedIn,
            needsEmailConfirmation = !signedIn,
            message = if (signedIn) {
                "Account created successfully."
            } else {
                "Account created. Check your email to confirm your account, then log in."
            }
        )
    }

    fun signOut() = viewModelScope.launch {
        runCatching {
            repository.signOut()
        }

        _state.value = AuthUiState(
            message = "You have been signed out."
        )
    }

    fun clearMessage() {
        _state.value = _state.value.copy(message = null)
    }

    private fun launchAuth(
        isRegistration: Boolean,
        block: suspend () -> Unit
    ) = viewModelScope.launch {
        _state.value = AuthUiState(loading = true)

        try {
            block()
        } catch (e: Exception) {
            _state.value = AuthUiState(
                message = friendlyAuthError(
                    error = e,
                    isRegistration = isRegistration
                )
            )
        }
    }

    /**
     * Converts backend exceptions into safe, readable UI messages.
     * Raw exception messages, request URLs, headers, and response details
     * are never sent to the login screen.
     */
    private fun friendlyAuthError(
        error: Throwable,
        isRegistration: Boolean
    ): String {
        val detail = buildString {
            append(error::class.simpleName.orEmpty())
            append(' ')
            append(error.message.orEmpty())
            append(' ')
            append(error.cause?.message.orEmpty())
        }.lowercase()

        return when {
            detail.contains("invalid_credentials") ||
                    detail.contains("invalid login credentials") ||
                    detail.contains("invalid email or password") ||
                    detail.contains("email or password is incorrect") -> {
                "Email or password is incorrect. Please try again."
            }

            detail.contains("email_not_confirmed") ||
                    detail.contains("email not confirmed") -> {
                "Please confirm your email address before logging in."
            }

            detail.contains("too_many_requests") ||
                    detail.contains("over_request_rate_limit") ||
                    detail.contains("rate limit") ||
                    detail.contains("too many requests") -> {
                "Too many attempts. Please wait a moment and try again."
            }

            detail.contains("user already registered") ||
                    detail.contains("already registered") ||
                    detail.contains("user_already_exists") -> {
                "An account with this email already exists. Try logging in instead."
            }

            detail.contains("weak_password") ||
                    detail.contains("password should") ||
                    detail.contains("password is too weak") -> {
                "Please choose a stronger password and try again."
            }

            detail.contains("invalid email") ||
                    detail.contains("email_address_invalid") -> {
                "Please enter a valid email address."
            }

            detail.contains("network") ||
                    detail.contains("unable to resolve host") ||
                    detail.contains("failed to connect") ||
                    detail.contains("connection refused") ||
                    detail.contains("sockettimeoutexception") ||
                    detail.contains("unknownhostexception") ||
                    detail.contains("timeout") ||
                    detail.contains("connection reset") -> {
                "Unable to connect. Check your internet connection and try again."
            }

            isRegistration -> {
                "We couldn't create your account. Please check your details and try again."
            }

            else -> {
                "We couldn't log you in. Please check your details and try again."
            }
        }
    }
}
