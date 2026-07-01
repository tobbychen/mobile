package com.company.enterprise.ui.auth

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.enterprise.manager.KeycloakAuthManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authManager: KeycloakAuthManager
) : ViewModel() {

    data class LoginUiState(
        val isLoading: Boolean = false,
        val isLoggedIn: Boolean = false,
        val authUrl: String? = null,
        val username: String = "test",
        val password: String = "test",
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        checkLoginState()
    }

    /**
     * Check if user already has a valid session.
     */
    fun checkLoginState() {
        viewModelScope.launch {
            try {
                val loggedIn = authManager.isLoggedIn()
                _uiState.update { it.copy(isLoggedIn = loggedIn) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoggedIn = false) }
            }
        }
    }

    /**
     * Build authorization URL and prepare for browser redirect.
     */
    fun updateUsername(value: String) { _uiState.update { it.copy(username = value, error = null) } }
    fun updatePassword(value: String) { _uiState.update { it.copy(password = value, error = null) } }

    fun login() {
        val user = _uiState.value.username.trim()
        val pass = _uiState.value.password.trim()
        if (user.isBlank() || pass.isBlank()) {
            _uiState.update { it.copy(error = "Please enter username and password") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authManager.loginWithPassword(user, pass)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoggedIn = true, isLoading = false) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Login failed") }
                }
            )
        }
    }

    fun startLogin() {
        val url = authManager.buildAuthorizationUrl()
        _uiState.update { it.copy(authUrl = url, error = null) }
    }

    /**
     * Process the OIDC callback URI from the browser redirect.
     */
    fun handleCallback(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authManager.handleCallback(uri)
            result.fold(
                onSuccess = { authCode ->
                    val loginResult = authManager.login(authCode.code)
                    loginResult.fold(
                        onSuccess = {
                            _uiState.update {
                                it.copy(isLoggedIn = true, isLoading = false, authUrl = null)
                            }
                        },
                        onFailure = { e ->
                            _uiState.update {
                                it.copy(isLoading = false, error = e.message ?: "Login failed")
                            }
                        }
                    )
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Auth callback failed")
                    }
                }
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
