package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.repository.AuthRepositoryImpl
import com.budgetnest.Lumen.domain.repository.AuthRepository
import com.budgetnest.Lumen.domain.repository.LoginResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.content.Context
import com.budgetnest.Lumen.data.local.SessionManagerImpl
import com.budgetnest.Lumen.data.local.SessionManager


// El UiState esta abajo de este fichero, se llama "LoginUiState"


class LoginViewModel(
    context: Context,
    private val authRepository: AuthRepository = AuthRepositoryImpl(),
            private val sessionManager: SessionManager = SessionManagerImpl(context)
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(newUsername: String) {
        _uiState.update { it.copy(username = newUsername, errorMessage = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    /**
     * Lógica de login integrada con el Repositorio real
     */
    fun onLoginClick() {
        val currentUsername = _uiState.value.username
        val currentPassword = _uiState.value.password

        // 1. Validaciones básicas de UI
        if (currentUsername.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Username cannot be empty") }
            return
        }
        if (currentPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Password cannot be empty") }
            return
        }

        // 2. Proceso asíncrono con el Repositorio
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Llamamos al repositorio (que ya tiene el delay de 1.5s configurado)
            val result = authRepository.login(currentUsername, currentPassword)

            // 3. Manejamos el resultado usando con when
            when (result) {
                is LoginResult.Success -> {

                    // 💾 Guardar sesión en DataStore
                    sessionManager.saveSession(result.username)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccessful = true,
                            errorMessage = null
                        )
                    }
                }
                is LoginResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccessful = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetLoginSuccess() {
        _uiState.update { it.copy(isLoginSuccessful = false) }
    }
    fun onGoogleLoginSuccess(email: String, name: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.loginWithGoogle(email, name)

            if (result is LoginResult.Success) {
                // 💾 Guardamos su email como usuario activo en la sesión
                sessionManager.saveSession(result.username)
                _uiState.update { it.copy(isLoading = false, isLoginSuccessful = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error conectando con Google") }
            }
        }
    }

    fun onGoogleLoginError(error: String) {
        _uiState.update { it.copy(errorMessage = error) }
    }
}