package com.company.enterprise.ui

/**
 * Generic UI state wrapper for ViewModels.
 * Encapsulates loading, error, and data states for screen composables.
 */
data class BaseUiState<T>(
    val data: T? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val hasData: Boolean get() = data != null
    val hasError: Boolean get() = error != null
}
