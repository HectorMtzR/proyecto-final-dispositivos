package com.martinez.reportes.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martinez.reportes.data.model.Report
import com.martinez.reportes.data.remote.AppError
import com.martinez.reportes.data.repository.AuthRepository
import com.martinez.reportes.data.repository.ReportsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la pantalla de lista de reportes. */
data class ReportsListUiState(
    val reports: List<Report> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val navigateToLogin: Boolean = false,
)

/** Carga, refresca y permite cerrar sesión desde la lista de reportes. */
class ReportsListViewModel(
    private val reportsRepository: ReportsRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsListUiState())
    val uiState: StateFlow<ReportsListUiState> = _uiState.asStateFlow()

    /** Carga la lista (la dispara la pantalla al entrar y al volver a ella). */
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            fetch()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    /** Recarga por gesto pull-to-refresh (indicador propio del gesto). */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            fetch()
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(navigateToLogin = true) }
        }
    }

    private suspend fun fetch() {
        reportsRepository.getReports()
            .onSuccess { reports -> _uiState.update { it.copy(reports = reports, error = null) } }
            .onFailure { e -> handleError(e) }
    }

    /** Si el error es de sesión expirada, cierra sesión y solicita ir a login. */
    private fun handleError(e: Throwable) {
        if ((e as? AppError)?.isAuthError == true) {
            viewModelScope.launch { authRepository.logout() }
            _uiState.update { it.copy(error = e.message, navigateToLogin = true) }
        } else {
            _uiState.update { it.copy(error = e.message) }
        }
    }
}
