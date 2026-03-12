package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.dao.UsuarioDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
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
    // Leemos el tema directamente del SessionManager
    val themeMode: StateFlow<Int> = sessionManager.getThemeMode()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), 0)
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
    fun cambiarTema(modo: Int) {
        viewModelScope.launch {
            sessionManager.saveThemeMode(modo)
        }
    }
    // Función para cerrar sesión (solo limpia el DataStore)
    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clearSession()
            onSuccess()
        }
    }

    //funcion para borrar usuario de la BBDD
    fun borrarCuenta(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val username = _uiState.value.nombre
            if (username.isNotBlank()) {
                // 1. Destruimos sus datos en SQLite
                usuarioDao.eliminarUsuarioPorNombre(username)
                // 2. Cerramos su sesión en DataStore
                sessionManager.clearSession()
                // 3. Avisamos a la UI para que lo mande a la pantalla de Login
                onSuccess()
            }
        }
    }
}