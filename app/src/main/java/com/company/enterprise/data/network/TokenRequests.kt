package com.company.enterprise.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * OIDC token endpoint request for authorization code exchange.
 */
@JsonClass(generateAdapter = true)
data class TokenRequest(
    @Json(name = "grant_type") val grantType: String = "authorization_code",
    @Json(name = "code") val code: String,
    @Json(name = "redirect_uri") val redirectUri: String,
    @Json(name = "client_id") val clientId: String,
    @Json(name = "code_verifier") val codeVerifier: String? = null
)

/**
 * OIDC token endpoint request for refresh token.
 */
@JsonClass(generateAdapter = true)
data class RefreshTokenRequest(
    @Json(name = "grant_type") val grantType: String = "refresh_token",
    @Json(name = "refresh_token") val refreshToken: String,
    @Json(name = "client_id") val clientId: String
)

/**
 * OIDC logout request.
 */
@JsonClass(generateAdapter = true)
data class LogoutRequest(
    @Json(name = "refresh_token") val refreshToken: String,
    @Json(name = "client_id") val clientId: String
)
