package com.budgetnest.Lumen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.budgetnest.Lumen.data.local.entities.GraficoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GraficoDao {

    // Obtiene todos los gráficos que pertenecen a un usuario específico

        @Query("SELECT * FROM grafico WHERE ID_usuario_FK = :idUsuario LIMIT 1")
        suspend fun getGraficoUnicoPorUsuario(idUsuario: Int): GraficoEntity?

        // Cambia el retorno de insertarGrafico a Long para obtener el ID generado
        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun insertarGrafico(grafico: GraficoEntity): Long




    // Borra un gráfico (recuerda que por el CASCADE, se borrarán todos sus importes)
    @Delete
    suspend fun eliminarGrafico(grafico: GraficoEntity)
}