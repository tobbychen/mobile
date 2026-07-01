package com.company.enterprise.data.api

import com.company.enterprise.data.model.TokenResponse
import com.company.enterprise.data.model.UserInfo
import retrofit2.Retrofit
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

class AuthApiImpl(retrofit: Retrofit) : AuthApi {

    private val service: AuthRetrofitService = retrofit.create(AuthRetrofitService::class.java)

    override suspend fun loginWithPassword(username: String, password: String): Result<TokenResponse> = runCatching {
        service.loginWithPassword("password", "mobile-app", username, password)
    }

    override suspend fun exchangeCode(code: String): Result<TokenResponse> = runCatching {
        service.exchangeCode("authorization_code", "mobile-app", code, "com.company.enterprise.oidc://callback")
    }

    override suspend fun refreshToken(refreshToken: String): Result<TokenResponse> = runCatching {
        service.refreshToken("refresh_token", "mobile-app", refreshToken)
    }

    override suspend fun getUserInfo(accessToken: String): Result<UserInfo> = runCatching {
        service.getUserInfo("Bearer $accessToken")
    }

    override suspend fun logout(accessToken: String): Result<Unit> = runCatching {
        service.logout("refresh_token", "mobile-app", accessToken)
        Unit
    }

    private interface AuthRetrofitService {
        @FormUrlEncoded
        @POST("realms/istio/protocol/openid-connect/token")
        suspend fun loginWithPassword(
            @Field("grant_type") grantType: String,
            @Field("client_id") clientId: String,
            @Field("username") username: String,
            @Field("password") password: String,
            @Field("scope") scope: String = "openid"
        ): TokenResponse

        @FormUrlEncoded
        @POST("realms/istio/protocol/openid-connect/token")
        suspend fun exchangeCode(
            @Field("grant_type") grantType: String,
            @Field("client_id") clientId: String,
            @Field("code") code: String,
            @Field("redirect_uri") redirectUri: String
        ): TokenResponse

        @FormUrlEncoded
        @POST("realms/istio/protocol/openid-connect/token")
        suspend fun refreshToken(
            @Field("grant_type") grantType: String,
            @Field("client_id") clientId: String,
            @Field("refresh_token") refreshToken: String
        ): TokenResponse

        @GET("realms/istio/protocol/openid-connect/userinfo")
        suspend fun getUserInfo(@Header("Authorization") auth: String): UserInfo

        @FormUrlEncoded
        @POST("realms/istio/protocol/openid-connect/logout")
        suspend fun logout(
            @Field("grant_type") grantType: String,
            @Field("client_id") clientId: String,
            @Field("refresh_token") refreshToken: String
        )
    }
}
