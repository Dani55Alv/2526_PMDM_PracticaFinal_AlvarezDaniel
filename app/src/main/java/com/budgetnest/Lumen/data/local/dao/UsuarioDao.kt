package com.budgetnest.Lumen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    // Busca un usuario por nombre e ID (ideal para sesiones)
    @Query("SELECT * FROM usuario WHERE Nombre_usuario = :nombreUsuario AND ID_usuario = :idUsuario")
    fun getUsuariosById(nombreUsuario: String, idUsuario: Int): Flow<List<UsuarioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarUsuario(entry: UsuarioEntity)

    // Borrado usando el nuevo nombre idUsuario
    @Query("DELETE FROM usuario WHERE Nombre_usuario = :nombreUsuario AND ID_usuario = :id")
    suspend fun deleteUsuario(nombreUsuario: String, id: Int)
}
