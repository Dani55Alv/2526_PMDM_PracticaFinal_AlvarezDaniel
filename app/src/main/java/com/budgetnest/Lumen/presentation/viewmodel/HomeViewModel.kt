package com.budgetnest.Lumen.presentation.viewmodel

import androidx.compose.animation.core.copy
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.model.TransactionCategory
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import com.budgetnest.Lumen.domain.usecase.ImporteUseCases
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class IngresoDialogState(
    val isShowing: Boolean = false,
    val monto: String = "",
    val concepto: String = ""
)

data class GastoDialogState(
    val isShowing: Boolean = false,
    val monto: String = "",
    val concepto: String = ""
)

data class ResumenMensual(
    val mes: String = "",
    val ingresos: Double = 0.0,
    val gastos: Double = 0.0,
    val ahorro: Double = 0.0
)

data class BorrarDialogState(
    val isShowing: Boolean = false,
    val movimientos: List<Importe> = emptyList()
)


class HomeViewModel(
    private val useCases: ImporteUseCases,
    private val sessionManager: SessionManager,
    private val importeRepository: ImporteRepository,
) : ViewModel() {

    // En el init aqui sirve para cargar los datos de la nube
    init {
        viewModelScope.launch {
            sessionManager.getUserId().collect { id ->
                if (id != null && id != 0) {
                    println("DEBUG_LUMEN: ViewModel detectó usuario $id. Lanzando descarga...")

                    importeRepository.sincronizarTodoDesdeNube(id)

                } else {
                    println("DEBUG_LUMEN: Esperando ID real del SessionManager...")
                }
            }
        }
    }
    val userName: StateFlow<String> = sessionManager.getUserName()
        .map { nombre -> if (nombre.isNullOrBlank()) "Usuario" else nombre }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "Cargando..."
        )


    private val _borrarDialogState = MutableStateFlow(BorrarDialogState())
    val borrarDialogState: StateFlow<BorrarDialogState> = _borrarDialogState.asStateFlow()

    fun abrirDialogoBorrar() {
        viewModelScope.launch {
            _borrarDialogState.value = _borrarDialogState.value.copy(isShowing = true)

            val resource = useCases.obtenerMovimientos().first()

            if (resource is Resource.Success) {
                _borrarDialogState.value = _borrarDialogState.value.copy(
                    movimientos = resource.data.sortedByDescending { it.fechaCreacion }.take(10) // Los últimos 10 importes
                )
            }
        }
    }

    fun cerrarDialogoBorrar() {
        _borrarDialogState.value = _borrarDialogState.value.copy(isShowing = false)
    }

    fun eliminarMovimiento(importe: Importe) {
        viewModelScope.launch {
            useCases.eliminarImporte(importe)
            cerrarDialogoBorrar()
        }
    }
    val balanceState: StateFlow<Resource<Double>> = useCases.obtenerBalanceTotal()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )

    val resumenMensual: StateFlow<ResumenMensual> = useCases.obtenerMovimientos()
        .map { resource ->
            if (resource is Resource.Success) calcularResumenMensual(resource.data)
            else ResumenMensual()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ResumenMensual()
        )

    private fun calcularResumenMensual(movimientos: List<Importe>): ResumenMensual {
        val ahora = Calendar.getInstance()
        val mesActual = ahora.get(Calendar.MONTH) + 1
        val anioActual = ahora.get(Calendar.YEAR)

        val movimientosMes = movimientos.filter { importe ->
            try {
                val partes = importe.fechaCreacion.split("-")
                partes.size == 3 &&
                        partes[0].toInt() == anioActual &&
                        partes[1].toInt() == mesActual
            } catch (e: Exception) { false }
        }

        val ingresos = movimientosMes.filter { it.valorImporte > 0 }.sumOf { it.valorImporte }
        val gastos = movimientosMes.filter { it.valorImporte < 0 }.sumOf { it.valorImporte }
        val ahorro = ingresos + gastos

        val nombreMes = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            .format(ahora.time)
            .replaceFirstChar { it.uppercase() }

        return ResumenMensual(
            mes = nombreMes,
            ingresos = ingresos,
            gastos = Math.abs(gastos),
            ahorro = ahorro
        )
    }

    private val _ingresoDialogState = MutableStateFlow(IngresoDialogState())
    val ingresoDialogState: StateFlow<IngresoDialogState> = _ingresoDialogState.asStateFlow()

    fun abrirDialogoIngreso() { _ingresoDialogState.value = IngresoDialogState(isShowing = true) }
    fun cerrarDialogoIngreso() { _ingresoDialogState.value = IngresoDialogState(isShowing = false) }
    fun onMontoIngresoChanged(v: String) { _ingresoDialogState.value = _ingresoDialogState.value.copy(monto = v) }
    fun onConceptoIngresoChanged(v: String) { _ingresoDialogState.value = _ingresoDialogState.value.copy(concepto = v) }

    fun confirmarIngreso() {
        val estado = _ingresoDialogState.value
        val valor = estado.monto.toDoubleOrNull() ?: 0.0
        val concepto = if (estado.concepto.isNotBlank()) estado.concepto else "Ingreso extra"
        if (valor > 0) {
            viewModelScope.launch {
                val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                useCases.guardarImporte(Importe(valorImporte = valor, concepto = concepto, fechaCreacion = hoy, categoria = TransactionCategory.OTROS, graficoId = 0))
                _ingresoDialogState.value = IngresoDialogState()
            }
        }
    }

    private val _gastoDialogState = MutableStateFlow(GastoDialogState())
    val gastoDialogState: StateFlow<GastoDialogState> = _gastoDialogState.asStateFlow()

    fun abrirDialogoGasto() { _gastoDialogState.value = GastoDialogState(isShowing = true) }
    fun cerrarDialogoGasto() { _gastoDialogState.value = GastoDialogState(isShowing = false) }
    fun onMontoGastoChanged(v: String) { _gastoDialogState.value = _gastoDialogState.value.copy(monto = v) }
    fun onConceptoGastoChanged(v: String) { _gastoDialogState.value = _gastoDialogState.value.copy(concepto = v) }

    fun confirmarGasto() {
        val estado = _gastoDialogState.value
        val valor = estado.monto.toDoubleOrNull() ?: 0.0
        val concepto = if (estado.concepto.isNotBlank()) estado.concepto else "Gasto"
        if (valor > 0) {
            viewModelScope.launch {
                val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                useCases.guardarImporte(Importe(valorImporte = -valor, concepto = concepto, fechaCreacion = hoy, categoria = TransactionCategory.OTROS, graficoId = 0))
                _gastoDialogState.value = GastoDialogState()
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clearSession()
            onSuccess()
        }
    }
}