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
                LoginResult.Success(usuario.nombreUsuario,
                    userId = usuario.idUsuario
                    )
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
            val nuevoUsuario = UsuarioEntity(
                nombreUsuario = username,
                password = password,
                email = email
            )

            // 1. Capturamos el ID real que genera Room (devuelve un Long)
            val idGenerado = usuarioDao.insertarUsuario(nuevoUsuario).toInt()
// 🚨 MIRA ESTE LOG:
//            println("DEBUG_LUMEN: --- VERIFICACIÓN DE BD ---")
//            println("DEBUG_LUMEN: El ID que me da Room es: $idRealGenerado")
//
//            if (idRealGenerado == 0) {
//                println("DEBUG_LUMEN: ❌ ERROR: Room devolvió 0. El ID no se está autogenerando.")
//            }
            println("DEBUG_LUMEN: Usuario insertado con éxito. ID REAL en BD: $idGenerado")

            // 2. ✅ PASAMOS EL ID GENERADO, NO EL 0
            RegisterResult.Success(username, idGenerado)

        } catch (e: Exception) {
            RegisterResult.Error("No se pudo crear la cuenta: ${e.message}")
        }
    }

    override suspend fun loginWithGoogle(email: String, name: String): LoginResult = withContext(Dispatchers.IO) {
        try {
            // 1. Buscamos si el usuario ya existe en la tabla de Room por su correo
            val usuarioExistente = usuarioDao.obtenerUsuarioPorEmail(email)

            return@withContext if (usuarioExistente != null) {
                // ✅ Caso A: Ya existe, usamos su ID
                LoginResult.Success(
                    username = usuarioExistente.nombreUsuario,
                    userId = usuarioExistente.idUsuario
                )
            } else {
                // 🆕 Caso B: Es nuevo
                val nuevoUsuario = UsuarioEntity(
                    nombreUsuario = name,
                    password = "OAUTH_USER",
                    email = email
                )
                // Al insertar, Room nos devuelve el nuevo ID generado
                val nuevoId = usuarioDao.insertarUsuario(nuevoUsuario).toInt()

                LoginResult.Success(
                    username = name,
                    userId = nuevoId // ✅ Usamos el ID recién creado
                )
            }
        } catch (e: Exception) {
            LoginResult.Error("Error en el registro con Google: ${e.message}")
        }
    }

}