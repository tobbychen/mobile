package com.company.enterprise.data.api

import com.company.enterprise.data.model.Contact
import com.company.enterprise.data.model.EventId
import com.company.enterprise.data.model.LoginRequest
import com.company.enterprise.data.model.LoginResponse
import com.company.enterprise.data.model.MessageContent
import com.company.enterprise.data.model.MessageList
import com.company.enterprise.data.model.RoomInfo
import com.company.enterprise.data.model.SyncResponse

/**
 * Matrix API contract
 */
interface MatrixApi {
    suspend fun login(request: LoginRequest): Result<LoginResponse>
    suspend fun logout(accessToken: String): Result<Unit>
    suspend fun sendMessage(
        accessToken: String,
        roomId: String,
        content: MessageContent
    ): Result<EventId>
    suspend fun sync(accessToken: String, since: String?): Result<SyncResponse>
    suspend fun getRoomMessages(
        accessToken: String,
        roomId: String,
        start: String?,
        limit: Int
    ): Result<MessageList>
    suspend fun getRoomByAlias(alias: String): Result<RoomInfo?>
    suspend fun getUserDirectory(accessToken: String): Result<List<Contact>>
}
