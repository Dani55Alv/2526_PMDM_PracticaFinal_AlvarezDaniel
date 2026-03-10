package com.budgetnest.Lumen.data.repository


import com.budgetnest.Lumen.data.local.dao.UsuarioDao
import com.budgetnest.Lumen.domain.repository.AuthRepository
import com.budgetnest.Lumen.domain.repository.LoginResult
import com.budgetnest.Lumen.domain.repository.RegisterResult
import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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


    override suspend fun loginWithGoogle(email: String, name: String): LoginResult = withContext(Dispatchers.IO) {
        try {
            // 1. Buscamos si el usuario ya existe en la tabla de Room por su correo
            val usuarioExistente = usuarioDao.obtenerUsuarioPorEmail(email)

            return@withContext if (usuarioExistente != null) {
                // ✅ Ya existe: Login directo
                LoginResult.Success(username = usuarioExistente.nombreUsuario)
            } else {
                // 🆕 No existe: Lo registramos automáticamente en Room
                val nuevoUsuario = UsuarioEntity(
                    nombreUsuario = name, // El nombre que viene de Google
                    password = "OAUTH_USER", // Password ficticio porque usa Google
                    email = email
                )
                usuarioDao.insertarUsuario(nuevoUsuario)
                println("DEBUG_LUMEN: ¡Inserción en Room completada!") // 👈 Mira si sale esto en Logcat
                LoginResult.Success(username = name)
            }
        } catch (e: Exception) {
            LoginResult.Error("Error en el registro con Google: ${e.message}")
        }
    }

}