package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.UsuarioRepository
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.domain.repository.AuthRepository
import com.budgetnest.Lumen.domain.repository.LoginResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(newUsername: String) {
        _uiState.update { it.copy(username = newUsername, errorMessage = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun onLoginClick() {
        val currentUsername = _uiState.value.username
        val currentPassword = _uiState.value.password

        if (currentUsername.isBlank() || currentPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Campos obligatorios") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.login(currentUsername, currentPassword)

            when (result) {
                is LoginResult.Success -> {
                    sessionManager.saveSession(result.username,
                        userId = result.userId
                        )
                    _uiState.update {
                        it.copy(isLoading = false, isLoginSuccessful = true)
                    }
                }
                is LoginResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = "Usuario o contraseña incorrectos")
                    }
                }
            }
        }
    } // 👈 Aquí termina onLoginClick

    // Estas funciones deben estar fuera de onLoginClick, pero dentro de la clase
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
                sessionManager.saveSession(result.username,
                    userId = result.userId )
                _uiState.update { it.copy(isLoading = false, isLoginSuccessful = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error conectando con Google") }
            }
        }
    }

    fun onGoogleLoginError(error: String) {
        _uiState.update { it.copy(errorMessage = error) }
    }




} // 👈 Aquí termina la clase LoginViewModel