package com.martinez.reportes.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martinez.reportes.data.model.Report
import com.martinez.reportes.data.remote.AppError
import com.martinez.reportes.data.repository.ReportsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la pantalla de detalle de un reporte. */
data class ReportDetailUiState(
    val report: Report? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val sessionExpired: Boolean = false,
)

/** Carga el detalle de un reporte por su id. */
class ReportDetailViewModel(
    private val reportsRepository: ReportsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportDetailUiState())
    val uiState: StateFlow<ReportDetailUiState> = _uiState.asStateFlow()

    fun load(reportId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            reportsRepository.getReport(reportId)
                .onSuccess { report ->
                    _uiState.update { it.copy(isLoading = false, report = report) }
                }
                .onFailure { e ->
                    val sessionExpired = (e as? AppError)?.isAuthError == true
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message, sessionExpired = sessionExpired)
                    }
                }
        }
    }
}
