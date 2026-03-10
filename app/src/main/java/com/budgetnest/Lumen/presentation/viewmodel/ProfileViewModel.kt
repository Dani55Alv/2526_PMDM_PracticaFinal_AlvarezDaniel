package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.dao.UsuarioDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// El estado visual de la pantalla
data class ProfileUiState(
    val nombre: String = "",
    val correo: String = "",
    val isLoading: Boolean = true
)

class ProfileViewModel(
    private val sessionManager: SessionManager,
    private val usuarioDao: UsuarioDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        cargarDatosDeUsuario()
    }

    private fun cargarDatosDeUsuario() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // 1. Obtenemos el nombre del usuario logueado desde tu DataStore (SessionManager)
            sessionManager.getUserName().collectLatest { usernameGuardado ->
                if (usernameGuardado != null) {

                    // 2. Buscamos todos sus datos reales en SQLite (Room)
                    usuarioDao.getUsuarioByNombre(usernameGuardado).collectLatest { usuarioReal ->
                        if (usuarioReal != null) {
                            // 3. ¡Bingo! Actualizamos la pantalla con los datos de verdad
                            _uiState.value = ProfileUiState(
                                nombre = usuarioReal.nombreUsuario,
                                correo = usuarioReal.email, // Aquí cogemos el correo real de la BD
                                isLoading = false
                            )
                        } else {
                            // Por si acaso la BD no lo encuentra
                            _uiState.value = ProfileUiState(
                                nombre = usernameGuardado,
                                correo = "Correo no disponible",
                                isLoading = false
                            )
                        }
                    }
                } else {
                    _uiState.value = ProfileUiState(isLoading = false)
                }
            }
        }
    }
}