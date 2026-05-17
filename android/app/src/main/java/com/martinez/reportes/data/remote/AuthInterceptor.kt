package com.martinez.reportes.data.remote

import com.martinez.reportes.data.local.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor OkHttp que añade el header `Authorization: Bearer <token>` cuando
 * hay un JWT guardado. La lectura del token es síncrona (runBlocking) porque la
 * cadena de interceptores de OkHttp no es suspendida.
 */
class AuthInterceptor(
    private val tokenDataStore: TokenDataStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenDataStore.getToken() }
        val request = chain.request()

        val authenticated = if (!token.isNullOrBlank()) {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }

        return chain.proceed(authenticated)
    }
}
