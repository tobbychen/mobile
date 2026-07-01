package com.company.enterprise.manager

import com.company.enterprise.data.api.AuthApi
import com.company.enterprise.data.model.AuthCode
import com.company.enterprise.data.model.AuthResult
import com.company.enterprise.data.model.TokenResponse
import com.company.enterprise.data.model.UserInfo
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.verify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * TDD: 单元测试 - KeycloakAuthManager
 *
 * 严格 TDD 模式：先写测试，测试失败，再实现代码
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class KeycloakAuthManagerTest {

    private lateinit var mockAuthApi: AuthApi
    private lateinit var mockTokenStorage: TokenStorage
    private lateinit var authManager: KeycloakAuthManager

    @Before
    fun setup() {
        mockAuthApi = mockk()
        mockTokenStorage = mockk(relaxed = true)
        authManager = KeycloakAuthManager(
            authApi = mockAuthApi,
            tokenStorage = mockTokenStorage
        )
    }

    @Test
    fun `login should return tokens on success`() = runTest {
        // Given
        val authCode = "valid-auth-code"
        val expectedTokens = TokenResponse(
            accessToken = "access-token-123",
            refreshToken = "refresh-token-456",
            expiresIn = 3600,
            tokenType = "Bearer"
        )
        coEvery { mockAuthApi.exchangeCode(authCode) } returns Result.success(expectedTokens)

        // When
        val result = authManager.login(authCode)

        // Then
        assertTrue(result.isSuccess)
        val tokens = result.getOrNull()
        assertNotNull(tokens)
        assertEquals("access-token-123", tokens?.accessToken)
        assertEquals("refresh-token-456", tokens?.refreshToken)
        coVerify { mockAuthApi.exchangeCode(authCode) }
    }

    @Test
    fun `login should fail with invalid code`() = runTest {
        // Given
        val invalidCode = "invalid-code"
        coEvery { mockAuthApi.exchangeCode(invalidCode) } returns Result.failure(
            RuntimeException("Invalid authorization code")
        )

        // When
        val result = authManager.login(invalidCode)

        // Then
        assertTrue(result.isFailure)
        assertNotNull(result.exceptionOrNull())
    }

    @Test
    fun `getAccessToken should return null when not logged in`() = runTest {
        // Given
        coEvery { mockTokenStorage.getAccessToken() } returns null

        // When
        val token = authManager.getAccessToken()

        // Then
        assertNull(token)
    }

    @Test
    fun `getAccessToken should refresh expired token`() = runTest {
        // Given
        val expiredToken = "expired-token"
        val newTokens = TokenResponse(
            accessToken = "new-access-token",
            refreshToken = "refresh-token",
            expiresIn = 3600,
            tokenType = "Bearer"
        )
        coEvery { mockTokenStorage.getAccessToken() } returns expiredToken
        coEvery { mockTokenStorage.isTokenExpired() } returns true
        coEvery { mockTokenStorage.getRefreshToken() } returns "refresh-token"
        coEvery { mockAuthApi.refreshToken("refresh-token") } returns Result.success(newTokens)

        // When
        val token = authManager.getAccessToken()

        // Then
        assertEquals("new-access-token", token)
        coVerify { mockAuthApi.refreshToken("refresh-token") }
    }

    @Test
    fun `logout should clear stored tokens`() = runTest {
        // Given
        val token = "valid-token"
        coEvery { mockTokenStorage.getAccessToken() } returns token
        coEvery { mockAuthApi.logout(token) } returns Result.success(Unit)
        coEvery { mockTokenStorage.clear() } returns Unit

        // When
        val result = authManager.logout()

        // Then
        assertTrue(result.isSuccess)
        coVerify { mockAuthApi.logout(token) }
        coVerify { mockTokenStorage.clear() }
    }

    @Test
    fun `isLoggedIn returns true when tokens exist`() = runTest {
        // Given
        coEvery { mockTokenStorage.hasValidToken() } returns true
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"
        coEvery { mockTokenStorage.isTokenExpired() } returns false

        // When
        val isLoggedIn = authManager.isLoggedIn()

        // Then
        assertTrue(isLoggedIn)
    }

    @Test
    fun `isLoggedIn returns false when tokens are null`() = runTest {
        // Given
        coEvery { mockTokenStorage.hasValidToken() } returns false

        // When
        val isLoggedIn = authManager.isLoggedIn()

        // Then
        assertFalse(isLoggedIn)
    }

    @Test
    fun `refreshToken should handle expired refresh token`() = runTest {
        // Given
        coEvery { mockTokenStorage.getRefreshToken() } returns "expired-refresh-token"
        coEvery { mockAuthApi.refreshToken("expired-refresh-token") } returns Result.failure(
            RuntimeException("Refresh token expired")
        )

        // When
        val result = authManager.refreshToken()

        // Then
        assertTrue(result.isFailure)
        coVerify { mockTokenStorage.clear() }
    }

    @Test
    fun `getUserInfo should return user info when authenticated`() = runTest {
        // Given
        val expectedUser = UserInfo(
            id = "user-123",
            username = "testuser",
            email = "testuser@company.com",
            displayName = "Test User"
        )
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"
        coEvery { mockAuthApi.getUserInfo("valid-token") } returns Result.success(expectedUser)

        // When
        val userInfo = authManager.getUserInfo()

        // Then
        assertNotNull(userInfo)
        assertEquals("testuser", userInfo?.username)
        assertEquals("testuser@company.com", userInfo?.email)
    }

    @Test
    fun `handleCallback should parse auth code from URI`() = runTest {
        // Given
        val uri = android.net.Uri.parse("com.company.enterprise.oidc://callback?code=abc123&state=xyz")
        coEvery { mockTokenStorage.getState() } returns "xyz"

        // When
        val result = authManager.handleCallback(uri)

        // Then
        assertTrue(result.isSuccess)
        val authCode = result.getOrNull()
        assertNotNull(authCode)
        assertEquals("abc123", authCode?.code)
    }

    @Test
    fun `handleCallback should fail on state mismatch`() = runTest {
        // Given
        val uri = android.net.Uri.parse("com.company.enterprise.oidc://callback?code=abc123&state=expected")
        coEvery { mockTokenStorage.getState() } returns "different"

        // When
        val result = authManager.handleCallback(uri)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `handleCallback should fail on error response`() = runTest {
        // Given
        val uri = android.net.Uri.parse("com.company.enterprise.oidc://callback?error=access_denied&error_description=User+denied")

        // When
        val result = authManager.handleCallback(uri)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `buildAuthorizationUrl should generate URL and save state`() {
        // When
        val url = authManager.buildAuthorizationUrl()

        // Then
        assertTrue(url.contains("10.0.2.2:9443"))
        assertTrue(url.contains("client_id=mobile-app"))
        assertTrue(url.contains("redirect_uri=com.company.enterprise.oidc://callback"))
        assertTrue(url.contains("response_type=code"))
        assertTrue(url.contains("state="))
        verify { mockTokenStorage.saveState(any()) }
    }

    @Test
    fun `buildAuthorizationUrl should generate different states each call`() {
        // When
        val url1 = authManager.buildAuthorizationUrl()
        val url2 = authManager.buildAuthorizationUrl()

        // Then - URLs should differ (different state values)
        assertTrue(url1 != url2)
    }
}
