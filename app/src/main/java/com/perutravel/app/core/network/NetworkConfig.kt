package com.perutravel.app.core.network

import com.perutravel.app.BuildConfig

/**
 * Configuración de endpoints remotos apuntando al backend Spring Boot.
 * En debug apunta al host local del emulador (10.0.2.2:8080).
 */
data class NetworkConfig(
    val baseUrl: String = buildBaseUrl(),
    val isBackendConfigured: Boolean = BuildConfig.API_HOST.isNotBlank()
) {
    companion object {
        private fun buildBaseUrl(): String {
            val scheme = if (BuildConfig.API_USE_HTTPS) "https" else "http"
            val includePort = !(BuildConfig.API_USE_HTTPS && BuildConfig.API_PORT == 443) &&
                !(!BuildConfig.API_USE_HTTPS && BuildConfig.API_PORT == 80)
            val portPart = if (includePort) ":${BuildConfig.API_PORT}" else ""
            return "$scheme://${BuildConfig.API_HOST}$portPart/"
        }
    }
}
