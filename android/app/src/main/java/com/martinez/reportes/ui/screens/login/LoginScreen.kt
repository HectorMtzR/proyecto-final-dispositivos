package com.martinez.reportes.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.martinez.reportes.ui.components.AppTextField
import com.martinez.reportes.ui.components.ErrorBanner
import com.martinez.reportes.ui.components.PrimaryButton

/** Pantalla de inicio de sesión. */
@Composable
fun LoginScreen(
    factory: ViewModelProvider.Factory,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.loginSuccess) {
        if (state.loginSuccess) onLoginSuccess()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Bienvenido",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Inicia sesión para ver y crear reportes",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 32.dp),
        )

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
            text = "Iniciar sesión",
            onClick = viewModel::login,
            loading = state.isLoading,
        )

        TextButton(
            onClick = onNavigateToRegister,
            enabled = !state.isLoading,
            modifier = Modifier
                .padding(top = 8.dp)
                .align(Alignment.CenterHorizontally),
        ) {
            Text("¿No tienes cuenta? Regístrate")
        }
    }
}
