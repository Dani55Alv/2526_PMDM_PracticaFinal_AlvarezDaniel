package com.budgetnest.Lumen.data.repository

import com.budgetnest.Lumen.data.local.Mappers.toDto
import com.budgetnest.Lumen.data.local.dao.GraficoDao
import com.budgetnest.Lumen.data.local.dao.ImporteDao
import com.budgetnest.Lumen.data.local.dao.UsuarioDao
import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import com.budgetnest.Lumen.data.remote.dto.UsuarioDto
import com.budgetnest.Lumen.domain.model.AppError
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.model.Usuario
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
    private val importeDao: ImporteDao,
    private val graficoDao: GraficoDao,
    private val supabase: SupabaseClient

) : AuthRepository {

    override suspend fun login(username: String, password: String): LoginResult = withContext(Dispatchers.IO) {
        try {
            val usuario = usuarioDao.login(username, password)
            if (usuario != null) {
                LoginResult.Success(usuario.nombreUsuario, userId = usuario.idUsuario)
            } else {
                LoginResult.Error("Usuario o contraseña incorrectos")
            }
        } catch (e: Exception) {
            LoginResult.Error("Error de conexión: ${e.message}")
        }
    }

    override suspend fun register(username: String, email: String, password: String): RegisterResult = withContext(Dispatchers.IO) {
        try {
            println("DEBUG_LUMEN: 👤 Iniciando registro de usuario: $username")

            // --- ☁️ 1. PREGUNTAR A LA NUBE ANTES DE NADA ---
            println("DEBUG_LUMEN: 🔍 Comprobando si el email ya existe en Supabase...")
            val usuarioExistenteNube = supabase.from("usuarios")
                .select { filter { eq("email", email) } }
                .decodeSingleOrNull<UsuarioDto>()

            if (usuarioExistenteNube != null) {
                println("DEBUG_LUMEN: 📥 ¡Usuario detectado en la nube! Restaurando cuenta...")

                // Si existe en la nube pero no en el móvil, lo metemos en Room con su ID original
                val entidadRestaurada = UsuarioEntity(
                    idUsuario = usuarioExistenteNube.idUsuario, // <--- Usamos el ID de la nube
                    nombreUsuario = usuarioExistenteNube.nombreUsuario,
                    email = usuarioExistenteNube.email,
                    password = usuarioExistenteNube.password
                )
                usuarioDao.insertarUsuario(entidadRestaurada)
                return@withContext RegisterResult.Success(usuarioExistenteNube.nombreUsuario, usuarioExistenteNube.idUsuario)
            }

            // --- 2. SI NO EXISTE EN LA NUBE, REGISTRO NORMAL ---
            val nuevoUsuario = UsuarioEntity(nombreUsuario = username, password = password, email = email)
            val idGenerado = usuarioDao.insertarUsuario(nuevoUsuario).toInt()

            try {
                val usuarioDominio = Usuario(id = idGenerado, nombreUsuario = username, password = password, email = email)
                supabase.from("usuarios").insert(usuarioDominio.toDto())
                println("DEBUG_LUMEN: ☁️ ¡ÉXITO! Nuevo usuario creado en la nube.")
            } catch(e: Exception) {
                println("DEBUG_LUMEN: ⚠️ Solo guardado en local: ${e.message}")
            }

            RegisterResult.Success(username, idGenerado)

        } catch (e: Exception) {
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

            // 2. Si no está en el móvil, preguntar a la nube (Caso Borrado Nuclear)
            println("DEBUG_LUMEN: 🌐 Buscando en Supabase: $email")
            val usuarioNube = supabase.from("usuarios")
                .select { filter { eq("email", email) } }
                .decodeSingleOrNull<UsuarioDto>()

            return@withContext if (usuarioNube != null) {
                // ✅ Caso: Existe en la nube. Lo "bajamos" al móvil.
                println("DEBUG_LUMEN: 📥 Restaurando usuario de Google desde la nube.")
                val entidad = UsuarioEntity(
                    idUsuario = usuarioNube.idUsuario,
                    nombreUsuario = usuarioNube.nombreUsuario,
                    email = usuarioNube.email,
                    password = "OAUTH_USER"
                )
                usuarioDao.insertarUsuario(entidad)
                LoginResult.Success(usuarioNube.nombreUsuario, usuarioNube.idUsuario)
            } else {
                // 🆕 Caso: Es un usuario realmente nuevo.
                val nuevoId = usuarioDao.insertarUsuario(UsuarioEntity(nombreUsuario = name, password = "OAUTH_USER", email = email)).toInt()
                val dto = Usuario(id = nuevoId, nombreUsuario = name, password = "OAUTH_USER", email = email).toDto()
                supabase.from("usuarios").insert(dto)
                LoginResult.Success(name, nuevoId)
            }
        } catch (e: Exception) {
            LoginResult.Error("Error: ${e.message}")
        }

    }

    override suspend fun eliminarCuentaCompleta(usuarioId: Int): Resource<Unit> {
        return try {
            println("DEBUG_LUMEN: ☢️ INICIANDO BORRADO NUCLEAR (Usuario ID: $usuarioId)")

            // --- 1. 🌐 BORRADO EN LA NUBE (Supabase) ---
            // Al borrar el usuario de la tabla 'usuarios' segun la configuracion de supabase se borrará en cascada
            println("DEBUG_LUMEN: ☁️ Eliminando usuario de Supabase...")
            supabase.from("usuarios").delete {
                filter { eq("id_usuario", usuarioId) }
            }

            // 2. 📱 BORRADO LOCAL (Room) ---
            // Limpiamos las tablas locales para que el móvil quede como nuevo.
            println("DEBUG_LUMEN: 📱 Limpiando base de datos local (Room)...")

            // ¡La cascada configurada en entity se encarga de limpiar las demas tablas.
            usuarioDao.deleteUsuarioById(usuarioId)
            println("DEBUG_LUMEN: 💥 ✅ Borrado nuclear completado con éxito.")

            // Devolvemos el estado del exito
            Resource.Success(Unit)

        } catch (e: Exception) {
            println("DEBUG_LUMEN: ❌ ERROR CRÍTICO en borrado nuclear: ${e.message}")
            e.printStackTrace()

            // Devolvemos el estado de "Resource.Success" con el error para que la UI sepa qué pasó
            Resource.Error(AppError.Unknown(e.message ?: "Error al eliminar la cuenta"))
        }
    }
}