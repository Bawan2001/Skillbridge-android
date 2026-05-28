package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.Interview
import com.skillbridge.data.repository.InterviewRepository
import kotlinx.coroutines.launch

data class InterviewState(
    val isLoading: Boolean = false,
    val interviews: List<Interview> = emptyList(),
    val error: String? = null,
    val isCreateSuccess: Boolean = false,
    val isUpdateSuccess: Boolean = false,
    val isDeleteSuccess: Boolean = false
)

class InterviewViewModel(
    private val interviewRepository: InterviewRepository = InterviewRepository()
) : ViewModel() {

    private val _state = mutableStateOf(InterviewState())
    val state: State<InterviewState> = _state

    fun loadUserInterviews(userId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            interviewRepository.getInterviewsByUser(userId).fold(
                onSuccess = { interviews ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        interviews = interviews,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load interviews."
                    )
                }
            )
        }
    }

    fun loadCompanyInterviews(companyId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            interviewRepository.getInterviewsByCompany(companyId).fold(
                onSuccess = { interviews ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        interviews = interviews,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load company interviews."
                    )
                }
            )
        }
    }

    fun createInterview(interview: Interview) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isCreateSuccess = false)
            interviewRepository.createInterview(interview).fold(
                onSuccess = { createdInterview ->
                    val updatedInterviews = _state.value.interviews + createdInterview
                    _state.value = _state.value.copy(
                        isLoading = false,
                        interviews = updatedInterviews,
                        isCreateSuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to create interview."
                    )
                }
            )
        }
    }

    fun updateStatus(interviewId: String, status: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            interviewRepository.updateInterviewStatus(interviewId, status).fold(
                onSuccess = {
                    val updatedInterviews = _state.value.interviews.map { interview ->
                        if (interview.interviewId == interviewId) interview.copy(status = status) else interview
                    }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        interviews = updatedInterviews,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to update interview status."
                    )
                }
            )
        }
    }

    fun deleteInterview(interviewId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isDeleteSuccess = false)
            interviewRepository.deleteInterview(interviewId).fold(
                onSuccess = {
                    val updatedInterviews = _state.value.interviews.filter { it.interviewId != interviewId }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        interviews = updatedInterviews,
                        isDeleteSuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to delete interview."
                    )
                }
            )
        }
    }

    fun loadAllInterviews() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            interviewRepository.getAllInterviews().fold(
                onSuccess = { interviews ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        interviews = interviews,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load all interviews."
                    )
                }
            )
        }
    }

    fun updateInterview(interview: Interview) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isUpdateSuccess = false)
            interviewRepository.updateInterview(interview).fold(
                onSuccess = {
                    val updatedInterviews = _state.value.interviews.map { current ->
                        if (current.interviewId == interview.interviewId) interview else current
                    }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        interviews = updatedInterviews,
                        isUpdateSuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to update interview."
                    )
                }
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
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
}
