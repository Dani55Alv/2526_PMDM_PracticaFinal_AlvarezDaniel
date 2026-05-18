package com.budgetnest.Lumen.domain.usecase

import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import kotlinx.coroutines.flow.Flow

class ImporteUseCases(
    private val repository: ImporteRepository
) {

    fun obtenerBalanceTotal(): Flow<Resource<Double>> {
        return repository.obtenerBalanceTotal()
    }


    fun obtenerMovimientos(): Flow<Resource<List<Importe>>> {
        return repository.obtenerTodosLosImportes()
    }


    suspend fun eliminarImporte(importe: Importe): Resource<Unit> {
        return repository.eliminarImporte(importe)
    }


    suspend fun guardarImporte(importe: Importe) {
        repository.guardarImporte(importe)
    }

}