package com.martinez.reportes.di

import android.content.Context
import com.martinez.reportes.data.local.TokenDataStore
import com.martinez.reportes.data.remote.RetrofitClient
import com.martinez.reportes.data.repository.AuthRepository
import com.martinez.reportes.data.repository.ReportsRepository

/**
 * Contenedor de dependencias creado una sola vez en [com.martinez.reportes.ReportesApplication].
 * Inyección manual: sin Hilt ni Koin, para mantener el flujo fácil de seguir.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val tokenDataStore: TokenDataStore = TokenDataStore(appContext)

    private val apiService = RetrofitClient.create(tokenDataStore)

    val authRepository: AuthRepository = AuthRepository(apiService, tokenDataStore)

    val reportsRepository: ReportsRepository = ReportsRepository(apiService)
}
