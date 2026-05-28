package com.skillbridge.ui.viewmodel

import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.Resource
import com.skillbridge.data.repository.ResourceRepository
import kotlinx.coroutines.launch

data class ResourceState(
    val isLoading: Boolean = false,
    val resource: Resource? = null,
    val error: String? = null,
    val isUploadSuccess: Boolean = false,
    val isSaveSuccess: Boolean = false
)

class ResourceViewModel(
    private val resourceRepository: ResourceRepository = ResourceRepository()
) : ViewModel() {

    private val _state = mutableStateOf(ResourceState())
    val state: State<ResourceState> = _state

    fun loadResource(userId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            resourceRepository.getResource(userId).fold(
                onSuccess = { resource ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        resource = resource,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load resource."
                    )
                }
            )
        }
    }

    fun uploadCV(userId: String, uri: Uri, fileName: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isUploadSuccess = false)
            resourceRepository.uploadCV(userId, uri, fileName).fold(
                onSuccess = { downloadUrl ->
                    // Reload the resource to get the updated CV URL
                    resourceRepository.getResource(userId).fold(
                        onSuccess = { resource ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                resource = resource,
                                isUploadSuccess = true,
                                error = null
                            )
                        },
                        onFailure = { exception ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                isUploadSuccess = true,
                                error = null
                            )
                        }
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to upload CV."
                    )
                }
            )
        }
    }

    fun updateResource(resource: Resource) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isSaveSuccess = false)
            resourceRepository.updateResource(resource).fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        resource = resource,
                        isSaveSuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to update resource."
                    )
                }
            )
        }
    }

    fun deleteCv(userId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val fileName = _state.value.resource?.cvFileName ?: ""
            resourceRepository.deleteCv(userId, fileName).fold(
                onSuccess = {
                    // Reload to get the updated resource without CV
                    resourceRepository.getResource(userId).fold(
                        onSuccess = { resource ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                resource = resource,
                                error = null
                            )
                        },
                        onFailure = { exception ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                error = null
                            )
                        }
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to delete CV."
                    )
                }
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun resetUploadSuccess() {
        _state.value = _state.value.copy(isUploadSuccess = false)
    }

    fun resetSaveSuccess() {
        _state.value = _state.value.copy(isSaveSuccess = false)
    }
}
