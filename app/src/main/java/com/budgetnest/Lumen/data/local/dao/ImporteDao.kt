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

    // Obtiene los importes de un gráfico
    @Query("SELECT * FROM importe WHERE ID_GRAFICO_FK = :graficoId ORDER BY Fecha DESC")
    fun getImportesByGrafico(graficoId: Int): Flow<List<ImporteEntity>>

    // Busca un importe concreto por su ID
    @Query("SELECT * FROM importe WHERE ID_importe = :id")
    fun getImporteById(id: Int): Flow<ImporteEntity?>


    //Inserta importe
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarImporte(importe: ImporteEntity): Long

    //Elimina importe
    @Delete
    suspend fun eliminarImporte(importe: ImporteEntity)

  // Obtiene el balance actual del usuario
    @Query("""
        SELECT SUM(i.Importe) FROM importe i
        INNER JOIN grafico g ON i.ID_GRAFICO_FK = g.ID_grafico
        WHERE g.ID_usuario_FK = :idUsuario
    """)
    fun getBalanceTotalUsuario(idUsuario: Int): Flow<Double?>


    //Orderna los importes ordeneados por fecha
    @Query("SELECT * FROM importe ORDER BY Fecha DESC")
    fun getAllImportes(): Flow<List<ImporteEntity>>




    //Obtener suma de importes
    @Query("SELECT SUM(Importe) FROM importe")
    fun getSumOfImportes(): Flow<Double?>

    @Query("""
    SELECT importe.* FROM importe 
    INNER JOIN grafico ON importe.ID_GRAFICO_FK = grafico.ID_grafico 
    WHERE grafico.ID_usuario_FK = :usuarioId
""")


    //Obtener importes por usuario id
    fun getImportesPorUsuario(usuarioId: Int): Flow<List<ImporteEntity>>


    // Insertar lista de importes
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarListaImportes(importes: List<ImporteEntity>)

}