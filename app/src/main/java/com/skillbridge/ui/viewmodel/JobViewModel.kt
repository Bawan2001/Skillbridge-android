package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.Job
import com.skillbridge.data.repository.JobRepository
import kotlinx.coroutines.launch

data class JobListState(
    val isLoading: Boolean = false,
    val jobs: List<Job> = emptyList(),
    val error: String? = null,
    val searchQuery: String = ""
)

class JobViewModel(
    private val jobRepository: JobRepository = JobRepository()
) : ViewModel() {

    private val _state = mutableStateOf(JobListState())
    val state: State<JobListState> = _state

    fun loadJobs() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            jobRepository.getAllJobs().fold(
                onSuccess = { jobs ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        jobs = jobs,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load jobs."
                    )
                }
            )
        }
    }

    fun loadJobsByCompany(companyId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            jobRepository.getJobsByCompany(companyId).fold(
                onSuccess = { jobs ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        jobs = jobs,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load company jobs."
                    )
                }
            )
        }
    }

    fun searchJobs(query: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, searchQuery = query)
            val result = if (query.isBlank()) {
                jobRepository.getAllJobs()
            } else {
                jobRepository.searchJobs(query)
            }
            result.fold(
                onSuccess = { jobs ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        jobs = jobs,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Search failed."
                    )
                }
            )
        }
    }

    fun deleteJob(jobId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            jobRepository.deleteJob(jobId).fold(
                onSuccess = {
                    val updatedJobs = _state.value.jobs.filter { it.jobId != jobId }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        jobs = updatedJobs,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to delete job."
                    )
                }
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
