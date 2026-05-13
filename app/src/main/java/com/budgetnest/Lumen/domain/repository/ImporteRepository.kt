package com.budgetnest.Lumen.domain.repository // 1. Quitar el ";" al final

import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import kotlinx.coroutines.flow.Flow


interface ImporteRepository {


    fun obtenerTodosLosImportes(): Flow<Resource<List<Importe>>>


    fun obtenerImportePorId(id: Int): Flow<Resource<Importe>>


    suspend fun guardarImporte(importe: Importe): Resource<Unit>

    suspend fun eliminarImporte(importe: Importe): Resource<Unit>


    fun obtenerBalanceTotal(): Flow<Resource<Double>>

    suspend fun sincronizarTodoDesdeNube(usuarioId: Int)


}
