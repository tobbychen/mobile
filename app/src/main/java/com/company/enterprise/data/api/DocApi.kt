package com.company.enterprise.data.api

import com.company.enterprise.data.model.WPSDocument

/**
 * Document API contract
 */
interface DocApi {
    suspend fun listDocuments(): Result<List<WPSDocument>>
    suspend fun uploadDocument(doc: WPSDocument): Result<Unit>
    suspend fun downloadDocument(id: String): Result<ByteArray>
}
