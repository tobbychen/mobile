package com.company.enterprise.data.network

import com.company.enterprise.manager.TokenStorage
import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp Interceptor that injects Bearer token into requests.
 * Skips injection when no token is available (e.g., before login).
 */
class AuthTokenInterceptor(
    private val tokenStorage: TokenStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        // Don't override existing Authorization header (e.g., Matrix token)
        if (original.header("Authorization") != null) {
            return chain.proceed(original)
        }
        val token = tokenStorage.getAccessToken()
        val request = if (token != null) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}
