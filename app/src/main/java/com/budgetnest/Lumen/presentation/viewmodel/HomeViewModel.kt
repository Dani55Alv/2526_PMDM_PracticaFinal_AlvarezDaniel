package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.model.TransactionCategory
import com.budgetnest.Lumen.domain.usecase.ImporteUseCases
import kotlinx.coroutines.flow.* // Importa MutableStateFlow, StateFlow, SharingStarted, etc.
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//Para la creacion de un nuevo importe
data class DialogState(
    val isShowing: Boolean = false,
    val categoria: TransactionCategory? = null,
    val monto: String = ""
)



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

    fun crearGastoRapido(categoria: TransactionCategory, monto: Double) {
        viewModelScope.launch {
            val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            // Usamos el nombre de la categoría para el concepto automáticamente
            val nuevoImporte = Importe(
                valorImporte = -monto,
                concepto = "Gasto en ${categoria.name.lowercase()}",
                fechaCreacion = hoy,
                categoria = categoria, //  Es dinámico
                graficoId = 0
            )

            useCases.guardarImporte(nuevoImporte)
        }
    }

    //El estado del dialgo para crear importes
    private val _dialogState = MutableStateFlow(DialogState())
    val dialogState: StateFlow<DialogState> = _dialogState.asStateFlow()

    fun abrirDialogo(categoria: TransactionCategory) {
        _dialogState.value = DialogState(isShowing = true, categoria = categoria)
    }

    fun cerrarDialogo() {
        _dialogState.value = DialogState(isShowing = false)
    }

    fun onMontoChanged(nuevoMonto: String) {
        _dialogState.value = _dialogState.value.copy(monto = nuevoMonto)
    }

    fun confirmarGasto() {
        val estadoActual = _dialogState.value
        val valor = estadoActual.monto.toDoubleOrNull() ?: 0.0

        // Verificamos que el valor sea válido y que tengamos la categoría
        if (valor > 0 && estadoActual.categoria != null) {
            // ✅ CORRECCIÓN: Llamamos a crearGastoRapido y le pasamos el objeto Enum
            crearGastoRapido(estadoActual.categoria, valor)
            cerrarDialogo()

            // Opcional: Limpiar el monto para la próxima vez
            _dialogState.value = _dialogState.value.copy(monto = "")
        }
    }
    // --- LÓGICA PARA INGRESOS ---
    data class IngresoDialogState(
        val isShowing: Boolean = false,
        val monto: String = "",
        val concepto: String = ""
    )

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
        val estadoActual = _ingresoDialogState.value
        val valor = estadoActual.monto.toDoubleOrNull() ?: 0.0
        val concepto = if (estadoActual.concepto.isNotBlank()) estadoActual.concepto else "Ingreso extra"

        if (valor > 0) {
            viewModelScope.launch {
                val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

                val nuevoIngreso = Importe(
                    valorImporte = valor, // 👈 POSITIVO
                    concepto = concepto,
                    fechaCreacion = hoy,
                    categoria = TransactionCategory.OTROS, // Le asignamos la categoría OTROS
                    graficoId = 0
                )

                useCases.guardarImporte(nuevoIngreso)
                cerrarDialogoIngreso()
                // Limpiamos los campos
                _ingresoDialogState.value = IngresoDialogState()
            }
        }
    }
}



