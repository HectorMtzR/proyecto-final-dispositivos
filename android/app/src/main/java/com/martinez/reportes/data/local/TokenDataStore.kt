package com.martinez.reportes.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Instancia única de DataStore asociada al Context de la aplicación.
private val Context.authDataStore by preferencesDataStore(name = "auth")

/** Guarda y recupera el token JWT de forma persistente con DataStore. */
class TokenDataStore(private val context: Context) {

    /** Flujo observable del token (null si no hay sesión). */
    val tokenFlow: Flow<String?> = context.authDataStore.data
        .map { prefs -> prefs[KEY_TOKEN] }

    /** Lectura puntual del token. */
    suspend fun getToken(): String? = tokenFlow.first()

    suspend fun saveToken(token: String) {
        context.authDataStore.edit { prefs -> prefs[KEY_TOKEN] = token }
    }

    suspend fun clearToken() {
        context.authDataStore.edit { prefs -> prefs.remove(KEY_TOKEN) }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("jwt_token")
    }
}
