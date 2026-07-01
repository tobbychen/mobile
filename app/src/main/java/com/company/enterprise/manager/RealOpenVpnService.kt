package com.company.enterprise.manager

import android.content.Context
import android.content.Intent
import android.net.VpnService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class RealOpenVpnService(
    private val context: Context
) : OpenVpnService {

    private val _statusFlow = MutableStateFlow(VpnStatus(connected = false))
    override val statusUpdates: Flow<VpnStatus> = _statusFlow.asStateFlow()

    private var currentServerAddress: String? = null
    private var connected = false

    override fun isAvailable(): Boolean = true

    /** Returns a permission Intent if VPN not yet authorized, null if already granted */
    fun prepareVpn(): Intent? = VpnService.prepare(context)

    override fun connect(config: String, certPath: String?): Result<Unit> {
        return try {
            if (config.isBlank()) {
                return Result.failure(IllegalArgumentException("OVPN config is empty"))
            }

            // Check VPN permission
            val prepareIntent = VpnService.prepare(context)
            if (prepareIntent != null) {
                return Result.failure(
                    VpnPermissionRequiredException(prepareIntent)
                )
            }

            currentServerAddress = extractServerAddress(config)

            val intent = Intent(context, EnterpriseVpnService::class.java)
            intent.putExtra(EnterpriseVpnService.EXTRA_OVPN_CONFIG, config)
            intent.action = EnterpriseVpnService.ACTION_CONNECT
            context.startService(intent)

            connected = true
            _statusFlow.value = VpnStatus(
                connected = true,
                serverAddress = currentServerAddress,
                protocol = "OpenVPN"
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun disconnect(): Result<Unit> {
        return try {
            val intent = Intent(context, EnterpriseVpnService::class.java)
            intent.action = EnterpriseVpnService.ACTION_DISCONNECT
            context.startService(intent)

            connected = false
            _statusFlow.value = VpnStatus(connected = false)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getStatus(): VpnStatus = _statusFlow.value

    override fun getDiagnostics(): VpnDiagnostics =
        VpnDiagnostics(connected = connected, serverAddress = currentServerAddress)

    private fun extractServerAddress(config: String): String? {
        return config.lines()
            .firstOrNull { it.trimStart().startsWith("remote ") }
            ?.trim()
            ?.removePrefix("remote ")
            ?.split(" ")
            ?.firstOrNull()
    }
}

class VpnPermissionRequiredException(val intent: Intent) : Exception("VPN permission required")
