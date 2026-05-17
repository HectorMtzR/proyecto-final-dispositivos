package com.martinez.reportes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.martinez.reportes.di.AppContainer
import com.martinez.reportes.ui.appViewModelFactory
import com.martinez.reportes.ui.screens.create.CreateReportScreen
import com.martinez.reportes.ui.screens.detail.ReportDetailScreen
import com.martinez.reportes.ui.screens.login.LoginScreen
import com.martinez.reportes.ui.screens.register.RegisterScreen
import com.martinez.reportes.ui.screens.reports.ReportsListScreen
import com.martinez.reportes.ui.screens.splash.SplashScreen

/** Grafo de navegación de la app. */
@Composable
fun AppNavigation(container: AppContainer) {
    val navController = rememberNavController()
    val factory = appViewModelFactory(container)

    /** Navega a la lista limpiando el back stack (tras login/registro/splash). */
    fun goToReportsClearingStack() {
        navController.navigate(Routes.REPORTS) {
            popUpTo(0) { inclusive = true }
        }
    }

    /** Navega a login limpiando el back stack (tras cerrar sesión o sesión expirada). */
    fun goToLoginClearingStack() {
        navController.navigate(Routes.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                factory = factory,
                onAuthenticated = { goToReportsClearingStack() },
                onUnauthenticated = { goToLoginClearingStack() },
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                factory = factory,
                onLoginSuccess = { goToReportsClearingStack() },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                factory = factory,
                onRegisterSuccess = { goToReportsClearingStack() },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(Routes.REPORTS) {
            ReportsListScreen(
                factory = factory,
                onCreateReport = { navController.navigate(Routes.CREATE) },
                onOpenDetail = { reportId -> navController.navigate(Routes.detail(reportId)) },
                onLoggedOut = { goToLoginClearingStack() },
            )
        }

        composable(Routes.CREATE) {
            CreateReportScreen(
                factory = factory,
                onReportCreated = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() },
                onSessionExpired = { goToLoginClearingStack() },
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.DETAIL_ARG) { type = NavType.IntType }),
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getInt(Routes.DETAIL_ARG) ?: 0
            ReportDetailScreen(
                reportId = reportId,
                factory = factory,
                onNavigateBack = { navController.popBackStack() },
                onSessionExpired = { goToLoginClearingStack() },
            )
        }
    }
}
