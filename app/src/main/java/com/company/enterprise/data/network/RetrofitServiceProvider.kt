package com.company.enterprise.data.network

import com.company.enterprise.data.api.AuthApi
import com.company.enterprise.data.api.AuthApiImpl
import com.company.enterprise.data.api.DocApi
import com.company.enterprise.data.api.DocApiImpl
import com.company.enterprise.data.api.MatrixApi
import com.company.enterprise.data.api.MatrixApiImpl
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

/**
 * Provides Retrofit instances for each API, caching by base URL.
 * All APIs share the same OkHttpClient (with auth interceptor).
 */
class RetrofitServiceProvider(
    private val okHttpClient: OkHttpClient,
    private val moshi: Moshi
) {
    private val retrofitCache = mutableMapOf<String, Retrofit>()

    /**
     * Build or retrieve a cached Retrofit instance for the given base URL.
     * Ensures the base URL ends with "/" as required by Retrofit.
     */
    fun getRetrofit(baseUrl: String): Retrofit {
        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return retrofitCache.getOrPut(normalizedUrl) {
            Retrofit.Builder()
                .baseUrl(normalizedUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
        }
    }

    fun createAuthApi(baseUrl: String): AuthApi {
        return AuthApiImpl(getRetrofit(baseUrl))
    }

    fun createMatrixApi(baseUrl: String): MatrixApi {
        return MatrixApiImpl(getRetrofit(baseUrl))
    }

    fun createDocApi(baseUrl: String): DocApi {
        return DocApiImpl(getRetrofit(baseUrl))
    }
}
