package com.budgetnest.Lumen.presentation.viewmodel

/**
 * 🎨 UiState: Representa el estado completo de la pantalla de Login
 *
 * @property username Nombre de usuario ingresado
 * @property password Contraseña ingresada
 * @property isLoading Indica si hay una operación en curso
 * @property errorMessage Mensaje de error (null si no hay error)
 * @property isLoginSuccessful Indica si el login fue exitoso
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccessful: Boolean = false)