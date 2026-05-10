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
    suspend fun insertarUsuario(usuario: UsuarioEntity): Long




    // Borrado usando el nuevo nombre y el idUsuario
    @Query("DELETE FROM usuario WHERE Nombre_usuario = :nombreUsuario AND ID_usuario = :id")
    suspend fun deleteUsuario(nombreUsuario: String, id: Int)

    // Borrado usando el nuevo nombre idUsuario
    @Query("DELETE FROM usuario WHERE ID_usuario = :id")
    suspend fun deleteUsuarioById(id: Int)


    // En UsuarioDao.kt
    @Query("SELECT * FROM usuario WHERE Nombre_usuario = :username COLLATE NOCASE AND Password = :password LIMIT 1")
    suspend fun login(username: String, password: String): UsuarioEntity?


    // 1. Busca un usuario por su email (vital para el login de Google)
    @Query("SELECT * FROM usuario WHERE Correo = :email LIMIT 1")
    suspend fun obtenerUsuarioPorEmail(email: String): UsuarioEntity?

    // 2. Opcional: Una forma de obtener todos los usuarios (útil para debug)
    @Query("SELECT * FROM usuario")
    fun getAllUsuarios(): Flow<List<UsuarioEntity>>

    // Busca un usuario por su nombre (para leer los datos completos en el Perfil)
    @Query("SELECT * FROM usuario WHERE Nombre_usuario = :nombreUsuario LIMIT 1")
    fun getUsuarioByNombre(nombreUsuario: String): Flow<UsuarioEntity?>

    // Borra un usuario (y por CASCADE, todos sus datos)
    @Query("DELETE FROM usuario WHERE Nombre_usuario = :nombreUsuario")
    suspend fun eliminarUsuarioPorNombre(nombreUsuario: String)
}
