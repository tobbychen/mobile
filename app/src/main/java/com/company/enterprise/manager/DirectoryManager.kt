package com.company.enterprise.manager

import com.company.enterprise.data.api.MatrixApi
import com.company.enterprise.data.model.Contact
import javax.inject.Inject

/**
 * Local cache for contacts
 */
interface ContactCache {
    fun getAll(): List<Contact>
    fun getById(userId: String): Contact?
    fun saveAll(contacts: List<Contact>)
}

/**
 * Directory Manager - manages user contacts/directory
 */
class DirectoryManager @Inject constructor(
    private val matrixApi: MatrixApi,
    private val tokenStorage: TokenStorage,
    private val contactCache: ContactCache
) {
    /**
     * Search contacts by query (matches displayName or userId)
     */
    suspend fun searchContacts(query: String): List<Contact> {
        val all = contactCache.getAll()
        return all.filter { contact ->
            contact.displayName.contains(query, ignoreCase = true) ||
                contact.userId.contains(query, ignoreCase = true) ||
                (contact.department?.contains(query, ignoreCase = true) == true)
        }
    }

    /**
     * Get all contacts
     */
    suspend fun getAllContacts(): List<Contact> {
        return contactCache.getAll()
    }

    /**
     * Get contact by user ID
     */
    suspend fun getContactById(userId: String): Contact? {
        return contactCache.getById(userId)
    }

    /**
     * Get contacts by department
     */
    suspend fun getContactsByDepartment(department: String): List<Contact> {
        val all = contactCache.getAll()
        return all.filter { it.department == department }
    }

    /**
     * Refresh directory from server
     */
    suspend fun refreshDirectory(): Result<Unit> {
        val token = tokenStorage.getMatrixToken()
            ?: return Result.failure(IllegalStateException("Not logged into Matrix"))
        return matrixApi.getUserDirectory(token).onSuccess { contacts ->
            contactCache.saveAll(contacts)
        }.map { }
    }
}
