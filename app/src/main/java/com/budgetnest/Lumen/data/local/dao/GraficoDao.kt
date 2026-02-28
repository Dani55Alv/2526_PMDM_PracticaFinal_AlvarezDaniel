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
    @Query("SELECT * FROM grafico WHERE ID_usuario_FK = :idUsuario ORDER BY Fecha_de_creacion DESC")
    fun getGraficosPorUsuario(idUsuario: Int): Flow<List<GraficoEntity>>

    // Busca un gráfico concreto por su ID
    @Query("SELECT * FROM grafico WHERE ID_grafico = :idGrafico")
    fun getGraficoById(idGrafico: Int): Flow<GraficoEntity?>

    // Inserta un nuevo gráfico (ej: "Gastos de Enero") o lo actualiza si ya existe
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGrafico(grafico: GraficoEntity)

    // Borra un gráfico (recuerda que por el CASCADE, se borrarán todos sus importes)
    @Delete
    suspend fun eliminarGrafico(grafico: GraficoEntity)
}