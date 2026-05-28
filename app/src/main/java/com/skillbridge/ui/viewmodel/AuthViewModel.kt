package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.User
import com.skillbridge.data.repository.AuthRepository
import com.skillbridge.data.repository.UserRepository
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val isSignUpSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _state = mutableStateOf(AuthState(isAuthenticated = authRepository.isLoggedIn()))
    val state: State<AuthState> = _state

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            authRepository.getCurrentUser().fold(
                onSuccess = { user ->
                    _state.value = _state.value.copy(
                        isAuthenticated = true,
                        user = user
                    )
                },
                onFailure = {
                    // Not logged in or failed to load profile
                }
            )
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            authRepository.signIn(email, password).fold(
                onSuccess = { user ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        user = user,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Sign in failed. Please try again."
                    )
                }
            )
        }
    }

    fun signUp(email: String, password: String, name: String, role: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isSignUpSuccess = false)
            authRepository.signUp(name, email, password, role).fold(
                onSuccess = { user ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        user = user,
                        isSignUpSuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Sign up failed. Please try again."
                    )
                }
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                authRepository.signOut()
                _state.value = AuthState()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Sign out failed."
                )
            }
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            authRepository.resetPassword(email).fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Password reset failed."
                    )
                }
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
