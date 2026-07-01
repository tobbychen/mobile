package com.company.enterprise.data.api

import com.company.enterprise.data.model.Contact
import com.company.enterprise.data.model.EventId
import com.company.enterprise.data.model.LoginRequest
import com.company.enterprise.data.model.LoginResponse
import com.company.enterprise.data.model.MessageContent
import com.company.enterprise.data.model.MessageList
import com.company.enterprise.data.model.RoomInfo
import com.company.enterprise.data.model.SyncResponse
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.UUID

/**
 * Retrofit implementation of MatrixApi for Matrix Client-Server API.
 */
class MatrixApiImpl(retrofit: Retrofit) : MatrixApi {

    private val service: MatrixRetrofitService = retrofit.create(MatrixRetrofitService::class.java)

    override suspend fun login(request: LoginRequest): Result<LoginResponse> = runCatching {
        service.login(request)
    }

    override suspend fun logout(accessToken: String): Result<Unit> = runCatching {
        service.logout("Bearer $accessToken")
        Unit
    }

    override suspend fun sendMessage(
        accessToken: String,
        roomId: String,
        content: MessageContent
    ): Result<EventId> = runCatching {
        val txnId = UUID.randomUUID().toString()
        service.sendMessage("Bearer $accessToken", roomId, txnId, content)
    }

    override suspend fun sync(accessToken: String, since: String?): Result<SyncResponse> = runCatching {
        service.sync("Bearer $accessToken", since)
    }

    override suspend fun getRoomMessages(
        accessToken: String,
        roomId: String,
        start: String?,
        limit: Int
    ): Result<MessageList> = runCatching {
        service.getRoomMessages("Bearer $accessToken", roomId, start, limit)
    }

    override suspend fun getRoomByAlias(alias: String): Result<RoomInfo?> = runCatching {
        val response: Response<RoomInfo> = service.getRoomByAlias(alias)
        if (response.isSuccessful) response.body() else null
    }

    override suspend fun getUserDirectory(accessToken: String): Result<List<Contact>> = runCatching {
        service.getUserDirectory("Bearer $accessToken")
    }

    /**
     * Retrofit service for Matrix Client-Server API v3.
     */
    private interface MatrixRetrofitService {
        @POST("_matrix/client/v3/login")
        suspend fun login(@Body request: LoginRequest): LoginResponse

        @POST("_matrix/client/v3/logout")
        suspend fun logout(@Header("Authorization") auth: String)

        @PUT("_matrix/client/v3/rooms/{roomId}/send/m.room.message/{txnId}")
        suspend fun sendMessage(
            @Header("Authorization") auth: String,
            @Path("roomId") roomId: String,
            @Path("txnId") txnId: String,
            @Body content: MessageContent
        ): EventId

        @GET("_matrix/client/v3/sync")
        suspend fun sync(
            @Header("Authorization") auth: String,
            @Query("since") since: String?
        ): SyncResponse

        @GET("_matrix/client/v3/rooms/{roomId}/messages")
        suspend fun getRoomMessages(
            @Header("Authorization") auth: String,
            @Path("roomId") roomId: String,
            @Query("from") start: String?,
            @Query("limit") limit: Int
        ): MessageList

        @GET("_matrix/client/v3/directory/room/{alias}")
        suspend fun getRoomByAlias(@Path("alias") alias: String): Response<RoomInfo>

        @GET("_matrix/client/v3/user_directory/search")
        suspend fun getUserDirectory(@Header("Authorization") auth: String): List<Contact>
    }
}
