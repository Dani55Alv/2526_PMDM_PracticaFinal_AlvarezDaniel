package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.dao.UsuarioDao
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.AuthRepository
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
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
    private val usuarioDao: UsuarioDao,
    private val authRepository: AuthRepository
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
            // 1. Obtenemos el ID real del usuario desde la sesión
            val userId = sessionManager.getUserId().firstOrNull() ?: 0

            if (userId != 0) {
                println("DEBUG_LUMEN: ☢️ Iniciando borrado nuclear para ID: $userId")

                // 2. Llamamos directamente al Repositorio (Saltándonos el Use Case)
                val resultado = authRepository.eliminarCuentaCompleta(userId)

                when (resultado) {
                    is Resource.Success -> {
                        // 3. Si la nube y Room ya están limpios, cerramos sesión local
                        sessionManager.clearSession()
                        println("DEBUG_LUMEN: 💥 Borrado total éxito. Redirigiendo...")
                        onSuccess()
                    }
                    is Resource.Error -> {
                        // Si algo falla (ej. no hay internet), avisamos
                        println("DEBUG_LUMEN: ❌ Error al borrar: ${resultado.error}")                    }
                    is Resource.Loading -> {
                        // Aquí podrías activar un estado de "Cargando..." si quisieras
                    }
                }
            } else {
                println("DEBUG_LUMEN: ⚠️ No se pudo obtener el ID del usuario")
            }
        }
    }
}