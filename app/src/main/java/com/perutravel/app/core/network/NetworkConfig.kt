package com.perutravel.app.core.network

/**
 * Configuración de endpoints remotos. Mientras no exista backend confirmado,
 * la app opera en modo local/demostración sin simular llamadas HTTP.
 */
data class NetworkConfig(
    val baseUrl: String = DEFAULT_UNCONFIGURED_BASE_URL,
    val isBackendConfigured: Boolean = false
) {
    companion object {
        const val DEFAULT_UNCONFIGURED_BASE_URL = "https://unconfigured.perutravel.invalid/"
    }
}
