package com.company.enterprise.data.api

import com.company.enterprise.data.model.WPSDocument
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit implementation of DocApi for document management API.
 */
class DocApiImpl(retrofit: Retrofit) : DocApi {

    private val service: DocRetrofitService = retrofit.create(DocRetrofitService::class.java)

    override suspend fun listDocuments(): Result<List<WPSDocument>> = runCatching {
        service.listDocuments()
    }

    override suspend fun uploadDocument(doc: WPSDocument): Result<Unit> = runCatching {
        service.uploadDocument(doc)
    }

    override suspend fun downloadDocument(id: String): Result<ByteArray> = runCatching {
        val body: ResponseBody = service.downloadDocument(id)
        body.bytes()
    }

    /**
     * Retrofit service for document API.
     */
    private interface DocRetrofitService {
        @GET("api/documents")
        suspend fun listDocuments(): List<WPSDocument>

        @POST("api/documents")
        suspend fun uploadDocument(@Body doc: WPSDocument)

        @GET("api/documents/{id}")
        suspend fun downloadDocument(@Path("id") id: String): ResponseBody
    }
}
