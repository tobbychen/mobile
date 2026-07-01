package com.company.enterprise.ui.vpn

import com.company.enterprise.manager.VPNManager
import com.company.enterprise.manager.VpnDiagnostics
import com.company.enterprise.manager.VpnStatus
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class VPNViewModelTest {

    private lateinit var mockVpnManager: VPNManager
    private lateinit var statusFlow: MutableStateFlow<VpnStatus>

    @Before
    fun setup() {
        mockVpnManager = mockk(relaxed = true)
        statusFlow = MutableStateFlow(VpnStatus(connected = false))
        every { mockVpnManager.statusUpdates } returns statusFlow
        coEvery { mockVpnManager.getStatus() } returns VpnStatus(connected = false)
    }

    @Test
    fun `initial state has default values`() = runTest {
        // When
        val vm = VPNViewModel(mockVpnManager)

        // Then
        assertFalse(vm.uiState.value.isConnected)
        assertNull(vm.uiState.value.serverAddress)
        assertEquals("", vm.uiState.value.configText)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `connect with blank config should show error`() = runTest {
        // Given
        val vm = VPNViewModel(mockVpnManager)

        // When
        vm.connect()

        // Then
        assertEquals("Please paste OVPN config first", vm.uiState.value.error)
        assertFalse(vm.uiState.value.isConnected)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `connect with config should call vpnManager`() = runTest {
        // Given
        val vm = VPNViewModel(mockVpnManager)
        vm.updateConfig("client\ndev tun\nproto tcp")
        coEvery { mockVpnManager.connect(any()) } returns Result.success(Unit)

        // When
        vm.connect()

        // Then
        assertFalse(vm.uiState.value.isLoading)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `connect failure should set error`() = runTest {
        // Given
        val vm = VPNViewModel(mockVpnManager)
        vm.updateConfig("valid config")
        coEvery { mockVpnManager.connect(any()) } returns Result.failure(RuntimeException("Server unreachable"))

        // When
        vm.connect()

        // Then
        assertEquals("Server unreachable", vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `disconnect should call vpnManager`() = runTest {
        // Given
        val vm = VPNViewModel(mockVpnManager)
        coEvery { mockVpnManager.disconnect() } returns Result.success(Unit)

        // When
        vm.disconnect()

        // Then
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `disconnect failure should set error`() = runTest {
        // Given
        val vm = VPNViewModel(mockVpnManager)
        coEvery { mockVpnManager.disconnect() } returns Result.failure(RuntimeException("Not connected"))

        // When
        vm.disconnect()

        // Then
        assertEquals("Not connected", vm.uiState.value.error)
    }

    @Test
    fun `VpnStatus flow should update UI state fields`() = runTest {
        // Given
        val vm = VPNViewModel(mockVpnManager)

        // When
        statusFlow.value = VpnStatus(
            connected = true,
            serverAddress = "vpn.testdns.com",
            dnsServers = listOf("10.96.0.1"),
            routes = listOf("10.8.0.2"),
            protocol = "OpenVPN"
        )

        // Then
        assertTrue(vm.uiState.value.isConnected)
        assertEquals("vpn.testdns.com", vm.uiState.value.serverAddress)
        assertEquals(listOf("10.96.0.1"), vm.uiState.value.dnsServers)
        assertEquals("10.8.0.2", vm.uiState.value.clientIp)
        assertEquals("OpenVPN", vm.uiState.value.protocol)
    }
}
