package com.company.enterprise.manager

import android.net.Uri
import com.company.enterprise.data.api.AuthApi
import com.company.enterprise.data.model.AuthCode
import com.company.enterprise.data.model.AuthResult
import com.company.enterprise.data.model.UserInfo
import java.util.UUID
import javax.inject.Inject

/**
 * Keycloak OIDC Authentication Manager
 *
 * Handles login, token refresh, logout, and user info retrieval
 * using OIDC Authorization Code flow with PKCE
 */
class KeycloakAuthManager @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage
) {

    /**
     * Exchange authorization code for tokens (OIDC Authorization Code flow)
     */
    suspend fun login(authCode: String): AuthResult {
        return authApi.exchangeCode(authCode).onSuccess { tokens ->
            tokenStorage.saveTokens(
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
                expiresIn = tokens.expiresIn
            )
        }
    }

    /**
     * Direct password login (Resource Owner Password Credentials grant)
     */
    suspend fun loginWithPassword(username: String, password: String): AuthResult {
        return authApi.loginWithPassword(username, password).onSuccess { tokens ->
            tokenStorage.saveTokens(
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
                expiresIn = tokens.expiresIn
            )
        }
    }

    /**
     * Get current access token, refreshing if expired
     */
    suspend fun getAccessToken(): String? {
        val currentToken = tokenStorage.getAccessToken()
        if (currentToken == null) return null

        if (tokenStorage.isTokenExpired()) {
            return refreshAccessToken()
        }
        return currentToken
    }

    /**
     * Refresh access token using refresh token
     */
    suspend fun refreshToken(): AuthResult {
        val refreshToken = tokenStorage.getRefreshToken()
            ?: return Result.failure(IllegalStateException("No refresh token available"))

        val result = authApi.refreshToken(refreshToken)
        result.onSuccess { tokens ->
            tokenStorage.saveTokens(
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
                expiresIn = tokens.expiresIn
            )
        }.onFailure {
            // If refresh fails, clear all tokens
            tokenStorage.clear()
        }
        return result
    }

    /**
     * Logout - revoke token server-side and clear local storage
     */
    suspend fun logout(): Result<Unit> {
        val token = tokenStorage.getAccessToken()
        if (token != null) {
            authApi.logout(token)
        }
        tokenStorage.clear()
        return Result.success(Unit)
    }

    /**
     * Check if user is currently logged in
     */
    suspend fun isLoggedIn(): Boolean {
        return tokenStorage.hasValidToken() && getAccessToken() != null
    }

    /**
     * Get current user info
     */
    suspend fun getUserInfo(): UserInfo? {
        val token = getAccessToken() ?: return null
        return authApi.getUserInfo(token).getOrNull()
    }

    /**
     * Build OIDC authorization URL for Keycloak login page.
     * Generates a random state for CSRF protection and stores it.
     */
    fun buildAuthorizationUrl(): String {
        val state = UUID.randomUUID().toString()
        tokenStorage.saveState(state)
        return "https://10.0.2.2:9443/realms/istio/protocol/openid-connect/auth" +
            "?client_id=mobile-app" +
            "&redirect_uri=com.company.enterprise.oidc://callback" +
            "&response_type=code" +
            "&scope=openid+profile+email" +
            "&state=$state"
    }

    /**
     * Handle OIDC callback URI
     * Validates state and extracts authorization code
     */
    suspend fun handleCallback(uri: Uri): Result<AuthCode> {
        // Check for error
        val error = uri.getQueryParameter("error")
        if (error != null) {
            val description = uri.getQueryParameter("error_description") ?: error
            return Result.failure(RuntimeException("OIDC error: $description"))
        }

        // Extract code and state
        val code = uri.getQueryParameter("code")
        val state = uri.getQueryParameter("state")

        if (code == null) {
            return Result.failure(IllegalArgumentException("Missing authorization code"))
        }

        // Validate state to prevent CSRF
        val savedState = tokenStorage.getState()
        if (savedState != null && state != null && savedState != state) {
            tokenStorage.clearState()
            return Result.failure(SecurityException("State mismatch - possible CSRF attack"))
        }

        tokenStorage.clearState()
        return Result.success(AuthCode(code = code, state = state))
    }

    private suspend fun refreshAccessToken(): String? {
        return refreshToken().getOrNull()?.accessToken
    }
}
