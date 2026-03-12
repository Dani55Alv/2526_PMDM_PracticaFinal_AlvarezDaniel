package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.usecase.ImporteUseCases
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class GraficosViewModel(
    private val useCases: ImporteUseCases
) : ViewModel() {

    // Usamos Any temporalmente para romper el bloqueo de compilación de Vico
    // y forzamos el tipo en la UI. Esto eliminará todos tus errores de "Inference".
    val importesState: StateFlow<Resource<List<Any>>> = useCases.obtenerMovimientos()
        .map { resource ->
            when (resource) {
                is Resource.Success -> {
                    val entries = resource.data.map { importe ->
                        // CAMBIO 1: Guardamos la fecha (String) y el importe real (Double)
                        // ⚠️ ATENCIÓN: Verifica que la propiedad se llame 'fecha' en tu clase Importe.
                        // Si se llama 'date', 'dia', o 'fechaCreacion', cámbialo aquí.
                        Pair(importe.fechaCreacion.toString(), importe.valorImporte.toDouble())
                    }
                    Resource.Success(entries)
                }
                is Resource.Error -> Resource.Error(resource.error) as Resource<List<Any>>
                is Resource.Loading -> Resource.Loading as Resource<List<Any>>
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )
}