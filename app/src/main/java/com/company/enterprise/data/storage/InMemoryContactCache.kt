package com.company.enterprise.data.storage

import com.company.enterprise.data.model.Contact
import com.company.enterprise.manager.ContactCache
import java.util.concurrent.ConcurrentHashMap

/**
 * Thread-safe in-memory implementation of ContactCache.
 */
class InMemoryContactCache : ContactCache {

    private val contacts = ConcurrentHashMap<String, Contact>()

    override fun getAll(): List<Contact> = contacts.values.toList()

    override fun getById(userId: String): Contact? = contacts[userId]

    override fun saveAll(contacts: List<Contact>) {
        this.contacts.clear()
        contacts.forEach { this.contacts[it.userId] = it }
    }
}
