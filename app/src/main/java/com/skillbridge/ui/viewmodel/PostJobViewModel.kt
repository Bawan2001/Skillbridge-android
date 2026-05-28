package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.Job
import com.skillbridge.data.repository.JobRepository
import kotlinx.coroutines.launch

data class PostJobState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val job: Job? = null
)

class PostJobViewModel(
    private val jobRepository: JobRepository = JobRepository()
) : ViewModel() {

    private val _state = mutableStateOf(PostJobState())
    val state: State<PostJobState> = _state

    fun createJob(job: Job) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isSuccess = false)
            jobRepository.createJob(job).fold(
                onSuccess = { createdJob ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isSuccess = true,
                        job = createdJob,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to create job."
                    )
                }
            )
        }
    }

    fun updateJob(job: Job) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isSuccess = false)
            jobRepository.updateJob(job).fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isSuccess = true,
                        job = job,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to update job."
                    )
                }
            )
        }
    }

    fun loadJob(jobId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            jobRepository.getJob(jobId).fold(
                onSuccess = { loadedJob ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        job = loadedJob,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load job."
                    )
                }
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun resetSuccess() {
        _state.value = _state.value.copy(isSuccess = false)
    }
}
