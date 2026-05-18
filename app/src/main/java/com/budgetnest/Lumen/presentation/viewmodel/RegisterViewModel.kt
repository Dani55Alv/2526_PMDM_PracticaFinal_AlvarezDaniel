package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.domain.repository.AuthRepository
import com.budgetnest.Lumen.domain.repository.RegisterResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel para gestionar el estado y la lógica de la pantalla de Registro
 */
class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(newUsername: String) {
        _uiState.update { it.copy(username = newUsername, errorMessage = null) }
    }

    fun onEmailChange(newEmail: String) {
        _uiState.update { it.copy(email = newEmail, errorMessage = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun onConfirmPasswordChange(newConfirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = newConfirmPassword, errorMessage = null) }
    }

    // --- Política de privacidad ---

    /** Actualiza el estado del checkbox de aceptación */
    fun onPrivacyPolicyChecked(accepted: Boolean) {
        _uiState.update { it.copy(acceptedPrivacyPolicy = accepted, errorMessage = null) }
    }

    /** Abre el diálogo con el contenido de la política */
    fun onShowPrivacyDialog() {
        _uiState.update { it.copy(showPrivacyDialog = true) }
    }

    /** Cierra el diálogo sin aceptar */
    fun onDismissPrivacyDialog() {
        _uiState.update { it.copy(showPrivacyDialog = false) }
    }

    /** Cierra el diálogo y marca el checkbox como aceptado automáticamente */
    fun onAcceptPrivacyPolicy() {
        _uiState.update { it.copy(acceptedPrivacyPolicy = true, showPrivacyDialog = false) }
    }

    /**
     * Ejecuta el proceso de registro con validaciones
     */
    fun onRegisterClick() {
        val state = _uiState.value

        // Validación: Username
        if (state.username.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Username cannot be empty") }
            return
        }
        if (state.username.length < 3) {
            _uiState.update { it.copy(errorMessage = "Username must be at least 3 characters") }
            return
        }

        // Validación: Email
        if (state.email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email cannot be empty") }
            return
        }
        if (!state.email.contains("@") || !state.email.contains(".")) {
            _uiState.update { it.copy(errorMessage = "Invalid email format") }
            return
        }

        // Validación: Password
        if (state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Password cannot be empty") }
            return
        }
        if (state.password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters") }
            return
        }

        // Validación: Confirm Password
        if (state.password != state.confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match") }
            return
        }

        // Validación: Política de privacidad — el usuario debe haberla aceptado explícitamente
        if (!state.acceptedPrivacyPolicy) {
            _uiState.update { it.copy(errorMessage = "Debes aceptar la política de privacidad para continuar") }
            return
        }

        // Proceso de registro
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.register(
                username = state.username,
                email = state.email,
                password = state.password
            )

            when (result) {
                is RegisterResult.Success -> {
                    // Guardar sesión automáticamente tras registro
                    sessionManager.saveSession(result.username, userId = result.userId)
                    println("DEBUG_LUMEN: ViewModel guardando sesión para ${result.username} con ID: ${result.userId}")
                    _uiState.update {
                        it.copy(isLoading = false, isRegisterSuccessful = true)
                    }
                }

                is RegisterResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetRegisterSuccess() {
        _uiState.update { it.copy(isRegisterSuccessful = false) }
    }

    fun registrarNuevoUsuario(nombre: String, correo: String, pass: String) {
        viewModelScope.launch {
            // 1. Llamamos a la función correcta: .register(...)
            val resultado = authRepository.register(nombre, correo, pass)

            if (resultado is RegisterResult.Success) {
                // 2. Guardamos la sesión para que el usuario no tenga que loguearse luego
                sessionManager.saveSession(nombre, resultado.userId)

            } else if (resultado is RegisterResult.Error) {
                // Manejar el error si hace falta
            }
        }
    }
}