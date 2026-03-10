package com.budgetnest.Lumen.data.repository


import com.budgetnest.Lumen.data.local.dao.UsuarioDao
import com.budgetnest.Lumen.domain.repository.AuthRepository
import com.budgetnest.Lumen.domain.repository.LoginResult
import com.budgetnest.Lumen.domain.repository.RegisterResult
import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Implementación real del repositorio que utiliza el DAO de Room.
 * Recibe el UsuarioDao mediante inyección de dependencias (Koin).
 */
class AuthTrueRepositoryImpl(
    private val usuarioDao: UsuarioDao
) : AuthRepository {

    override suspend fun login(username: String, password: String): LoginResult = withContext(Dispatchers.IO) {
        try {
            // 1. Intentamos buscar al usuario
            val usuario = usuarioDao.login(username, password)

            if (usuario != null) {
                println("DEBUG_LUMEN: ¡Éxito! He encontrado a: ${usuario.nombreUsuario} con ID: ${usuario.idUsuario}")
            } else {
                println("DEBUG_LUMEN: Error. La BD devolvió NULL para el usuario: '$username' y pass: '$password'")
            }

            if (usuario != null) {
                LoginResult.Success(usuario.nombreUsuario)
            } else {
                LoginResult.Error("Usuario o contraseña incorrectos")
            }
        } catch (e: Exception) {
            println("DEBUG_LUMEN: ¡EXPLOSIÓN! Error grave: ${e.message}")
            LoginResult.Error("Error de conexión: ${e.message}")
        }
    }




    override suspend fun register(username: String, email: String, password: String): RegisterResult = withContext(Dispatchers.IO) {
        try {
            // Creamos la entidad mapeando los nombres de columna correctos
            val nuevoUsuario = UsuarioEntity(
                nombreUsuario = username,
                password = password,
                email = email
            )
            usuarioDao.insertarUsuario(nuevoUsuario)
            RegisterResult.Success(username)
        } catch (e: Exception) {
            RegisterResult.Error("No se pudo crear la cuenta: ${e.message}")
        }

    }
}