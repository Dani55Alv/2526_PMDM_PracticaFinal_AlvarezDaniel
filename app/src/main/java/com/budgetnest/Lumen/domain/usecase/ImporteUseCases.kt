package com.budgetnest.Lumen.domain.usecase

import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import kotlinx.coroutines.flow.Flow

class ImporteUseCases(
    private val repository: ImporteRepository
) {
    /**
     * Caso de uso para obtener el balance sumado de todos los movimientos
     */
    fun obtenerBalanceTotal(): Flow<Resource<Double>> {
        return repository.obtenerBalanceTotal()
    }

    /**
     * Caso de uso para listar todas las transacciones
     */
    fun obtenerMovimientos(): Flow<Resource<List<Importe>>> {
        return repository.obtenerTodosLosImportes()
    }

    /**
     * Caso de uso para borrar un registro
     */
    suspend fun borrarMovimiento(importe: Importe): Resource<Unit> {
        return repository.eliminarImporte(importe)
    }

    /**
     * Caso de uso para agregar un registro
     */
    suspend fun guardarImporte(importe: Importe) { // Recuerda usar Importe (Dominio)
        // ✅ Cambiamos insertImporte por guardarImporte
        repository.guardarImporte(importe)
    }

}