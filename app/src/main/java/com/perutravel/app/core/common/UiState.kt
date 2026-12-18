package com.perutravel.app.core.common

/**
 * Estado estándar de interfaz expuesto por los ViewModels vía StateFlow.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Empty(val message: String) : UiState<Nothing>
    data class Error(
        val error: AppError,
        val isRetryable: Boolean = true
    ) : UiState<Nothing>
}
