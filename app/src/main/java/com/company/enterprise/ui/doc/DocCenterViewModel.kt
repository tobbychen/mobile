package com.company.enterprise.ui.doc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.enterprise.data.model.WPSDocument
import com.company.enterprise.manager.VPNManager
import com.company.enterprise.manager.WPSDocManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DocCenterViewModel @Inject constructor(
    private val wpsDocManager: WPSDocManager,
    private val vpnManager: VPNManager
) : ViewModel() {

    enum class Tab { ALL, FAVORITES, RECENT }

    data class DocCenterUiState(
        val selectedTab: Tab = Tab.ALL,
        val documents: List<WPSDocument> = emptyList(),
        val favorites: List<WPSDocument> = emptyList(),
        val recent: List<WPSDocument> = emptyList(),
        val isVpnConnected: Boolean = false,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(DocCenterUiState())
    val uiState: StateFlow<DocCenterUiState> = _uiState.asStateFlow()

    init {
        observeVpnStatus()
        loadDocuments()
    }

    fun selectTab(tab: Tab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun loadDocuments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                wpsDocManager.initWPS()
                val result = wpsDocManager.loadDocuments()
                result.fold(
                    onSuccess = { docs ->
                        val favs = wpsDocManager.getFavoriteDocuments()
                        val recent = wpsDocManager.getRecentDocuments()
                        _uiState.update {
                            it.copy(
                                documents = docs,
                                favorites = favs,
                                recent = recent,
                                isLoading = false
                            )
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(isLoading = false, error = e.message)
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(documents = emptyList(), isLoading = false)
                }
            }
        }
    }

    fun toggleFavorite(doc: WPSDocument) {
        viewModelScope.launch {
            val favs = _uiState.value.favorites
            if (favs.any { it.id == doc.id }) {
                wpsDocManager.removeFromFavorites(doc)
            } else {
                wpsDocManager.addToFavorites(doc)
            }
            loadDocuments()
        }
    }

    fun refresh() {
        loadDocuments()
    }

    private fun observeVpnStatus() {
        viewModelScope.launch {
            vpnManager.statusUpdates.collect { status ->
                _uiState.update { it.copy(isVpnConnected = status.connected) }
            }
        }
    }
}
