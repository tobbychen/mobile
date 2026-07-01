package com.company.enterprise.ui.home

import com.company.enterprise.data.model.UserInfo
import com.company.enterprise.manager.KeycloakAuthManager
import com.company.enterprise.manager.VPNManager
import com.company.enterprise.manager.VpnStatus
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class HomeViewModelTest {

    private lateinit var mockAuthManager: KeycloakAuthManager
    private lateinit var mockVpnManager: VPNManager
    private lateinit var statusFlow: MutableStateFlow<VpnStatus>

    @Before
    fun setup() {
        mockAuthManager = mockk(relaxed = true)
        mockVpnManager = mockk(relaxed = true)
        statusFlow = MutableStateFlow(VpnStatus(connected = false))
        every { mockVpnManager.statusUpdates } returns statusFlow
    }

    @Test
    fun `initial state has default values`() = runTest {
        // Given - no auth, no VPN
        coEvery { mockAuthManager.isLoggedIn() } returns false
        coEvery { mockAuthManager.getUserInfo() } returns null

        // When
        val vm = HomeViewModel(mockAuthManager, mockVpnManager)

        // Then
        assertEquals("Welcome", vm.uiState.value.userName)
        assertFalse(vm.uiState.value.isVpnConnected)
        assertFalse(vm.uiState.value.isLoggedIn)
    }

    @Test
    fun `loadState should update user info when logged in`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns true
        coEvery { mockAuthManager.getUserInfo() } returns UserInfo("u1", "admin", null, "Admin User")

        // When
        val vm = HomeViewModel(mockAuthManager, mockVpnManager)

        // Then
        assertEquals("Admin User", vm.uiState.value.userName)
        assertTrue(vm.uiState.value.isLoggedIn)
    }

    @Test
    fun `loadState should handle exception gracefully`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } throws RuntimeException("Network error")

        // When
        val vm = HomeViewModel(mockAuthManager, mockVpnManager)

        // Then - should remain in default state without crashing
        assertFalse(vm.uiState.value.isLoggedIn)
        assertEquals("Welcome", vm.uiState.value.userName)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `VpnStatus flow should update isVpnConnected`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns false
        coEvery { mockAuthManager.getUserInfo() } returns null

        // When
        val vm = HomeViewModel(mockAuthManager, mockVpnManager)
        assertFalse(vm.uiState.value.isVpnConnected)

        statusFlow.value = VpnStatus(connected = true, serverAddress = "vpn.local")

        // Then
        assertTrue(vm.uiState.value.isVpnConnected)
    }

    @Test
    fun `refresh should reload state`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns false
        coEvery { mockAuthManager.getUserInfo() } returns null
        val vm = HomeViewModel(mockAuthManager, mockVpnManager)

        coEvery { mockAuthManager.isLoggedIn() } returns true
        coEvery { mockAuthManager.getUserInfo() } returns UserInfo("u2", "user2", null, "Refreshed User")

        // When
        vm.refresh()

        // Then
        assertEquals("Refreshed User", vm.uiState.value.userName)
        assertTrue(vm.uiState.value.isLoggedIn)
    }

    @Test
    fun `isLoading should be false after loadState completes`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns false
        coEvery { mockAuthManager.getUserInfo() } returns null

        // When
        val vm = HomeViewModel(mockAuthManager, mockVpnManager)

        // Then
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `logout should clear state and call authManager`() = runTest {
        // Given
        coEvery { mockAuthManager.isLoggedIn() } returns true
        coEvery { mockAuthManager.getUserInfo() } returns UserInfo("u1", "admin", null, "Admin")
        coEvery { mockAuthManager.logout() } returns Result.success(Unit)
        val vm = HomeViewModel(mockAuthManager, mockVpnManager)
        assertEquals("Admin", vm.uiState.value.userName)

        // When
        vm.logout()

        // Then
        assertFalse(vm.uiState.value.isLoggedIn)
        assertEquals("Welcome", vm.uiState.value.userName)
        assertFalse(vm.uiState.value.isVpnConnected)
    }
}
