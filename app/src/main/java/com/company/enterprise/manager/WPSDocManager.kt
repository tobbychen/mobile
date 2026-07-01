package com.company.enterprise.manager

import android.content.Intent
import android.net.Uri
import com.company.enterprise.data.api.DocApi
import com.company.enterprise.data.model.WPSDocument
import javax.inject.Inject

/**
 * Document cache - stores recent and favorite documents locally
 */
interface DocumentCache {
    fun getAll(): List<WPSDocument>
    fun getRecent(): List<WPSDocument>
    fun getFavorites(): List<WPSDocument>
    fun addFavorite(docId: String)
    fun removeFavorite(docId: String)
    fun saveAll(docs: List<WPSDocument>)
}

/**
 * WPS Document Manager - manages WPS document operations
 */
class WPSDocManager @Inject constructor(
    private val docApi: DocApi,
    private val docCache: DocumentCache,
    private val vpnManager: VPNManager
) {
    @Volatile
    private var initialized: Boolean = false

    /**
     * Initialize WPS client
     */
    suspend fun initWPS(): Result<Unit> {
        initialized = true
        return Result.success(Unit)
    }

    /**
     * Load all documents from server
     */
    suspend fun loadDocuments(): Result<List<WPSDocument>> {
        val result = docApi.listDocuments()
        result.onSuccess { docs ->
            docCache.saveAll(docs)
        }
        return result
    }

    /**
     * Open document in WPS app
     */
    suspend fun openDocument(doc: WPSDocument): Intent? {
        // Check VPN connection for internal documents
        if (!vpnManager.isLoggedIn()) {
            return null
        }

        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                Uri.parse("content://com.company.enterprise.documents/${doc.id}"),
                doc.mimeType
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    /**
     * Save document to server
     */
    suspend fun saveDocument(doc: WPSDocument): Result<Unit> {
        return docApi.uploadDocument(doc)
    }

    /**
     * Get recently accessed documents
     */
    suspend fun getRecentDocuments(): List<WPSDocument> {
        return docCache.getRecent()
    }

    /**
     * Get favorite documents
     */
    suspend fun getFavoriteDocuments(): List<WPSDocument> {
        return docCache.getFavorites()
    }

    /**
     * Add document to favorites
     */
    suspend fun addToFavorites(doc: WPSDocument): Result<Unit> {
        docCache.addFavorite(doc.id)
        return Result.success(Unit)
    }

    /**
     * Remove document from favorites
     */
    suspend fun removeFromFavorites(doc: WPSDocument): Result<Unit> {
        docCache.removeFavorite(doc.id)
        return Result.success(Unit)
    }
}
