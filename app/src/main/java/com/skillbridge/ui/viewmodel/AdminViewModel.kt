package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.Company
import com.skillbridge.data.model.Contact
import com.skillbridge.data.model.User
import com.skillbridge.data.repository.ApplicationRepository
import com.skillbridge.data.repository.CompanyRepository
import com.skillbridge.data.repository.ContactRepository
import com.skillbridge.data.repository.JobRepository
import com.skillbridge.data.repository.UserRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

data class AdminStats(
    val totalUsers: Int = 0,
    val totalJobs: Int = 0,
    val totalApplications: Int = 0,
    val totalCompanies: Int = 0
)

data class AdminState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val pendingCompanies: List<Company> = emptyList(),
    val contacts: List<Contact> = emptyList(),
    val error: String? = null,
    val stats: AdminStats = AdminStats()
)

class AdminViewModel(
    private val userRepository: UserRepository = UserRepository(),
    private val companyRepository: CompanyRepository = CompanyRepository(),
    private val jobRepository: JobRepository = JobRepository(),
    private val applicationRepository: ApplicationRepository = ApplicationRepository(),
    private val contactRepository: ContactRepository = ContactRepository()
) : ViewModel() {

    private val _state = mutableStateOf(AdminState())
    val state: State<AdminState> = _state

    fun loadUsers() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            userRepository.getAllUsers().fold(
                onSuccess = { users ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        users = users,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load users."
                    )
                }
            )
        }
    }

    fun loadPendingCompanies() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            companyRepository.getPendingCompanies().fold(
                onSuccess = { pendingCompanies ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        pendingCompanies = pendingCompanies,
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

    fun approveCompany(companyId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            companyRepository.approveCompany(companyId).fold(
                onSuccess = {
                    val updatedPending = _state.value.pendingCompanies.filter { it.companyId != companyId }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        pendingCompanies = updatedPending,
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

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            userRepository.deleteUser(userId).fold(
                onSuccess = {
                    val updatedUsers = _state.value.users.filter { it.userId != userId }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        users = updatedUsers,
                        stats = _state.value.stats.copy(totalUsers = updatedUsers.size),
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to delete user."
                    )
                }
            )
        }
    }

    fun loadContacts() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            contactRepository.getAllContacts().fold(
                onSuccess = { contacts ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        contacts = contacts,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load contacts."
                    )
                }
            )
        }
    }

    fun markContactRead(contactId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(error = null)
            contactRepository.markAsRead(contactId).fold(
                onSuccess = {
                    val updatedContacts = _state.value.contacts.map { contact ->
                        if (contact.contactId == contactId) contact.copy(isRead = true) else contact
                    }
                    _state.value = _state.value.copy(
                        contacts = updatedContacts,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        error = exception.message ?: "Failed to mark contact as read."
                    )
                }
            )
        }
    }

    fun loadStats() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val usersDeferred = async { userRepository.getAllUsers() }
                val jobsDeferred = async { jobRepository.getAllJobs() }
                val companiesDeferred = async { companyRepository.getAllCompanies() }
                val applicationsDeferred = async { applicationRepository.getAllApplicationsCount() }

                val usersResult = usersDeferred.await()
                val jobsResult = jobsDeferred.await()
                val companiesResult = companiesDeferred.await()
                val applicationsResult = applicationsDeferred.await()

                if (usersResult.isSuccess && jobsResult.isSuccess && companiesResult.isSuccess) {
                    val users = usersResult.getOrThrow()
                    val jobs = jobsResult.getOrThrow()
                    val companies = companiesResult.getOrThrow()
                    val totalApplications = applicationsResult.getOrDefault(0)

                    _state.value = _state.value.copy(
                        isLoading = false,
                        users = users,
                        stats = AdminStats(
                            totalUsers = users.size,
                            totalJobs = jobs.size,
                            totalApplications = totalApplications,
                            totalCompanies = companies.size
                        ),
                        error = null
                    )
                } else {
                    val errorMsg = usersResult.exceptionOrNull()?.message
                        ?: jobsResult.exceptionOrNull()?.message
                        ?: companiesResult.exceptionOrNull()?.message
                        ?: "Failed to load statistics."
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = errorMsg
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load statistics."
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
