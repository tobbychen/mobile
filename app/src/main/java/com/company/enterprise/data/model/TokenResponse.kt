package com.company.enterprise.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * OIDC Token Response
 */
@JsonClass(generateAdapter = true)
data class TokenResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "refresh_token") val refreshToken: String,
    @Json(name = "expires_in") val expiresIn: Int,
    @Json(name = "token_type") val tokenType: String = "Bearer"
)
