package com.budgetnest.Lumen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ImporteDao {

    // Obtiene los importes de un gráfico (útil para ver el detalle de una tarjeta)
    @Query("SELECT * FROM importe WHERE ID_GRAFICO_FK = :graficoId ORDER BY Fecha DESC")
    fun getImportesByGrafico(graficoId: Int): Flow<List<ImporteEntity>>

    // Busca un importe concreto por su ID
    @Query("SELECT * FROM importe WHERE ID_importe = :id")
    fun getImporteById(id: Int): Flow<ImporteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarImporte(importe: ImporteEntity): Long

    @Delete
    suspend fun eliminarImporte(importe: ImporteEntity)

    /**
     * BALANCE TOTAL DEL USUARIO (Suma todos los gráficos de ese usuario)
     * Usamos el JOIN porque el Importe no conoce al Usuario directamente.
     */
    @Query("""
        SELECT SUM(i.Importe) FROM importe i
        INNER JOIN grafico g ON i.ID_GRAFICO_FK = g.ID_grafico
        WHERE g.ID_usuario_FK = :idUsuario
    """)
    fun getBalanceTotalUsuario(idUsuario: Int): Flow<Double?>


    // --- NUEVA FUNCIÓN AÑADIDA ---
    @Query("SELECT * FROM importe ORDER BY Fecha DESC")
    fun getAllImportes(): Flow<List<ImporteEntity>>



    // He añadido esta para que el Repositorio no dé error de "Unresolved reference"
    @Delete
    suspend fun deleteImporte(importe: ImporteEntity)


    @Query("SELECT SUM(Importe) FROM importe")
    fun getSumOfImportes(): Flow<Double?>

    @Query("""
    SELECT importe.* FROM importe 
    INNER JOIN grafico ON importe.ID_GRAFICO_FK = grafico.ID_grafico 
    WHERE grafico.ID_usuario_FK = :usuarioId
""")
    fun getImportesPorUsuario(usuarioId: Int): Flow<List<ImporteEntity>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarListaImportes(importes: List<ImporteEntity>)

}