package com.company.enterprise.data.storage

import android.content.SharedPreferences
import com.company.enterprise.manager.TokenStorage

/**
 * SharedPreferences-based implementation of TokenStorage.
 * Stores OIDC access/refresh tokens and CSRF state securely in app-private prefs.
 */
class SharedPreferencesTokenStorage(
    private val prefs: SharedPreferences
) : TokenStorage {

    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_EXPIRES_AT = "expires_at"
        private const val KEY_OIDC_STATE = "oidc_state"
        private const val KEY_MATRIX_TOKEN = "matrix_access_token"
    }

    override fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    override fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    override fun saveTokens(accessToken: String, refreshToken: String, expiresIn: Int) {
        val expiresAt = System.currentTimeMillis() + (expiresIn * 1000L)
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putLong(KEY_EXPIRES_AT, expiresAt)
            .apply()
    }

    override fun clear() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_EXPIRES_AT)
            .remove(KEY_OIDC_STATE)
            .apply()
    }

    override fun isTokenExpired(): Boolean {
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
        return expiresAt == 0L || System.currentTimeMillis() > expiresAt
    }

    override fun hasValidToken(): Boolean {
        return getAccessToken() != null && !isTokenExpired()
    }

    override fun getState(): String? = prefs.getString(KEY_OIDC_STATE, null)

    override fun saveState(state: String) {
        prefs.edit().putString(KEY_OIDC_STATE, state).apply()
    }

    override fun clearState() {
        prefs.edit().remove(KEY_OIDC_STATE).apply()
    }

    override fun getMatrixToken(): String? = prefs.getString(KEY_MATRIX_TOKEN, null)

    override fun saveMatrixToken(token: String) {
        prefs.edit().putString(KEY_MATRIX_TOKEN, token).apply()
    }

    override fun clearMatrixToken() {
        prefs.edit().remove(KEY_MATRIX_TOKEN).apply()
    }
}
