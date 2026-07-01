package com.company.enterprise.di

import android.content.Context
import android.content.SharedPreferences
import com.company.enterprise.data.api.AuthApi
import com.company.enterprise.data.api.DocApi
import com.company.enterprise.data.api.MatrixApi
import com.company.enterprise.data.network.AuthTokenInterceptor
import com.company.enterprise.data.network.RetrofitServiceProvider
import com.company.enterprise.data.storage.InMemoryContactCache
import com.company.enterprise.data.storage.InMemoryDocumentCache
import com.company.enterprise.data.storage.SharedPreferencesTokenStorage
import com.company.enterprise.data.storage.SharedPreferencesVPNConfigStorage
import com.company.enterprise.manager.ContactCache
import com.company.enterprise.manager.DocumentCache
import com.company.enterprise.manager.TokenStorage
import com.company.enterprise.manager.VPNConfigStorage
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideAuthTokenInterceptor(tokenStorage: TokenStorage): AuthTokenInterceptor =
        AuthTokenInterceptor(tokenStorage)

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthTokenInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            // Dev: trust self-signed certs (Keycloak on 10.0.2.2:9443)
            .hostnameVerifier { _, _ -> true }
            .sslSocketFactory(
                createTrustAllSslSocketFactory(),
                trustAllCerts[0] as javax.net.ssl.X509TrustManager
            )
            .build()
    }

    private val trustAllCerts = arrayOf<javax.net.ssl.TrustManager>(
        object : javax.net.ssl.X509TrustManager {
            override fun checkClientTrusted(c: Array<java.security.cert.X509Certificate>?, a: String?) {}
            override fun checkServerTrusted(c: Array<java.security.cert.X509Certificate>?, a: String?) {}
            override fun getAcceptedIssuers(): Array<java.security.cert.X509Certificate> = arrayOf()
        }
    )

    private fun createTrustAllSslSocketFactory(): javax.net.ssl.SSLSocketFactory {
        val sslContext = javax.net.ssl.SSLContext.getInstance("TLS")
        sslContext.init(null, trustAllCerts, java.security.SecureRandom())
        return sslContext.socketFactory
    }

    @Provides
    @Singleton
    fun provideRetrofitServiceProvider(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): RetrofitServiceProvider = RetrofitServiceProvider(okHttpClient, moshi)

    @Provides
    @Singleton
    fun provideAuthApi(provider: RetrofitServiceProvider): AuthApi =
        provider.createAuthApi("https://10.0.2.2:9443/")

    @Provides
    @Singleton
    fun provideMatrixApi(provider: RetrofitServiceProvider): MatrixApi =
        provider.createMatrixApi("http://10.0.2.2:8008/")

    @Provides
    @Singleton
    fun provideDocApi(provider: RetrofitServiceProvider): DocApi =
        provider.createDocApi("http://10.0.2.2:8008/")

}

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences("enterprise_prefs", Context.MODE_PRIVATE)

    @Provides
    @Singleton
    fun provideTokenStorage(prefs: SharedPreferences): TokenStorage =
        SharedPreferencesTokenStorage(prefs)

    @Provides
    @Singleton
    fun provideContactCache(): ContactCache = InMemoryContactCache()

    @Provides
    @Singleton
    fun provideDocumentCache(): DocumentCache = InMemoryDocumentCache()

    @Provides
    @Singleton
    fun provideVPNConfigStorage(prefs: SharedPreferences): VPNConfigStorage =
        SharedPreferencesVPNConfigStorage(prefs)
}

@Module
@InstallIn(SingletonComponent::class)
object VPNModule {

    @Provides
    @Singleton
    fun provideOpenVpnService(
        @ApplicationContext context: android.content.Context
    ): com.company.enterprise.manager.OpenVpnService =
        com.company.enterprise.manager.RealOpenVpnService(context)
}
