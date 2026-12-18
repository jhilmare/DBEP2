package com.perutravel.app.core.network

import com.perutravel.app.core.common.AppError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.toAppError(): AppError = when (this) {
    is UnknownHostException -> AppError.Offline()
    is SocketTimeoutException -> AppError.Network("La solicitud tardó demasiado. Intenta nuevamente.")
    is IOException -> AppError.Network()
    is HttpException -> when (code()) {
        401, 403 -> AppError.Unauthorized()
        404 -> AppError.NotFound()
        else -> AppError.Server(code())
    }
    is SerializationException -> AppError.Unknown("Los datos recibidos no tienen el formato esperado.")
    else -> AppError.Unknown(message ?: "Ocurrió un error inesperado.")
}
