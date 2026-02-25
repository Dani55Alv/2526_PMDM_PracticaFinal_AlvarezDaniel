package com.budgetnest.Lumen.data.repository

import com.budgetnest.Lumen.data.local.MockDataSource
import com.budgetnest.Lumen.domain.model.AppError
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.model.TransactionCategory
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Implementación MOCK del repositorio de Importes para Lumen
 * * PROPÓSITO:
 * - Probar la UI con datos simulados antes de terminar Room.
 * - Simular retardos de red para ver los indicadores de carga (Loading).
 */
class MockImporteRepositoryImpl : ImporteRepository {
    private val dataSource = MockDataSource

    /**
     * Simula un pequeño retraso para que el usuario vea el estado de carga
     */
    private suspend fun simularRetrasoRed() {
        delay(800)
    }

    override fun obtenerTodosLosImportes(): Flow<Resource<List<Importe>>> = flow {
        try {
            emit(Resource.Loading)
            simularRetrasoRed()
            // Usamos la lista de importes que definimos en tu MockDataSource
            emit(Resource.Success(dataSource.importes))
        } catch (e: Exception) {
            emit(Resource.Error(AppError.Unknown(e.message ?: "Error desconocido")))
        }
    }

    override fun obtenerImportePorId(id: Int): Flow<Resource<Importe>> = flow {
        try {
            emit(Resource.Loading)
            simularRetrasoRed()
            val importe = dataSource.importes.find { it.id == id }
            if (importe != null) {
                emit(Resource.Success(importe))
            } else {
                emit(Resource.Error(AppError.NotFound))
            }
        } catch (e: Exception) {
            emit(Resource.Error(AppError.Unknown(e.message ?: "Error al buscar importe")))
        }
    }

    override suspend fun guardarImporte(importe: Importe): Resource<Unit> {
        return try {
            simularRetrasoRed()
            // Aquí en un mock no guardamos realmente, solo simulamos éxito
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(AppError.Unknown(e.message ?: "Error al guardar"))
        }
    }

    override suspend fun eliminarImporte(importe: Importe): Resource<Unit> {
        return try {
            simularRetrasoRed()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(AppError.Unknown(e.message ?: "Error al eliminar"))
        }
    }

    override fun obtenerBalanceTotal(): Flow<Resource<Double>> = flow {
        try {
            emit(Resource.Loading)
            simularRetrasoRed()
            // Enviamos el balance que ya calculamos en el MockDataSource
            emit(Resource.Success(dataSource.balanceSimulado))
        } catch (e: Exception) {
            emit(Resource.Error(AppError.Unknown(e.message ?: "Error al calcular balance")))
        }
    }
}