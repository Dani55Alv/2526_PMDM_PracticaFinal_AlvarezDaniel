package com.budgetnest.Lumen.presentation.viewmodel
//Mirar 2.4 check out game store.
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : ViewModel() {
    // 🔒 Estado PRIVADO (mutable) - Solo el ViewModel puede modificarlo
    private val _uiState = MutableStateFlow(LoginUiState())

    // 🔓 Estado PÚBLICO (inmutable) - La UI solo puede leerlo
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()


    /**
    * 📝 Actualiza el username en el estado
    *
    * @param newUsername Nuevo valor del username
    */
    fun onUsernameChange(newUsername: String) {
        _uiState.update { currentState ->
            currentState.copy(
                username = newUsername,
                errorMessage = null  // Limpia el error al escribir
            )
        }
    }

    /**
     * 🔒 Actualiza el password en el estado
     *
     * @param newPassword Nuevo valor del password
     */
    fun onPasswordChange(newPassword: String) {
        _uiState.update { currentState ->
            currentState.copy(
                password = newPassword,
                errorMessage = null
            )
        }
    }
}