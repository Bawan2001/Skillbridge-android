package com.skillbridge.ui.viewmodel

import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.User
import com.skillbridge.data.repository.AuthRepository
import com.skillbridge.data.repository.UserRepository
import kotlinx.coroutines.launch

data class ProfileState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val isUpdateSuccess: Boolean = false,
    val profileImageUrl: String? = null
)

class ProfileViewModel(
    private val userRepository: UserRepository = UserRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _state = mutableStateOf(ProfileState())
    val state: State<ProfileState> = _state

    fun loadProfile(userId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            userRepository.getUser(userId).fold(
                onSuccess = { user ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        user = user,
                        profileImageUrl = user.profileImageUrl,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load profile."
                    )
                }
            )
        }
    }

    fun updateProfile(user: User) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isUpdateSuccess = false)
            userRepository.updateUser(user).fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        user = user,
                        isUpdateSuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to update profile."
                    )
                }
            )
        }
    }

    fun uploadProfileImage(userId: String, uri: Uri) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            userRepository.uploadProfileImage(userId, uri).fold(
                onSuccess = { imageUrl ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        profileImageUrl = imageUrl,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to upload profile image."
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
                _state.value = ProfileState()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Sign out failed."
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun resetUpdateSuccess() {
        _state.value = _state.value.copy(isUpdateSuccess = false)
    }
}
