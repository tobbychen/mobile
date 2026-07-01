package com.company.enterprise.data.model

/**
 * OIDC Authorization Code
 */
data class AuthCode(
    val code: String,
    val state: String? = null
)
