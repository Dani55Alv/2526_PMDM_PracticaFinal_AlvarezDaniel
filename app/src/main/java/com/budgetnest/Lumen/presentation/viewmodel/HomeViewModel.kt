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

    // ✅ REACTIVO: Ya no usamos init ni variables privadas.
    // Este Flow "escucha" al SessionManager constantemente.
    // Si haces login con otro usuario, el nombre cambia AQUÍ al instante.
    val userName: StateFlow<String> = sessionManager.getUserName()
        .map { nombre ->
            if (nombre.isNullOrBlank()) "Usuario" else nombre
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "Cargando..."
        )

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clearSession()
            // Al limpiar la sesión, el Flow de arriba emitirá "Usuario" solo
            onSuccess()
        }
    }

    // Tu balance ya era reactivo (stateIn), así que está perfecto
    val balanceState: StateFlow<Resource<Double>> = useCases.obtenerBalanceTotal()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )
}