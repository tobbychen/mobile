package com.company.enterprise.ui.auth

import android.net.Uri
import com.company.enterprise.data.model.TokenResponse
import com.company.enterprise.manager.KeycloakAuthManager
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LoginViewModelTest {

    private lateinit var mockAuthManager: KeycloakAuthManager

    @Before
    fun setup() {
        mockAuthManager = mockk(relaxed = true)
    }

    @Test
    fun `initial state has default values`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns false

        // When
        val vm = LoginViewModel(mockAuthManager)

        // Then
        assertFalse(vm.uiState.value.isLoggedIn)
        assertFalse(vm.uiState.value.isLoading)
        assertNull(vm.uiState.value.authUrl)
    }

    @Test
    fun `checkLoginState detects existing session`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns true

        // When
        val vm = LoginViewModel(mockAuthManager)

        // Then
        assertTrue(vm.uiState.value.isLoggedIn)
    }

    @Test
    fun `startLogin should generate authUrl`() {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns false
        every { mockAuthManager.buildAuthorizationUrl() } returns "https://keycloak.testdns.com/auth?state=abc123"
        val vm = LoginViewModel(mockAuthManager)

        // When
        vm.startLogin()

        // Then
        assertNotNull(vm.uiState.value.authUrl)
        assertTrue(vm.uiState.value.authUrl!!.contains("keycloak"))
    }

    @Test
    fun `handleCallback should login on success`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns false
        val uri = Uri.parse("com.company.enterprise.oidc://callback?code=test_code&state=s1")
        coEvery { mockAuthManager.handleCallback(uri) } returns Result.success(
            com.company.enterprise.data.model.AuthCode("test_code", "s1")
        )
        coEvery { mockAuthManager.login("test_code") } returns Result.success(
            TokenResponse("access", "refresh", 3600)
        )
        val vm = LoginViewModel(mockAuthManager)

        // When
        vm.handleCallback(uri)

        // Then
        assertTrue(vm.uiState.value.isLoggedIn)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `handleCallback should show error on OIDC error`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns false
        val uri = Uri.parse("com.company.enterprise.oidc://callback?error=access_denied&error_description=Denied")
        coEvery { mockAuthManager.handleCallback(uri) } returns Result.failure(
            RuntimeException("OIDC error: Denied")
        )
        val vm = LoginViewModel(mockAuthManager)

        // When
        vm.handleCallback(uri)

        // Then
        assertFalse(vm.uiState.value.isLoggedIn)
        assertNotNull(vm.uiState.value.error)
        assertTrue(vm.uiState.value.error!!.contains("Denied"))
    }

    @Test
    fun `handleCallback should show error on login failure`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns false
        val uri = Uri.parse("com.company.enterprise.oidc://callback?code=bad")
        coEvery { mockAuthManager.handleCallback(uri) } returns Result.success(
            com.company.enterprise.data.model.AuthCode("bad", null)
        )
        coEvery { mockAuthManager.login("bad") } returns Result.failure(RuntimeException("Invalid code"))
        val vm = LoginViewModel(mockAuthManager)

        // When
        vm.handleCallback(uri)

        // Then
        assertFalse(vm.uiState.value.isLoggedIn)
        assertEquals("Invalid code", vm.uiState.value.error)
    }

    @Test
    fun `clearError should reset error to null`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns false
        val vm = LoginViewModel(mockAuthManager)
        val uri = Uri.parse("com.company.enterprise.oidc://callback?code=bad")
        coEvery { mockAuthManager.handleCallback(uri) } returns Result.success(
            com.company.enterprise.data.model.AuthCode("bad", null)
        )
        coEvery { mockAuthManager.login("bad") } returns Result.failure(RuntimeException("error"))
        vm.handleCallback(uri)
        assertNotNull(vm.uiState.value.error)

        // When
        vm.clearError()

        // Then
        assertNull(vm.uiState.value.error)
    }
}
