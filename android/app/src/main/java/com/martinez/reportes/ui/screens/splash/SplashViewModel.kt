package com.martinez.reportes.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martinez.reportes.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Resultado de comprobar si hay una sesión válida al abrir la app. */
enum class SplashState { LOADING, AUTHENTICATED, UNAUTHENTICATED }

/** Decide la pantalla inicial validando el token guardado contra /api/auth/me. */
class SplashViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SplashState.LOADING)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            if (!authRepository.hasToken()) {
                _state.value = SplashState.UNAUTHENTICATED
                return@launch
            }
            val result = authRepository.fetchProfile()
            if (result.isSuccess) {
                _state.value = SplashState.AUTHENTICATED
            } else {
                // Token inválido o expirado: se descarta y se va a login.
                authRepository.logout()
                _state.value = SplashState.UNAUTHENTICATED
            }
        }
    }
}
