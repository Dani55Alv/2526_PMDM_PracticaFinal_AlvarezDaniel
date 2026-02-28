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
    @Query("SELECT * FROM importes WHERE graficoId = :graficoId ORDER BY fechaCreacion DESC")
    fun getImportesByGrafico(graficoId: Int): Flow<List<ImporteEntity>>

    // Busca un importe concreto por su ID
    @Query("SELECT * FROM importes WHERE idImporte = :id")
    fun getImporteById(id: Int): Flow<ImporteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarImporte(importe: ImporteEntity)

    @Delete
    suspend fun eliminarImporte(importe: ImporteEntity)

    /**
     * BALANCE TOTAL DEL USUARIO (Suma todos los gráficos de ese usuario)
     * Usamos el JOIN porque el Importe no conoce al Usuario directamente.
     */
    @Query("""
        SELECT SUM(i.valorImporte) FROM importes i
        INNER JOIN graficos g ON i.graficoId = g.idGrafico
        WHERE g.ID_usuario_FK = :idUsuario
    """)
    fun getBalanceTotalUsuario(idUsuario: Int): Flow<Double?>


    // --- NUEVA FUNCIÓN AÑADIDA ---
    @Query("SELECT * FROM importes ORDER BY fechaCreacion DESC")
    fun getAllImportes(): Flow<List<ImporteEntity>>



    // He añadido esta para que el Repositorio no dé error de "Unresolved reference"
    @Delete
    suspend fun deleteImporte(importe: ImporteEntity)


    @Query("SELECT SUM(valorImporte) FROM importes")
    fun getSumOfImportes(): Flow<Double?>


}