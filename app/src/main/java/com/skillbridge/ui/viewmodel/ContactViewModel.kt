package com.skillbridge.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillbridge.data.model.Contact
import com.skillbridge.data.repository.ContactRepository
import kotlinx.coroutines.launch

data class ContactState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitSuccess: Boolean = false,
    val contacts: List<Contact> = emptyList()
)

class ContactViewModel(
    private val contactRepository: ContactRepository = ContactRepository()
) : ViewModel() {

    private val _state = mutableStateOf(ContactState())
    val state: State<ContactState> = _state

    fun submitContact(contact: Contact) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isSubmitSuccess = false)
            contactRepository.submitContact(contact).fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isSubmitSuccess = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to submit contact message."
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

    fun markAsRead(contactId: String) {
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

    fun deleteContact(contactId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            contactRepository.deleteContact(contactId).fold(
                onSuccess = {
                    val updatedContacts = _state.value.contacts.filter { it.contactId != contactId }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        contacts = updatedContacts,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to delete contact."
                    )
                }
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun resetSubmitSuccess() {
        _state.value = _state.value.copy(isSubmitSuccess = false)
    }
}
