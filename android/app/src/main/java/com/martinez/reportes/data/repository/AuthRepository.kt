package com.martinez.reportes.data.repository

import com.martinez.reportes.data.local.TokenDataStore
import com.martinez.reportes.data.model.User
import com.martinez.reportes.data.remote.ApiService
import com.martinez.reportes.data.remote.dto.LoginRequest
import com.martinez.reportes.data.remote.dto.RegisterRequest
import com.martinez.reportes.data.remote.toAppError

/**
 * Repositorio de autenticación: registro, login, perfil y cierre de sesión.
 * Todas las operaciones de red devuelven [Result] con un mensaje de error legible.
 */
class AuthRepository(
    private val api: ApiService,
    private val tokenDataStore: TokenDataStore,
) {

    suspend fun register(email: String, password: String, name: String): Result<User> = try {
        val response = api.register(RegisterRequest(email = email, password = password, name = name))
        tokenDataStore.saveToken(response.token)
        Result.success(response.user.toDomain())
    } catch (e: Exception) {
        Result.failure(e.toAppError())
    }

    suspend fun login(email: String, password: String): Result<User> = try {
        val response = api.login(LoginRequest(email = email, password = password))
        tokenDataStore.saveToken(response.token)
        Result.success(response.user.toDomain())
    } catch (e: Exception) {
        Result.failure(e.toAppError())
    }

    /** Comprueba que el token guardado sigue siendo válido contra /api/auth/me. */
    suspend fun fetchProfile(): Result<User> = try {
        Result.success(api.me().user.toDomain())
    } catch (e: Exception) {
        Result.failure(e.toAppError())
    }

    suspend fun hasToken(): Boolean = !tokenDataStore.getToken().isNullOrBlank()

    suspend fun logout() {
        tokenDataStore.clearToken()
    }
}
