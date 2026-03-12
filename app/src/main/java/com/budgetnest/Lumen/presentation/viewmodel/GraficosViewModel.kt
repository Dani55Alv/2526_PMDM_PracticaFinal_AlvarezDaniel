package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.usecase.ImporteUseCases
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class GraficosViewModel(
    private val useCases: ImporteUseCases
) : ViewModel() {

    // 🚀 MUCHO MÁS LIMPIO:
    // Pasamos el Resource con la lista de 'Importe' original.
    // Así la UI tiene acceso al valor, a la fecha y al concepto para pintar la lista.
    val importesState: StateFlow<Resource<List<Importe>>> = useCases.obtenerMovimientos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )
}