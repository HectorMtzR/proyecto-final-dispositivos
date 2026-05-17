package com.martinez.reportes.data.remote

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

/**
 * Error de aplicación con un mensaje legible en español. [isAuthError] indica
 * que la sesión expiró (401) y la app debe cerrar sesión.
 */
class AppError(
    override val message: String,
    val isAuthError: Boolean = false,
) : Exception(message)

/** Traduce cualquier excepción a un [AppError] con mensaje en español. */
fun Throwable.toAppError(): AppError = when (this) {
    is AppError -> this

    is HttpException -> {
        val bodyMessage = parseErrorBody()
        when (val code = code()) {
            401 -> AppError("Sesión expirada, inicia sesión de nuevo", isAuthError = true)
            409 -> AppError(bodyMessage ?: "El correo ya está registrado")
            in 400..499 -> AppError(bodyMessage ?: "Solicitud inválida (error $code)")
            else -> AppError("Error del servidor, intenta más tarde")
        }
    }

    is IOException -> AppError("Sin conexión, verifica tu red")

    else -> AppError(message ?: "Ocurrió un error inesperado")
}

/** Intenta leer el campo `error` del cuerpo de la respuesta fallida. */
private fun HttpException.parseErrorBody(): String? = try {
    val raw = response()?.errorBody()?.string()
    if (raw.isNullOrBlank()) null else JSONObject(raw).optString("error").ifBlank { null }
} catch (_: Exception) {
    null
}
