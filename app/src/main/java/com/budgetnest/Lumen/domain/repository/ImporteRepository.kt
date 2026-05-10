package com.budgetnest.Lumen.domain.repository // 1. Quitar el ";" al final

import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz que define el contrato de datos para la aplicación Lumen.
 */
interface ImporteRepository {

    /**
     * Obtiene el flujo de todos los registros de importes.
     */
    // 2. CORRECCIÓN: "TodosLos Importes" tenía un espacio en medio. Debe ser todo junto.
    fun obtenerTodosLosImportes(): Flow<Resource<List<Importe>>>

    /**
     * Busca un importe específico por su identificador único.
     */
    fun obtenerImportePorId(id: Int): Flow<Resource<Importe>>

    /**
     * Guarda un nuevo importe o actualiza uno existente (UPSERT).
     */
    suspend fun guardarImporte(importe: Importe): Resource<Unit>
    /**
     * Elimina un registro de importe de la base de datos.
     */
    suspend fun eliminarImporte(importe: Importe): Resource<Unit>

    /**
     * Calcula y emite el balance total actual (Ingresos - Gastos).
     */
    fun obtenerBalanceTotal(): Flow<Resource<Double>>

    suspend fun sincronizarTodoDesdeNube(usuarioId: Int)


}
