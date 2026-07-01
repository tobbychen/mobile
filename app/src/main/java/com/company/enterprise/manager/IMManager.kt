package com.company.enterprise.manager

import com.company.enterprise.data.api.MatrixApi
import com.company.enterprise.data.model.EventId
import com.company.enterprise.data.model.LoginRequest
import com.company.enterprise.data.model.LoginResponse
import com.company.enterprise.data.model.MessageContent
import com.company.enterprise.data.model.MessageList
import com.company.enterprise.data.model.RoomInfo
import com.company.enterprise.data.model.SyncResponse
import com.company.enterprise.data.model.UserIdentifier
import javax.inject.Inject

class IMManager @Inject constructor(
    private val matrixApi: MatrixApi,
    private val tokenStorage: TokenStorage
) {
    @Volatile
    private var enabled: Boolean = false

    suspend fun login(username: String, password: String): Result<LoginResponse> {
        val request = LoginRequest(
            identifier = UserIdentifier(user = username),
            password = password
        )
        val result = matrixApi.login(request)
        result.onSuccess { response ->
            tokenStorage.saveMatrixToken(response.accessToken)
            enabled = true
        }
        return result
    }

    suspend fun logout() {
        val token = tokenStorage.getMatrixToken()
        if (token != null) {
            matrixApi.logout(token)
        }
        tokenStorage.clearMatrixToken()
        enabled = false
    }

    private fun requireToken(): String {
        return tokenStorage.getMatrixToken()
            ?: throw IllegalStateException("Not logged into Matrix")
    }

    suspend fun sendMessage(roomId: String, content: MessageContent): Result<EventId> {
        return try {
            val token = requireToken()
            var lastError: Throwable? = null
            repeat(2) {
                val result = matrixApi.sendMessage(token, roomId, content)
                if (result.isSuccess) return result
                lastError = result.exceptionOrNull()
            }
            Result.failure(lastError ?: RuntimeException("Send failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncMessages(since: String?): Result<SyncResponse> {
        return try {
            val token = requireToken()
            matrixApi.sync(token, since)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRoomMessages(roomId: String, start: String?, limit: Int): Result<MessageList> {
        return try {
            val token = requireToken()
            matrixApi.getRoomMessages(token, roomId, start, limit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchRoom(alias: String): RoomInfo? {
        return matrixApi.getRoomByAlias(alias).getOrNull()
    }

    suspend fun getContacts(): List<com.company.enterprise.data.model.Contact> {
        return try {
            val token = requireToken()
            matrixApi.getUserDirectory(token).getOrNull() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun setEnabled(value: Boolean) { enabled = value }
    fun isEnabled(): Boolean = enabled
    fun isLoggedIn(): Boolean = tokenStorage.getMatrixToken() != null
}
