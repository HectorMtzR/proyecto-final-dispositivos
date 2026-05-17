package com.martinez.reportes.ui.screens.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Pantalla inicial: decide entre lista (sesión válida) o login. */
@Composable
fun SplashScreen(
    factory: ViewModelProvider.Factory,
    onAuthenticated: () -> Unit,
    onUnauthenticated: () -> Unit,
    viewModel: SplashViewModel = viewModel(factory = factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffectState(state, onAuthenticated, onUnauthenticated)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primary,
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .padding(20.dp)
                    .size(56.dp),
            )
        }
        Text(
            text = "Reportes",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 20.dp),
        )
        CircularProgressIndicator(modifier = Modifier.padding(top = 32.dp))
    }
}

/** Reacciona al resultado de la comprobación de sesión navegando una sola vez. */
@Composable
private fun LaunchedEffectState(
    state: SplashState,
    onAuthenticated: () -> Unit,
    onUnauthenticated: () -> Unit,
) {
    androidx.compose.runtime.LaunchedEffect(state) {
        when (state) {
            SplashState.AUTHENTICATED -> onAuthenticated()
            SplashState.UNAUTHENTICATED -> onUnauthenticated()
            SplashState.LOADING -> Unit
        }
    }
}
