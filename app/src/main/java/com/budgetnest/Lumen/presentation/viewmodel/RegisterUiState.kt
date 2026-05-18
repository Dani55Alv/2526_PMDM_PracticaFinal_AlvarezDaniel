package com.budgetnest.Lumen.presentation.viewmodel

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRegisterSuccessful: Boolean = false,
    val acceptedPrivacyPolicy: Boolean = false,
    val showPrivacyDialog: Boolean = false
)