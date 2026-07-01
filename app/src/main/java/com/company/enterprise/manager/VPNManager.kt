package com.company.enterprise.manager

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * VPN connection status
 */
data class VpnStatus(
    val connected: Boolean,
    val serverAddress: String? = null,
    val connectedAt: java.time.Instant? = null,
    val dnsServers: List<String> = emptyList(),
    val routes: List<String> = emptyList(),
    val bandwidth: Bandwidth? = null,
    val protocol: String? = null
)

data class Bandwidth(
    val bytesReceived: Long,
    val bytesSent: Long,
    val receiveRate: Long,
    val sendRate: Long
)

/**
 * VPN connection diagnostics
 */
data class VpnDiagnostics(
    val connected: Boolean,
    val serverAddress: String? = null,
    val uptimeSeconds: Long = 0,
    val bytesReceived: Long = 0,
    val bytesSent: Long = 0,
    val latencyMs: Long = 0,
    val lastConnected: java.time.Instant? = null
)

/**
 * OpenVPN service interface - abstracts the actual VPN implementation
 */
interface OpenVpnService {
    fun isAvailable(): Boolean
    fun connect(config: String, certPath: String? = null): Result<Unit>
    fun disconnect(): Result<Unit>
    fun getStatus(): VpnStatus
    fun getDiagnostics(): VpnDiagnostics
    val statusUpdates: kotlinx.coroutines.flow.Flow<VpnStatus>
}

/**
 * VPN configuration storage
 */
interface VPNConfigStorage {
    fun saveConfig(config: String)
    fun getConfig(): String?
    fun clear()
}

/**
 * VPN Manager - manages OpenVPN connections
 */
class VPNManager @Inject constructor(
    private val vpnService: OpenVpnService,
    private val configStorage: VPNConfigStorage
) {
    private val _statusFlow = MutableStateFlow(VpnStatus(connected = false))

    /**
     * Connect to VPN with the given .ovpn config
     */
    suspend fun connect(config: String, certPath: String? = null): Result<Unit> {
        if (!vpnService.isAvailable()) {
            return Result.failure(IllegalStateException("OpenVPN service unavailable"))
        }

        if (config.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid config"))
        }

        val result = vpnService.connect(config, certPath)
        if (result.isSuccess) {
            configStorage.saveConfig(config)
        }
        return result
    }

    /**
     * Disconnect from VPN
     */
    suspend fun disconnect(): Result<Unit> {
        return vpnService.disconnect()
    }

    /**
     * Get current VPN status
     */
    suspend fun getStatus(): VpnStatus {
        return vpnService.getStatus()
    }

    /**
     * Get VPN connection diagnostics
     */
    suspend fun getDiagnostics(): VpnDiagnostics {
        return vpnService.getDiagnostics()
    }

    /**
     * Check if VPN is logged in (connected)
     */
    suspend fun isLoggedIn(): Boolean {
        return getStatus().connected
    }

    /**
     * Status updates flow
     */
    val statusUpdates: Flow<VpnStatus> = vpnService.statusUpdates
}
