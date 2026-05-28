package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.Company
import com.skillbridge.data.repository.CompanyRepository
import kotlinx.coroutines.launch

data class CompanyState(
    val isLoading: Boolean = false,
    val company: Company? = null,
    val companies: List<Company> = emptyList(),
    val error: String? = null,
    val isCreateSuccess: Boolean = false,
    val isUpdateSuccess: Boolean = false
)

class CompanyViewModel(
    private val companyRepository: CompanyRepository = CompanyRepository()
) : ViewModel() {

    private val _state = mutableStateOf(CompanyState())
    val state: State<CompanyState> = _state

    fun loadCompany(companyId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            companyRepository.getCompany(companyId).fold(
                onSuccess = { company ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        company = company,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load company."
                    )
                }
            )
        }
    }

    fun loadCompaniesByOwner(ownerId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            companyRepository.getCompaniesByOwner(ownerId).fold(
                onSuccess = { companies ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        companies = companies,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load companies."
                    )
                }
            )
        }
    }

    fun loadAllCompanies() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            companyRepository.getAllCompanies().fold(
                onSuccess = { companies ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        companies = companies,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load companies."
                    )
                }
            )
        }
    }

    fun createCompany(company: Company) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isCreateSuccess = false)
            companyRepository.createCompany(company).fold(
                onSuccess = { createdCompany ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isCreateSuccess = true,
                        company = createdCompany,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to create company."
                    )
                }
            )
        }
    }

    fun updateCompany(company: Company) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isUpdateSuccess = false)
            companyRepository.updateCompany(company).fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isUpdateSuccess = true,
                        company = company,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to update company."
                    )
                }
            )
        }
    }

    fun approveCompany(companyId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            companyRepository.approveCompany(companyId).fold(
                onSuccess = {
                    // Update the local list to reflect approval
                    val updatedCompanies = _state.value.companies.map { company ->
                        if (company.companyId == companyId) company.copy(isApproved = true) else company
                    }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        companies = updatedCompanies,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to approve company."
                    )
                }
            )
        }
    }

    fun loadPendingCompanies() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            companyRepository.getPendingCompanies().fold(
                onSuccess = { companies ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        companies = companies,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load pending companies."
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
}
