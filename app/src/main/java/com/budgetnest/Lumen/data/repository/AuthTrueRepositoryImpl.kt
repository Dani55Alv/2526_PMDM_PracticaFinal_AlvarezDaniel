package com.budgetnest.Lumen.data.repository


import com.budgetnest.Lumen.data.local.dao.UsuarioDao
import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import com.budgetnest.Lumen.data.remote.dto.UsuarioDto
import com.budgetnest.Lumen.domain.model.AppError
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.AuthRepository
import com.budgetnest.Lumen.domain.repository.LoginResult
import com.budgetnest.Lumen.domain.repository.RegisterResult
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Implementación real del repositorio que utiliza el DAO de Room y Supabase.
 */
class AuthTrueRepositoryImpl(
    private val usuarioDao: UsuarioDao,
    private val supabase: SupabaseClient

) : AuthRepository {

    override suspend fun login(username: String, password: String): LoginResult = withContext(Dispatchers.IO) {
        try {
            // Se intenta hacer el login en LOCAL (Room)
            val usuarioLocal = usuarioDao.login(username, password)

            if (usuarioLocal != null) {
                println("DEBUG_LUMEN: Login local exitoso para $username")
                return@withContext LoginResult.Success(usuarioLocal.nombreUsuario, usuarioLocal.idUsuario)
            }

            // Si no está en local, se busca en la NUBE (Supabase)

            println("DEBUG_LUMEN:  Usuario no encontrado en local. Buscando en la nube...")
            val usuarioNube = supabase.from("usuarios")
                .select { filter { eq("nombre_usuario", username) } }
                .decodeSingleOrNull<UsuarioDto>()

            if (usuarioNube != null) {
                // Se verificar si la contraseña coincide
                if (usuarioNube.password == password) {
                    println("DEBUG_LUMEN: 📥 Usuario encontrado en nube. Restaurando en local...")

                    // Se guarda usuario en Room
                    usuarioDao.insertarUsuario(UsuarioEntity(
                        idUsuario = usuarioNube.idUsuario,
                        nombreUsuario = usuarioNube.nombreUsuario,
                        email = usuarioNube.email,
                        password = usuarioNube.password
                    ))

                    return@withContext LoginResult.Success(usuarioNube.nombreUsuario, usuarioNube.idUsuario)
                } else {
                    return@withContext LoginResult.Error("Contraseña incorrecta en la nube")
                }
            }

            // Si no está en ningún sitio el usuario se notifica que no existe
            return@withContext LoginResult.Error("El usuario no existe")

        } catch (e: Exception) {
            println("DEBUG_LUMEN: Error en Login: ${e.message}")
            LoginResult.Error("Error de conexión: ${e.message}")
        }
    }

    override suspend fun register(username: String, email: String, password: String): RegisterResult = withContext(Dispatchers.IO) {
        try {
            println("DEBUG_LUMEN:  Iniciando registro de usuario: $username")

            val usuarioExistenteNube = supabase.from("usuarios")
                .select { filter { eq("email", email) } }
                .decodeSingleOrNull<UsuarioDto>()

            if (usuarioExistenteNube != null) {
                println("DEBUG_LUMEN:  El email ya existe en la nube.")
                return@withContext RegisterResult.Error("Este email ya está registrado.")
            }

            println("DEBUG_LUMEN:  Creando identidad única en la nube...")

            val usuarioNubeGenerado = supabase.from("usuarios").insert(
                UsuarioDto(
                    idUsuario = 0,
                    nombreUsuario = username,
                    email = email,
                    password = password
                )
            ) {
                select()
            }.decodeSingle<UsuarioDto>()

            val entidadLocal = UsuarioEntity(
                idUsuario = usuarioNubeGenerado.idUsuario,
                nombreUsuario = username,
                email = email,
                password = password
            )
            usuarioDao.insertarUsuario(entidadLocal)

            println("DEBUG_LUMEN:  Registro completado con ID: ${usuarioNubeGenerado.idUsuario}")
            RegisterResult.Success(username, usuarioNubeGenerado.idUsuario)

        } catch (e: Exception) {
            println("DEBUG_LUMEN:  Error en registro: ${e.message}")
            RegisterResult.Error("Error: ${e.message}")
        }
    }

    override suspend fun loginWithGoogle(email: String, name: String): LoginResult = withContext(Dispatchers.IO) {
        try {
            // 1. Mirar en el móvil
            val usuarioLocal = usuarioDao.obtenerUsuarioPorEmail(email)
            if (usuarioLocal != null) {
                return@withContext LoginResult.Success(usuarioLocal.nombreUsuario, usuarioLocal.idUsuario)
            }

            println("DEBUG_LUMEN: Buscando en Supabase: $email")
            val usuarioNube = supabase.from("usuarios")
                .select { filter { eq("email", email) } }
                .decodeSingleOrNull<UsuarioDto>()

            if (usuarioNube != null) {
                println("DEBUG_LUMEN:  Restaurando y sincronizando: $name")

                val entidad = UsuarioEntity(
                    idUsuario = usuarioNube.idUsuario,
                    nombreUsuario = name,
                    email = email,
                    password = "OAUTH_USER"
                )
                usuarioDao.insertarUsuario(entidad)

                if (usuarioNube.nombreUsuario != name) {
                    supabase.from("usuarios").upsert(usuarioNube.copy(nombreUsuario = name))
                }
                return@withContext LoginResult.Success(name, usuarioNube.idUsuario)

            } else {
                println("DEBUG_LUMEN:  Creando nuevo usuario en la nube...")

                val nuevoUsuarioDto = supabase.from("usuarios").insert(
                    UsuarioDto(nombreUsuario = name, email = email, password = "OAUTH_USER")
                ) {
                    select()
                }.decodeSingle<UsuarioDto>()

                usuarioDao.insertarUsuario(UsuarioEntity(
                    idUsuario = nuevoUsuarioDto.idUsuario,
                    nombreUsuario = name,
                    email = email,
                    password = "OAUTH_USER"
                ))

                return@withContext LoginResult.Success(name, nuevoUsuarioDto.idUsuario)
            }
        } catch (e: Exception) {
            println("DEBUG_LUMEN: Error en Login Google: ${e.message}")
            LoginResult.Error("Error: ${e.message}")
        }
    }
    override suspend fun eliminarCuentaCompleta(usuarioId: Int): Resource<Unit> {
        return try {
            println("DEBUG_LUMEN: INICIANDO BORRADO NUCLEAR (Usuario ID: $usuarioId)")

            println("DEBUG_LUMEN:  Eliminando usuario de Supabase...")
            supabase.from("usuarios").delete {
                filter { eq("id_usuario", usuarioId) }
            }

            println("DEBUG_LUMEN: Limpiando base de datos local (Room)...")

            usuarioDao.deleteUsuarioById(usuarioId)
            println("DEBUG_LUMEN:  Borrado nuclear completado con éxito.")

            Resource.Success(Unit)

        } catch (e: Exception) {
            println("DEBUG_LUMEN: ERROR CRÍTICO en borrado nuclear: ${e.message}")
            e.printStackTrace()

            // Devolvemos el estado de "Resource.Success" con el error para que la UI sepa qué pasó
            Resource.Error(AppError.Unknown(e.message ?: "Error al eliminar la cuenta"))
        }
    }
}