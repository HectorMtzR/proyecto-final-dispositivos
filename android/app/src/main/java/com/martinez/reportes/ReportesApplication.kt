package com.martinez.reportes

import android.app.Application
import com.martinez.reportes.di.AppContainer

/** Clase Application: crea el [AppContainer] global de la app. */
class ReportesApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
