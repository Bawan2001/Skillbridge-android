package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.Application
import com.skillbridge.data.model.Job
import com.skillbridge.data.repository.ApplicationRepository
import com.skillbridge.data.repository.JobRepository
import kotlinx.coroutines.launch

data class JobDetailState(
    val isLoading: Boolean = false,
    val job: Job? = null,
    val error: String? = null,
    val hasApplied: Boolean = false,
    val isApplySuccess: Boolean = false
)

class JobDetailViewModel(
    private val jobRepository: JobRepository = JobRepository(),
    private val applicationRepository: ApplicationRepository = ApplicationRepository()
) : ViewModel() {

    private val _state = mutableStateOf(JobDetailState())
    val state: State<JobDetailState> = _state

    fun loadJob(jobId: String, userId: String? = null) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            jobRepository.getJob(jobId).fold(
                onSuccess = { job ->
                    if (userId != null) {
                        applicationRepository.getApplicationsByUser(userId).fold(
                            onSuccess = { userApplications ->
                                val hasApplied = userApplications.any { it.jobId == jobId }
                                _state.value = _state.value.copy(
                                    isLoading = false,
                                    job = job,
                                    hasApplied = hasApplied,
                                    error = null
                                )
                            },
                            onFailure = { exception ->
                                _state.value = _state.value.copy(
                                    isLoading = false,
                                    job = job,
                                    hasApplied = false,
                                    error = null
                                )
                            }
                        )
                    } else {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            job = job,
                            hasApplied = false,
                            error = null
                        )
                    }
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load job details."
                    )
                }
            )
        }
    }

    fun applyForJob(application: Application) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isApplySuccess = false)
            applicationRepository.createApplication(application).fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        hasApplied = true,
                        isApplySuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to submit application."
                    )
                }
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun resetApplySuccess() {
        _state.value = _state.value.copy(isApplySuccess = false)
    }
}
