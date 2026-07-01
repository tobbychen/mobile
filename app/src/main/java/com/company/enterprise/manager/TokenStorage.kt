package com.company.enterprise.manager

/**
 * Token storage interface - manages access/refresh tokens persistence
 */
interface TokenStorage {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun saveTokens(accessToken: String, refreshToken: String, expiresIn: Int)
    fun clear()
    fun isTokenExpired(): Boolean
    fun hasValidToken(): Boolean
    fun getState(): String?
    fun saveState(state: String)
    fun clearState()

    // Matrix/Synapse token (separate from Keycloak)
    fun getMatrixToken(): String?
    fun saveMatrixToken(token: String)
    fun clearMatrixToken()
}
