package com.company.enterprise.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.enterprise.manager.IMManager
import com.company.enterprise.manager.KeycloakAuthManager
import com.company.enterprise.manager.VPNManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authManager: KeycloakAuthManager,
    private val vpnManager: VPNManager,
    private val imManager: IMManager
) : ViewModel() {

    data class HomeUiState(
        val userName: String = "Welcome",
        val isVpnConnected: Boolean = false,
        val isLoggedIn: Boolean = false,
        val isMatrixLoggedIn: Boolean = false,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeVpnStatus()
        loadState()
    }

    fun loadState() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val loggedIn = authManager.isLoggedIn()
                val userInfo = authManager.getUserInfo()
                val userName = userInfo?.displayName ?: userInfo?.username ?: "Welcome"
                _uiState.update {
                    it.copy(
                        isLoggedIn = loggedIn,
                        userName = userName,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                // Server not available — show offline state gracefully
                _uiState.update {
                    it.copy(isLoggedIn = false, isLoading = false, error = null)
                }
            }
        }
        // Also trigger Matrix login
        loginToMatrix()
    }

    fun refresh() {
        loadState()
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authManager.logout()
            } catch (_: Exception) { }
            _uiState.update {
                it.copy(isLoggedIn = false, userName = "Welcome", isVpnConnected = false)
            }
        }
    }

    private var lastVpnConnected = false

    private fun observeVpnStatus() {
        viewModelScope.launch {
            vpnManager.statusUpdates.collect { status ->
                _uiState.update { it.copy(isVpnConnected = status.connected) }
                lastVpnConnected = status.connected
            }
        }
    }

    private fun loginToMatrix() {
        viewModelScope.launch {
            try {
                // Use same credentials as Keycloak (enterprise SSO)
                val userInfo = authManager.getUserInfo()
                val username = userInfo?.username ?: return@launch
                val result = imManager.login(username, "test") // dev password
                result.fold(
                    onSuccess = {
                        _uiState.update { it.copy(isMatrixLoggedIn = true) }
                    },
                    onFailure = { /* Matrix may not be reachable yet */ }
                )
            } catch (_: Exception) { }
        }
    }
}
