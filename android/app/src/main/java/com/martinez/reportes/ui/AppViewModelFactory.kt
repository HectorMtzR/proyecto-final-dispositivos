package com.martinez.reportes.ui

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.martinez.reportes.di.AppContainer
import com.martinez.reportes.ui.screens.create.CreateReportViewModel
import com.martinez.reportes.ui.screens.detail.ReportDetailViewModel
import com.martinez.reportes.ui.screens.login.LoginViewModel
import com.martinez.reportes.ui.screens.register.RegisterViewModel
import com.martinez.reportes.ui.screens.reports.ReportsListViewModel
import com.martinez.reportes.ui.screens.splash.SplashViewModel

/**
 * Fábrica única de ViewModels. Como la inyección de dependencias es manual,
 * aquí se conecta cada ViewModel con los repositorios del [AppContainer].
 */
fun appViewModelFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
    initializer { SplashViewModel(container.authRepository) }
    initializer { LoginViewModel(container.authRepository) }
    initializer { RegisterViewModel(container.authRepository) }
    initializer { ReportsListViewModel(container.reportsRepository, container.authRepository) }
    initializer { ReportDetailViewModel(container.reportsRepository) }
    initializer {
        val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
        CreateReportViewModel(app, container.reportsRepository)
    }
}
