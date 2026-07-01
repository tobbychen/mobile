package com.company.enterprise.data.storage

import com.company.enterprise.data.model.WPSDocument
import com.company.enterprise.manager.DocumentCache
import java.util.concurrent.ConcurrentHashMap

/**
 * Thread-safe in-memory implementation of DocumentCache.
 * Maintains the full document list plus separate favorite/recent tracking.
 */
class InMemoryDocumentCache : DocumentCache {

    private val docs = ConcurrentHashMap<String, WPSDocument>()
    private val favoriteIds = java.util.Collections.synchronizedSet(mutableSetOf<String>())
    private val recentIds = java.util.LinkedHashSet<String>()  // preserves insertion order

    override fun getAll(): List<WPSDocument> = docs.values.toList()

    override fun getRecent(): List<WPSDocument> {
        synchronized(recentIds) {
            return recentIds.mapNotNull { docs[it] }
        }
    }

    override fun getFavorites(): List<WPSDocument> {
        synchronized(favoriteIds) {
            return favoriteIds.mapNotNull { docs[it] }
        }
    }

    override fun addFavorite(docId: String) {
        synchronized(favoriteIds) {
            favoriteIds.add(docId)
        }
    }

    override fun removeFavorite(docId: String) {
        synchronized(favoriteIds) {
            favoriteIds.remove(docId)
        }
    }

    override fun saveAll(docs: List<WPSDocument>) {
        this.docs.clear()
        docs.forEach { this.docs[it.id] = it }
    }
}
