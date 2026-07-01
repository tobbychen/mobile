package com.company.enterprise.data.api

import com.company.enterprise.data.model.TokenResponse
import com.company.enterprise.data.model.UserInfo

/**
 * OIDC/Auth API contract
 */
interface AuthApi {
    suspend fun exchangeCode(code: String): Result<TokenResponse>
    suspend fun loginWithPassword(username: String, password: String): Result<TokenResponse>
    suspend fun refreshToken(refreshToken: String): Result<TokenResponse>
    suspend fun getUserInfo(accessToken: String): Result<UserInfo>
    suspend fun logout(accessToken: String): Result<Unit>
}
