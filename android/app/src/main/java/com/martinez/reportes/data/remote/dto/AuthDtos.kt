package com.martinez.reportes.data.remote.dto

import com.martinez.reportes.data.model.User

/** Cuerpo de la petición de registro. */
data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String,
)

/** Cuerpo de la petición de inicio de sesión. */
data class LoginRequest(
    val email: String,
    val password: String,
)

/** Usuario tal como lo devuelve el backend. */
data class UserDto(
    val id: Int,
    val email: String,
    val name: String,
    val createdAt: String? = null,
) {
    fun toDomain() = User(id = id, email = email, name = name)
}

/** Respuesta de register/login: usuario + token JWT. */
data class AuthResponse(
    val user: UserDto,
    val token: String,
)

/** Respuesta de GET /api/auth/me. */
data class MeResponse(
    val user: UserDto,
)
