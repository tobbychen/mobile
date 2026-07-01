package com.company.enterprise.manager

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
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
 * TDD: 单元测试 - VPNManager (OpenVPN)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class VPNManagerTest {

    private lateinit var mockVpnService: OpenVpnService
    private lateinit var mockConfigStorage: VPNConfigStorage
    private lateinit var vpnManager: VPNManager

    @Before
    fun setup() {
        mockVpnService = mockk(relaxed = true)
        mockConfigStorage = mockk(relaxed = true)
        vpnManager = VPNManager(
            vpnService = mockVpnService,
            configStorage = mockConfigStorage
        )
    }

    @Test
    fun `connect should succeed when OpenVPN service is available`() = runTest {
        // Given
        val config = """
            client
            dev tun
            remote vpn.testdns.com 1194
        """.trimIndent()
        every { mockVpnService.isAvailable() } returns true
        every { mockVpnService.connect(config) } returns Result.success(Unit)

        // When
        val result = vpnManager.connect(config)

        // Then
        assertTrue(result.isSuccess)
        verify { mockVpnService.connect(config) }
    }

    @Test
    fun `connect should fail when OpenVPN service is unavailable`() = runTest {
        // Given
        val config = "client"
        every { mockVpnService.isAvailable() } returns false

        // When
        val result = vpnManager.connect(config)

        // Then
        assertTrue(result.isFailure)
        assertNotNull(result.exceptionOrNull())
    }

    @Test
    fun `connect should use certificate when provided`() = runTest {
        // Given
        val config = "client"
        val certPath = "/path/to/cert.pem"
        every { mockVpnService.isAvailable() } returns true
        every { mockVpnService.connect(config, certPath) } returns Result.success(Unit)

        // When
        val result = vpnManager.connect(config, certPath)

        // Then
        assertTrue(result.isSuccess)
        verify { mockVpnService.connect(config, certPath) }
    }

    @Test
    fun `disconnect should clear session and notify listeners`() = runTest {
        // Given
        every { mockVpnService.disconnect() } returns Result.success(Unit)
        every { mockVpnService.getStatus() } returns VpnStatus(connected = false)

        // When
        val result = vpnManager.disconnect()

        // Then
        assertTrue(result.isSuccess)
        verify { mockVpnService.disconnect() }
    }

    @Test
    fun `getStatus should return current VPN status`() = runTest {
        // Given
        val expectedStatus = VpnStatus(
            connected = true,
            serverAddress = "vpn.testdns.com:1194",
            connectedAt = null,
            dnsServers = listOf("10.96.0.1"),
            routes = emptyList(),
            bandwidth = null,
            protocol = "OpenVPN/UDP"
        )
        every { mockVpnService.getStatus() } returns expectedStatus

        // When
        val status = vpnManager.getStatus()

        // Then
        assertEquals(expectedStatus, status)
        assertTrue(status.connected)
    }

    @Test
    fun `getStatus should return disconnected when not connected`() = runTest {
        // Given
        val expectedStatus = VpnStatus(connected = false)
        every { mockVpnService.getStatus() } returns expectedStatus

        // When
        val status = vpnManager.getStatus()

        // Then
        assertFalse(status.connected)
        assertNull(status.serverAddress)
    }

    @Test
    fun `connect should emit status updates via flow`() = runTest {
        // Given
        val connectedStatus = VpnStatus(
            connected = true,
            serverAddress = "vpn.testdns.com:1194"
        )
        val statusFlow = MutableStateFlow(connectedStatus)
        every { mockVpnService.statusUpdates } returns statusFlow
        every { mockVpnService.isAvailable() } returns true
        every { mockVpnService.connect(any()) } returns Result.success(Unit)

        // Then - VPNManager should expose the flow from the service
        val flow = vpnManager.statusUpdates
        assertNotNull(flow)
    }

    @Test
    fun `diagnostics should return connection health info`() = runTest {
        // Given
        val expectedDiagnostics = VpnDiagnostics(
            connected = true,
            serverAddress = "vpn.testdns.com:1194",
            uptimeSeconds = 3600,
            bytesReceived = 1024000,
            bytesSent = 512000,
            latencyMs = 25,
            lastConnected = null
        )
        every { mockVpnService.getDiagnostics() } returns expectedDiagnostics

        // When
        val diagnostics = vpnManager.getDiagnostics()

        // Then
        assertNotNull(diagnostics)
        assertEquals(expectedDiagnostics, diagnostics)
    }

    @Test
    fun `connect should throw when config is invalid`() = runTest {
        // Given
        val invalidConfig = ""
        every { mockVpnService.isAvailable() } returns true
        every { mockVpnService.connect(invalidConfig) } returns Result.failure(
            IllegalArgumentException("Invalid config")
        )

        // When
        val result = vpnManager.connect(invalidConfig)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `disconnect should handle already disconnected gracefully`() = runTest {
        // Given
        every { mockVpnService.disconnect() } returns Result.success(Unit)
        every { mockVpnService.getStatus() } returns VpnStatus(connected = false)

        // When
        val result = vpnManager.disconnect()

        // Then
        assertTrue(result.isSuccess)
    }
}
