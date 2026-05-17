package com.martinez.reportes.ui.screens.create

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.martinez.reportes.ui.components.AppTextField
import com.martinez.reportes.ui.components.ErrorBanner
import com.martinez.reportes.ui.components.LoadingOverlay
import com.martinez.reportes.ui.components.PrimaryButton
import com.martinez.reportes.util.findActivity
import com.martinez.reportes.util.openAppSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Pantalla de creación de un reporte: título, descripción, GPS y foto. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    factory: ViewModelProvider.Factory,
    onReportCreated: () -> Unit,
    onNavigateBack: () -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: CreateReportViewModel = viewModel(factory = factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Lanzador de la cámara nativa (Intent ACTION_IMAGE_CAPTURE vía contrato).
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success -> viewModel.onPhotoCaptured(success) }

    // Lanzador de la solicitud de permisos de ubicación.
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.fetchLocation()
        } else {
            val activity = context.findActivity()
            val permanentlyDenied = activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                )
            viewModel.onLocationPermissionDenied(permanentlyDenied)
        }
    }

    /** Comprueba el permiso y, según el caso, obtiene la ubicación o lo solicita. */
    fun requestLocation() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            viewModel.fetchLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) onSessionExpired()
    }

    // Al crear el reporte: muestra el snackbar y vuelve a la lista.
    LaunchedEffect(state.success) {
        if (state.success) {
            launch { snackbarHostState.showSnackbar("Reporte creado") }
            delay(900)
            onReportCreated()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo reporte") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !state.isUploading) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                AppTextField(
                    value = state.title,
                    onValueChange = viewModel::onTitleChange,
                    label = "Título",
                    enabled = !state.isUploading,
                )
                Spacer(Modifier.height(16.dp))
                AppTextField(
                    value = state.description,
                    onValueChange = viewModel::onDescriptionChange,
                    label = "Descripción",
                    singleLine = false,
                    minLines = 4,
                    enabled = !state.isUploading,
                )

                Spacer(Modifier.height(24.dp))
                LocationSection(
                    latitude = state.latitude,
                    longitude = state.longitude,
                    isFetching = state.isFetchingLocation,
                    locationError = state.locationError,
                    showOpenSettings = state.showOpenSettings,
                    enabled = !state.isUploading,
                    onRequestLocation = ::requestLocation,
                    onOpenSettings = { context.openAppSettings() },
                )

                Spacer(Modifier.height(24.dp))
                PhotoSection(
                    photoUri = state.photoUri,
                    enabled = !state.isUploading,
                    onTakePhoto = { cameraLauncher.launch(viewModel.createPhotoUri()) },
                )

                if (state.error != null) {
                    Spacer(Modifier.height(20.dp))
                    ErrorBanner(message = state.error!!)
                }

                Spacer(Modifier.height(28.dp))
                PrimaryButton(
                    text = "Guardar reporte",
                    onClick = viewModel::submit,
                    enabled = state.canSubmit && !state.isUploading,
                    loading = state.isUploading,
                )
                Spacer(Modifier.height(16.dp))
            }

            if (state.isUploading) {
                LoadingOverlay(message = "Subiendo reporte…")
            }
        }
    }
}

/** Sección de captura de la ubicación GPS. */
@Composable
private fun LocationSection(
    latitude: Double?,
    longitude: Double?,
    isFetching: Boolean,
    locationError: String?,
    showOpenSettings: Boolean,
    enabled: Boolean,
    onRequestLocation: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    SectionTitle("Ubicación")
    Spacer(Modifier.height(8.dp))

    OutlinedButton(
        onClick = onRequestLocation,
        enabled = enabled && !isFetching,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (isFetching) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("  Obtener ubicación GPS")
        }
    }

    if (latitude != null && longitude != null) {
        Text(
            text = "Lat: %.6f   Long: %.6f".format(latitude, longitude),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 8.dp),
        )
    }

    if (locationError != null) {
        Text(
            text = locationError,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (showOpenSettings) {
            TextButton(onClick = onOpenSettings) {
                Text("Abrir ajustes")
            }
        }
    }
}

/** Sección de captura de la foto con la cámara nativa. */
@Composable
private fun PhotoSection(
    photoUri: android.net.Uri?,
    enabled: Boolean,
    onTakePhoto: () -> Unit,
) {
    SectionTitle("Foto")
    Spacer(Modifier.height(8.dp))

    OutlinedButton(
        onClick = onTakePhoto,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(if (photoUri == null) "  Tomar foto" else "  Volver a tomar foto")
    }

    if (photoUri != null) {
        AsyncImage(
            model = photoUri,
            contentDescription = "Foto del reporte",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(12.dp)),
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
