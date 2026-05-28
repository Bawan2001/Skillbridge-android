package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.Application
import com.skillbridge.data.repository.ApplicationRepository
import kotlinx.coroutines.launch

data class ApplicationState(
    val isLoading: Boolean = false,
    val applications: List<Application> = emptyList(),
    val error: String? = null
)

class ApplicationViewModel(
    private val applicationRepository: ApplicationRepository = ApplicationRepository()
) : ViewModel() {

    private val _state = mutableStateOf(ApplicationState())
    val state: State<ApplicationState> = _state

    fun loadUserApplications(userId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            applicationRepository.getApplicationsByUser(userId).fold(
                onSuccess = { applications ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        applications = applications,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load applications."
                    )
                }
            )
        }
    }

    fun loadJobApplications(jobId: String, companyId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            applicationRepository.getApplicationsByJob(jobId, companyId).fold(
                onSuccess = { applications ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        applications = applications,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load job applications."
                    )
                }
            )
        }
    }

    fun updateStatus(applicationId: String, status: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            applicationRepository.updateApplicationStatus(applicationId, status).fold(
                onSuccess = {
                    val updatedApplications = _state.value.applications.map { app ->
                        if (app.applicationId == applicationId) app.copy(status = status) else app
                    }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        applications = updatedApplications,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to update application status."
                    )
                }
            )
        }
    }

    fun deleteApplication(applicationId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            applicationRepository.deleteApplication(applicationId).fold(
                onSuccess = {
                    val updatedApplications = _state.value.applications.filter { it.applicationId != applicationId }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        applications = updatedApplications,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to delete application."
                    )
                }
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
