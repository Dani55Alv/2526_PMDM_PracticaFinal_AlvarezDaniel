package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.model.TransactionCategory
import com.budgetnest.Lumen.domain.usecase.ImporteUseCases
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Estado del diálogo de INGRESO
data class IngresoDialogState(
    val isShowing: Boolean = false,
    val monto: String = "",
    val concepto: String = ""
)

// Estado del diálogo de GASTO (nuevo, genérico con concepto)
data class GastoDialogState(
    val isShowing: Boolean = false,
    val monto: String = "",
    val concepto: String = ""
)

class HomeViewModel(
    private val useCases: ImporteUseCases,
    private val sessionManager: SessionManager
) : ViewModel() {

    // Nombre del usuario desde sesión
    val userName: StateFlow<String> = sessionManager.getUserName()
        .map { nombre -> if (nombre.isNullOrBlank()) "Usuario" else nombre }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "Cargando..."
        )

    // Balance total reactivo
    val balanceState: StateFlow<Resource<Double>> = useCases.obtenerBalanceTotal()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )

    // --- DIÁLOGO INGRESO ---
    private val _ingresoDialogState = MutableStateFlow(IngresoDialogState())
    val ingresoDialogState: StateFlow<IngresoDialogState> = _ingresoDialogState.asStateFlow()

    fun abrirDialogoIngreso() {
        _ingresoDialogState.value = IngresoDialogState(isShowing = true)
    }

    fun cerrarDialogoIngreso() {
        _ingresoDialogState.value = IngresoDialogState(isShowing = false)
    }

    fun onMontoIngresoChanged(nuevoMonto: String) {
        _ingresoDialogState.value = _ingresoDialogState.value.copy(monto = nuevoMonto)
    }

    fun onConceptoIngresoChanged(nuevoConcepto: String) {
        _ingresoDialogState.value = _ingresoDialogState.value.copy(concepto = nuevoConcepto)
    }

    fun confirmarIngreso() {
        val estado = _ingresoDialogState.value
        val valor = estado.monto.toDoubleOrNull() ?: 0.0
        val concepto = if (estado.concepto.isNotBlank()) estado.concepto else "Ingreso extra"

        if (valor > 0) {
            viewModelScope.launch {
                val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                useCases.guardarImporte(
                    Importe(
                        valorImporte = valor,
                        concepto = concepto,
                        fechaCreacion = hoy,
                        categoria = TransactionCategory.OTROS,
                        graficoId = 0
                    )
                )
                _ingresoDialogState.value = IngresoDialogState()
            }
        }
    }

    // --- DIÁLOGO GASTO (nuevo, genérico) ---
    private val _gastoDialogState = MutableStateFlow(GastoDialogState())
    val gastoDialogState: StateFlow<GastoDialogState> = _gastoDialogState.asStateFlow()

    fun abrirDialogoGasto() {
        _gastoDialogState.value = GastoDialogState(isShowing = true)
    }

    fun cerrarDialogoGasto() {
        _gastoDialogState.value = GastoDialogState(isShowing = false)
    }

    fun onMontoGastoChanged(nuevoMonto: String) {
        _gastoDialogState.value = _gastoDialogState.value.copy(monto = nuevoMonto)
    }

    fun onConceptoGastoChanged(nuevoConcepto: String) {
        _gastoDialogState.value = _gastoDialogState.value.copy(concepto = nuevoConcepto)
    }

    fun confirmarGasto() {
        val estado = _gastoDialogState.value
        val valor = estado.monto.toDoubleOrNull() ?: 0.0
        val concepto = if (estado.concepto.isNotBlank()) estado.concepto else "Gasto"

        if (valor > 0) {
            viewModelScope.launch {
                val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                useCases.guardarImporte(
                    Importe(
                        valorImporte = -valor, // Negativo = gasto
                        concepto = concepto,
                        fechaCreacion = hoy,
                        categoria = TransactionCategory.OTROS,
                        graficoId = 0
                    )
                )
                _gastoDialogState.value = GastoDialogState()
            }
        }
    }

    // Logout
    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clearSession()
            onSuccess()
        }
    }
}