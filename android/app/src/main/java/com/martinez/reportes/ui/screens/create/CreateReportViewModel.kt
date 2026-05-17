package com.martinez.reportes.ui.screens.create

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.martinez.reportes.data.remote.AppError
import com.martinez.reportes.data.repository.ReportsRepository
import com.martinez.reportes.util.ImageFileHelper
import com.martinez.reportes.util.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/** Estado de la pantalla de creación de reportes. */
data class CreateReportUiState(
    val title: String = "",
    val description: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val photoUri: Uri? = null,
    val isFetchingLocation: Boolean = false,
    val locationError: String? = null,
    val showOpenSettings: Boolean = false,
    val isUploading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
    val sessionExpired: Boolean = false,
) {
    /** El reporte solo puede guardarse con título, descripción, GPS y foto. */
    val canSubmit: Boolean
        get() = title.isNotBlank() &&
            description.isNotBlank() &&
            latitude != null &&
            longitude != null &&
            photoUri != null
}

/**
 * Lógica de creación de reportes: captura de ubicación GPS, foto de cámara y
 * envío multipart al backend. Es [AndroidViewModel] porque necesita el Context
 * de la app para la ubicación y los archivos temporales.
 */
class CreateReportViewModel(
    application: Application,
    private val reportsRepository: ReportsRepository,
) : AndroidViewModel(application) {

    private val locationHelper = LocationHelper(application)

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    // Archivo donde la cámara escribirá la foto pendiente de confirmación.
    private var pendingPhotoFile: File? = null

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, error = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, error = null) }
    }

    /** Crea el archivo destino y devuelve el URI que se entrega a la cámara. */
    fun createPhotoUri(): Uri {
        val context = getApplication<Application>()
        val file = ImageFileHelper.createImageFile(context)
        pendingPhotoFile = file
        return ImageFileHelper.getUriForFile(context, file)
    }

    /** Resultado de la cámara: si fue exitoso, muestra la foto como preview. */
    fun onPhotoCaptured(success: Boolean) {
        val file = pendingPhotoFile
        if (success && file != null) {
            val uri = ImageFileHelper.getUriForFile(getApplication(), file)
            _uiState.update { it.copy(photoUri = uri, error = null) }
        } else {
            file?.delete()
            pendingPhotoFile = null
        }
    }

    /** Obtiene la ubicación actual (el permiso debe estar concedido). */
    fun fetchLocation() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isFetchingLocation = true, locationError = null, showOpenSettings = false)
            }
            val location = locationHelper.getCurrentLocation()
            if (location != null) {
                _uiState.update {
                    it.copy(
                        isFetchingLocation = false,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        locationError = null,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isFetchingLocation = false,
                        locationError = "No se pudo obtener la ubicación. Activa el GPS e inténtalo de nuevo.",
                    )
                }
            }
        }
    }

    /** El usuario negó el permiso de ubicación. */
    fun onLocationPermissionDenied(permanently: Boolean) {
        _uiState.update {
            it.copy(
                locationError = if (permanently) {
                    "Permiso de ubicación denegado. Concédelo desde los ajustes de la app."
                } else {
                    "Se necesita el permiso de ubicación para registrar las coordenadas."
                },
                showOpenSettings = permanently,
            )
        }
    }

    /** Envía el reporte al backend como multipart/form-data. */
    fun submit() {
        val state = _uiState.value
        val file = pendingPhotoFile
        if (!state.canSubmit || file == null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, error = null) }
            reportsRepository.createReport(
                title = state.title.trim(),
                description = state.description.trim(),
                latitude = state.latitude!!,
                longitude = state.longitude!!,
                imageFile = file,
            )
                .onSuccess {
                    _uiState.update { it.copy(isUploading = false, success = true) }
                }
                .onFailure { e ->
                    val sessionExpired = (e as? AppError)?.isAuthError == true
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            error = e.message,
                            sessionExpired = sessionExpired,
                        )
                    }
                }
        }
    }
}
