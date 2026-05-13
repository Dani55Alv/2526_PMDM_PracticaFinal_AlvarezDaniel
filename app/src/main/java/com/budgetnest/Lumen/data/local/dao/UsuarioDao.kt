package com.budgetnest.Lumen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    // Busca un usuario por nombre e ID (ideal para sesiones)
    @Query("SELECT * FROM usuario WHERE Nombre_usuario = :nombreUsuario AND ID_usuario = :idUsuario")
    fun getUsuariosById(nombreUsuario: String, idUsuario: Int): Flow<List<UsuarioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarUsuario(usuario: UsuarioEntity): Long




    // Borrado usando el nuevo nombre y el idUsuario
    @Query("DELETE FROM usuario WHERE Nombre_usuario = :nombreUsuario AND ID_usuario = :id")
    suspend fun deleteUsuario(nombreUsuario: String, id: Int)

    // Borrado usando el nuevo nombre idUsuario
    @Query("DELETE FROM usuario WHERE ID_usuario = :id")
    suspend fun deleteUsuarioById(id: Int)


    @Query("SELECT * FROM usuario WHERE Nombre_usuario = :username COLLATE NOCASE AND Password = :password LIMIT 1")
    suspend fun login(username: String, password: String): UsuarioEntity?


    // Busca un usuario por su email para el registro de google
    @Query("SELECT * FROM usuario WHERE Correo = :email LIMIT 1")
    suspend fun obtenerUsuarioPorEmail(email: String): UsuarioEntity?

    // obtener todos los usuarios
    @Query("SELECT * FROM usuario")
    fun getAllUsuarios(): Flow<List<UsuarioEntity>>

    // Busca un usuario por su nombre
    @Query("SELECT * FROM usuario WHERE Nombre_usuario = :nombreUsuario LIMIT 1")
    fun getUsuarioByNombre(nombreUsuario: String): Flow<UsuarioEntity?>

    // Borra un usuario por su nombre
    @Query("DELETE FROM usuario WHERE Nombre_usuario = :nombreUsuario")
    suspend fun eliminarUsuarioPorNombre(nombreUsuario: String)
}
