package com.company.enterprise.integration

import com.company.enterprise.data.api.DocApi
import com.company.enterprise.data.api.MatrixApi
import com.company.enterprise.data.model.WPSDocument
import com.company.enterprise.manager.DocumentCache
import com.company.enterprise.manager.IMManager
import com.company.enterprise.manager.TokenStorage
import com.company.enterprise.manager.VPNManager
import com.company.enterprise.manager.VpnStatus
import com.company.enterprise.manager.WPSDocManager
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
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
 * Integration tests verifying Manager-to-Manager interactions.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ManagerIntegrationTest {

    // Shared dependencies
    private lateinit var mockTokenStorage: TokenStorage
    private lateinit var mockDocApi: DocApi
    private lateinit var mockDocCache: DocumentCache
    private lateinit var mockMatrixApi: MatrixApi

    // VPN dependencies
    private lateinit var vpnStatusFlow: MutableStateFlow<VpnStatus>
    private lateinit var vpnConfigStorage: com.company.enterprise.manager.VPNConfigStorage

    @Before
    fun setup() {
        mockTokenStorage = mockk(relaxed = true)
        mockDocApi = mockk()
        mockDocCache = mockk(relaxed = true)
        mockMatrixApi = mockk()
        vpnStatusFlow = MutableStateFlow(VpnStatus(connected = false))
        vpnConfigStorage = mockk(relaxed = true)
    }

    // ----- VPN ↔ WPSDocManager Integration -----

    @Test
    fun `WPSDocManager openDocument should return null when VPN disconnected`() = runTest {
        // Given - VPN is disconnected
        val mockVpnService = mockk<com.company.enterprise.manager.OpenVpnService>()
        every { mockVpnService.statusUpdates } returns vpnStatusFlow
        every { mockVpnService.isAvailable() } returns true
        every { mockVpnService.getStatus() } returns VpnStatus(connected = false)
        val vpnManager = VPNManager(mockVpnService, vpnConfigStorage)
        val docManager = WPSDocManager(mockDocApi, mockDocCache, vpnManager)

        val doc = WPSDocument("d1", "test.docx", "/test.docx", 100, 1000L, "docx")

        // When
        val intent = docManager.openDocument(doc)

        // Then - VPN disconnected, should return null
        assertNull(intent)
    }

    @Test
    fun `WPSDocManager openDocument should return intent when VPN connected`() = runTest {
        // Given - VPN is connected
        val mockVpnService = mockk<com.company.enterprise.manager.OpenVpnService>()
        every { mockVpnService.statusUpdates } returns vpnStatusFlow
        every { mockVpnService.isAvailable() } returns true
        every { mockVpnService.getStatus() } returns VpnStatus(connected = true, serverAddress = "vpn.local")
        val vpnManager = VPNManager(mockVpnService, vpnConfigStorage)
        val docManager = WPSDocManager(mockDocApi, mockDocCache, vpnManager)

        val doc = WPSDocument("d1", "test.docx", "/test.docx", 100, 1000L, "docx")

        // When
        val intent = docManager.openDocument(doc)

        // Then - VPN connected, should return an Intent
        assertNotNull(intent)
    }

    // ----- IM ↔ Token Integration -----

    @Test
    fun `IMManager isLoggedIn should return false when no token`() = runTest {
        // Given
        every { mockTokenStorage.getAccessToken() } returns null
        val imManager = IMManager(mockMatrixApi, mockTokenStorage)

        // When
        val result = imManager.isLoggedIn()

        // Then
        assertFalse(result)
    }

    @Test
    fun `IMManager isLoggedIn should return true when token exists`() = runTest {
        // Given
        every { mockTokenStorage.getAccessToken() } returns "valid-token"
        val imManager = IMManager(mockMatrixApi, mockTokenStorage)

        // When
        val result = imManager.isLoggedIn()

        // Then
        assertTrue(result)
    }

    // ----- VPN Status Flow Integration -----

    @Test
    fun `VPN statusUpdates flow should emit disconnected by default`() = runTest {
        // Given
        val mockVpnService = mockk<com.company.enterprise.manager.OpenVpnService>()
        every { mockVpnService.statusUpdates } returns vpnStatusFlow
        every { mockVpnService.getStatus() } returns VpnStatus(connected = false)

        // When
        val vpnManager = VPNManager(mockVpnService, vpnConfigStorage)

        // Then
        val status = vpnManager.getStatus()
        assertFalse(status.connected)
    }

    @Test
    fun `VPN status flow reflect connection state change`() = runTest {
        // Given
        val mockVpnService = mockk<com.company.enterprise.manager.OpenVpnService>()
        every { mockVpnService.statusUpdates } returns vpnStatusFlow
        every { mockVpnService.getStatus() } returns VpnStatus(connected = false)

        val vpnManager = VPNManager(mockVpnService, vpnConfigStorage)
        assertFalse(vpnManager.getStatus().connected)

        // When - VPN connects
        vpnStatusFlow.value = VpnStatus(connected = true, serverAddress = "vpn.local")
        every { mockVpnService.getStatus() } returns VpnStatus(connected = true, serverAddress = "vpn.local")

        // Then
        assertTrue(vpnManager.getStatus().connected)
        assertEquals("vpn.local", vpnManager.getStatus().serverAddress)
    }
}
