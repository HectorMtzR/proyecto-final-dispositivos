package com.martinez.reportes.ui.screens.register

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.martinez.reportes.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la pantalla de registro. */
data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val registerSuccess: Boolean = false,
)

/** Lógica del registro de un nuevo usuario. */
class RegisterViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null, error = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, error = null) }
    }

    fun register() {
        if (!validate()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val state = _uiState.value
            val result = authRepository.register(
                email = state.email.trim(),
                password = state.password,
                name = state.name.trim(),
            )

            result
                .onSuccess { _uiState.update { it.copy(isLoading = false, registerSuccess = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    private fun validate(): Boolean {
        val state = _uiState.value
        val nameError = if (state.name.isBlank()) "El nombre es obligatorio" else null
        val emailError = when {
            state.email.isBlank() -> "El correo es obligatorio"
            !Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches() ->
                "El formato del correo no es válido"
            else -> null
        }
        val passwordError = when {
            state.password.isBlank() -> "La contraseña es obligatoria"
            state.password.length < 6 -> "Mínimo 6 caracteres"
            else -> null
        }
        _uiState.update {
            it.copy(nameError = nameError, emailError = emailError, passwordError = passwordError)
        }
        return nameError == null && emailError == null && passwordError == null
    }
}
