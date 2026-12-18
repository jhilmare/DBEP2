package com.perutravel.app.core.common

/**
 * Errores normalizados de la aplicación para desacoplar la UI de excepciones de red o persistencia.
 */
sealed interface AppError {
    val userMessage: String

    data class Network(
        override val userMessage: String = "No pudimos conectarnos al servicio. Intenta nuevamente."
    ) : AppError

    data class Offline(
        override val userMessage: String = "Sin conexión a internet. Mostrando datos disponibles localmente."
    ) : AppError

    data class NotFound(
        override val userMessage: String = "No encontramos el recurso solicitado."
    ) : AppError

    data class Unauthorized(
        override val userMessage: String = "Necesitas iniciar sesión para completar esta acción."
    ) : AppError

    data class Server(
        val code: Int,
        override val userMessage: String = "El servidor respondió con un error ($code)."
    ) : AppError

    data class LocalStorage(
        override val userMessage: String = "No fue posible acceder al almacenamiento local."
    ) : AppError

    data class ServiceNotConfigured(
        val serviceName: String,
        override val userMessage: String = "$serviceName aún requiere configuración de credenciales o backend."
    ) : AppError

    data class Validation(
        override val userMessage: String
    ) : AppError

    data class Unknown(
        override val userMessage: String = "Ocurrió un error inesperado."
    ) : AppError
}
