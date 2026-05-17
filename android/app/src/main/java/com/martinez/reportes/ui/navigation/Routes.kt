package com.martinez.reportes.ui.navigation

/** Rutas de navegación de la aplicación. */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val REPORTS = "reports"
    const val CREATE = "create"

    const val DETAIL = "detail/{reportId}"
    const val DETAIL_ARG = "reportId"

    /** Construye la ruta concreta del detalle para un id dado. */
    fun detail(reportId: Int): String = "detail/$reportId"
}
