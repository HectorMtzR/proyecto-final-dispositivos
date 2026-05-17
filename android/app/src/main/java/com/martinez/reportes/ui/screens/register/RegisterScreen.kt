package com.martinez.reportes.ui.screens.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.martinez.reportes.ui.components.AppTextField
import com.martinez.reportes.ui.components.ErrorBanner
import com.martinez.reportes.ui.components.PrimaryButton

/** Pantalla de registro de un nuevo usuario. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    factory: ViewModelProvider.Factory,
    onRegisterSuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.registerSuccess) {
        if (state.registerSuccess) onRegisterSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !state.isLoading) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Regístrate para empezar a crear reportes",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 24.dp),
            )

            AppTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = "Nombre",
                enabled = !state.isLoading,
                isError = state.nameError != null,
                supportingText = state.nameError,
            )
            Spacer(Modifier.height(16.dp))
            AppTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = "Correo electrónico",
                keyboardType = KeyboardType.Email,
                enabled = !state.isLoading,
                isError = state.emailError != null,
                supportingText = state.emailError,
            )
            Spacer(Modifier.height(16.dp))
            AppTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Contraseña",
                keyboardType = KeyboardType.Password,
                isPassword = true,
                enabled = !state.isLoading,
                isError = state.passwordError != null,
                supportingText = state.passwordError,
            )

            if (state.error != null) {
                Spacer(Modifier.height(16.dp))
                ErrorBanner(message = state.error!!)
            }

            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = "Crear cuenta",
                onClick = viewModel::register,
                loading = state.isLoading,
            )
        }
    }
}
