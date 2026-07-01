package com.company.enterprise.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.enterprise.data.model.Contact
import com.company.enterprise.manager.DirectoryManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val directoryManager: DirectoryManager
) : ViewModel() {

    data class ContactsUiState(
        val contacts: List<Contact> = emptyList(),
        val filteredContacts: List<Contact> = emptyList(),
        val searchQuery: String = "",
        val selectedDepartment: String? = null,
        val departments: List<String> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(ContactsUiState())
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    init {
        loadContacts()
    }

    fun loadContacts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                directoryManager.refreshDirectory()
                val contacts = directoryManager.getAllContacts()
                val depts = contacts.mapNotNull { it.department }.distinct()
                _uiState.update {
                    it.copy(
                        contacts = contacts,
                        filteredContacts = contacts,
                        departments = depts,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
        }
    }

    fun search(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun filterByDepartment(department: String?) {
        _uiState.update { it.copy(selectedDepartment = department) }
        applyFilters()
    }

    fun refresh() {
        loadContacts()
    }

    private fun applyFilters() {
        val state = _uiState.value
        val filtered = state.contacts.filter { contact ->
            val matchesSearch = state.searchQuery.isBlank() ||
                contact.displayName.contains(state.searchQuery, ignoreCase = true) ||
                (contact.department?.contains(state.searchQuery, ignoreCase = true) ?: false)
            val matchesDept = state.selectedDepartment == null ||
                contact.department == state.selectedDepartment
            matchesSearch && matchesDept
        }
        _uiState.update { it.copy(filteredContacts = filtered) }
    }
}
