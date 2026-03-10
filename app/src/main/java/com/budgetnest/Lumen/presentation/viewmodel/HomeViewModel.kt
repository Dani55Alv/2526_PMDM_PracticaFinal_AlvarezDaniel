package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.usecase.ImporteUseCases
import kotlinx.coroutines.flow.* // Importa MutableStateFlow, StateFlow, SharingStarted, etc.
import kotlinx.coroutines.launch

class HomeViewModel(
    private val useCases: ImporteUseCases,
    private val sessionManager: SessionManager
) : ViewModel() {

    // 1. Estado para el nombre del usuario
    private val _userName = MutableStateFlow("Usuario")
    val userName: StateFlow<String> = _userName.asStateFlow()

    init {
        // 2. Cargamos el nombre al iniciar
        cargarNombreUsuario()
    }

    private fun cargarNombreUsuario() {
        viewModelScope.launch {
            // .firstOrNull() obtiene el valor actual del Flow de DataStore
            val nombre = sessionManager.getUserName().firstOrNull()

            if (!nombre.isNullOrBlank()) {
                _userName.value = nombre
            }
        }
    }

    // HomeViewModel.kt

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clearSession() // Borra a Daniel de la memoria
            onSuccess() // Avisa a la pantalla para que navegue
        }
    }

    // 3. Estado del Balance
    val balanceState: StateFlow<Resource<Double>> = useCases.obtenerBalanceTotal()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )
}

