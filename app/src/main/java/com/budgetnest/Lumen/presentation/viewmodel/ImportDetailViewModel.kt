package com.budgetnest.Lumen.presentation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ImporteDetailViewModel(
    private val repository: ImporteRepository,
    private val importeId: Int // El ID del gasto que queremos ver
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImporteDetailUiState())
    val uiState: StateFlow<ImporteDetailUiState> = _uiState.asStateFlow()

    init {
        cargarDetalleDelGasto()
    }

    private fun cargarDetalleDelGasto() {
        viewModelScope.launch {
            // Observamos solo este importe específico por su ID
            repository.obtenerImportePorId(importeId).collect { resource ->
                _uiState.value = _uiState.value.copy(importe = resource)
            }
        }
    }

    fun actualizarConcepto(nuevoConcepto: String) {
        val importeActual = (_uiState.value.importe as? Resource.Success)?.data
        importeActual?.let {
            viewModelScope.launch {
                // Actualizamos en Room y la UI se refrescará sola por el Flow
                repository.guardarImporte(it.copy(concepto = nuevoConcepto), it.graficoId)
            }
        }
    }
}

data class ImporteDetailUiState(
    val importe: Resource<Importe> = Resource.Loading
)