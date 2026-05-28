package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.AdminResource
import com.skillbridge.data.repository.AdminResourceRepository
import kotlinx.coroutines.launch

data class AdminResourceState(
    val isLoading: Boolean = false,
    val resources: List<AdminResource> = emptyList(),
    val error: String? = null,
    val isCreateSuccess: Boolean = false,
    val isUpdateSuccess: Boolean = false,
    val isDeleteSuccess: Boolean = false
)

class AdminResourceViewModel(
    private val repository: AdminResourceRepository = AdminResourceRepository()
) : ViewModel() {

    private val _state = mutableStateOf(AdminResourceState())
    val state: State<AdminResourceState> = _state

    fun loadResources() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getAllResources().fold(
                onSuccess = { resources ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        resources = resources,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load resources."
                    )
                }
            )
        }
    }

    fun createResource(resource: AdminResource) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isCreateSuccess = false)
            repository.createResource(resource).fold(
                onSuccess = { created ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        resources = listOf(created) + _state.value.resources,
                        isCreateSuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to create resource."
                    )
                }
            )
        }
    }

    fun updateResource(resource: AdminResource) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isUpdateSuccess = false)
            repository.updateResource(resource).fold(
                onSuccess = {
                    val updatedList = _state.value.resources.map {
                        if (it.resourceId == resource.resourceId) resource.copy(lastUpdated = System.currentTimeMillis()) else it
                    }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        resources = updatedList,
                        isUpdateSuccess = true,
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

    fun deleteResource(resourceId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isDeleteSuccess = false)
            repository.deleteResource(resourceId).fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        resources = _state.value.resources.filter { it.resourceId != resourceId },
                        isDeleteSuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to delete resource."
                    )
                }
            )
        }
    }

    fun resetCreateSuccess() {
        _state.value = _state.value.copy(isCreateSuccess = false)
    }

    fun resetUpdateSuccess() {
        _state.value = _state.value.copy(isUpdateSuccess = false)
    }

    fun resetDeleteSuccess() {
        _state.value = _state.value.copy(isDeleteSuccess = false)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
