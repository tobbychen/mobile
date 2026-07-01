package com.company.enterprise.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * User Info from OIDC (Keycloak userinfo endpoint)
 */
@JsonClass(generateAdapter = true)
data class UserInfo(
    @Json(name = "sub") val id: String,
    @Json(name = "preferred_username") val username: String,
    val email: String? = null,
    @Json(name = "name") val displayName: String? = null
)
