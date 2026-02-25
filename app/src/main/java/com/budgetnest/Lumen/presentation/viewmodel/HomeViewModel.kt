package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val repository: ImporteRepository // Recibe el repositorio
) : ViewModel() {

    // ✅ Aquí insertamos la lógica del balance actual
    val balanceState: StateFlow<Resource<Double>> = repository.obtenerBalanceTotal()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )
}