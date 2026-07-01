package com.company.enterprise.ui.vpn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.enterprise.manager.VPNManager
import com.company.enterprise.manager.VpnDiagnostics
import com.company.enterprise.manager.VpnStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VPNViewModel @Inject constructor(
    private val vpnManager: VPNManager
) : ViewModel() {

    data class VpnUiState(
        val isConnected: Boolean = false,
        val serverAddress: String? = null,
        val dnsServers: List<String> = emptyList(),
        val clientIp: String? = null,
        val protocol: String? = null,
        val diagnostics: VpnDiagnostics? = null,
        val configText: String = "",
        val isLoading: Boolean = false,
        val error: String? = null,
        val vpnPermissionIntent: android.content.Intent? = null
    )

    private val _uiState = MutableStateFlow(VpnUiState())
    val uiState: StateFlow<VpnUiState> = _uiState.asStateFlow()

    init {
        observeStatus()
        loadStatus()
        loadConfigFromFile()
    }

    /** Dev shortcut: auto-load OVPN config from accessible location */
    private fun loadConfigFromFile() {
        try {
            // Try multiple paths
            val paths = listOf("/data/local/tmp/client.ovpn", "/sdcard/client.ovpn")
            for (path in paths) {
                val file = java.io.File(path)
                if (file.exists()) {
                    val content = file.readText()
                    if (content.isNotBlank()) {
                        _uiState.update { it.copy(configText = content) }
                        break
                    }
                }
            }
        } catch (_: Exception) { }
    }

    fun connect() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, vpnPermissionIntent = null) }
            val config = _uiState.value.configText
            if (config.isBlank()) {
                _uiState.update { it.copy(isLoading = false, error = "Please paste OVPN config first") }
                return@launch
            }
            val result = vpnManager.connect(config)
            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { e ->
                    if (e is com.company.enterprise.manager.VpnPermissionRequiredException) {
                        _uiState.update { it.copy(isLoading = false, vpnPermissionIntent = e.intent) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, error = e.message ?: "Connection failed") }
                    }
                }
            )
        }
    }

    fun onPermissionGranted() {
        _uiState.update { it.copy(vpnPermissionIntent = null) }
        connect()
    }

    fun disconnect() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = vpnManager.disconnect()
            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Disconnect failed") }
                }
            )
        }
    }

    fun updateConfig(config: String) {
        _uiState.update { it.copy(configText = config, error = null) }
    }

    fun refreshDiagnostics() {
        viewModelScope.launch {
            val diag = vpnManager.getDiagnostics()
            _uiState.update { it.copy(diagnostics = diag) }
        }
    }

    private fun loadStatus() {
        viewModelScope.launch {
            val status = vpnManager.getStatus()
            updateStatus(status)
        }
    }

    private fun observeStatus() {
        viewModelScope.launch {
            vpnManager.statusUpdates.collect { status ->
                updateStatus(status)
            }
        }
    }

    private fun updateStatus(status: VpnStatus) {
        _uiState.update {
            it.copy(
                isConnected = status.connected,
                serverAddress = status.serverAddress,
                dnsServers = status.dnsServers,
                protocol = status.protocol,
                clientIp = status.routes.firstOrNull()
            )
        }
    }
}
