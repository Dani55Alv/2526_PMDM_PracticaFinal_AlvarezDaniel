//package com.budgetnest.Lumen.data.repository
//
//import com.budgetnest.Lumen.domain.repository.AuthRepository
//import com.budgetnest.Lumen.domain.repository.LoginResult
//import com.budgetnest.Lumen.domain.repository.RegisterResult
//import kotlinx.coroutines.delay
//
///**
// * 🔧 Implementación local del repositorio de autenticación
// *
// * Esta implementación valida credenciales contra una lista local.
// * Simula el comportamiento de una fuente de datos real con delay.
// */
//class AuthFakeRepositoryImpl : AuthRepository {
//
//    /**
//     * Usuarios válidos para login (simulación local)
//     * En un escenario real, esto vendría de una API o base de datos
//     */
//
//    //Companion object permite que el registro persista
//    companion object {
//
//        // TODO   validar gmail
//        private val validUsers = mutableMapOf(
//            "admin" to "1234",
//            "user" to "password"
//        )
//        private val registeredUsers = mutableMapOf<String, UserData>(
//            "admin" to UserData("admin", "admin@example.com", "1234"),
//            "user" to UserData("user", "user@example.com", "password")
//        )
//    }
//
//    /**
//     * Valida las credenciales del usuario
//     *
//     * @param username Nombre de usuario
//     * @param password Contraseña
//     * @return LoginResult.Success si las credenciales son correctas,
//     * LoginResult.Error en caso contrario
//     */
//    override suspend fun login(username: String, password: String): LoginResult {
//        // Simula el tiempo que tomaría una operación real
//        // (consulta a API, lectura de base de datos, etc.)
//        delay(1500)
//
//        // Validar credenciales
//        return if (validUsers[username] == password) {
//            LoginResult.Success(username = username)
//        } else {
//            LoginResult.Error(message = "Invalid username or password")
//        }
//    }
//
//    //Registrarse
//    override suspend fun register(
//        username: String,
//        email: String,
//        password: String
//    ): RegisterResult {
//        delay(1500)
//
//        // Verificar si el usuario ya existe
//        if (registeredUsers.containsKey(username)) {
//            return RegisterResult.Error("Username already exists")
//        }
//
//        // Verificar si el email ya está registrado
//        if (registeredUsers.values.any { it.email == email }) {
//            return RegisterResult.Error("Email already registered")
//        }
//
//        // Registrar nuevo usuario
//        registeredUsers[username] = UserData(username, email, password)
//        validUsers[username] = password
//
//        return RegisterResult.Success(username = username)
//    }
//
//    override suspend fun loginWithGoogle(email: String, name: String): LoginResult {
//        delay(1000) // Simulamos conexión
//
//        // Si el usuario de Google no existe en nuestra "base de datos", lo registramos automáticamente
//        if (!registeredUsers.containsKey(email)) {
//            registeredUsers[email] = UserData(email, email, "google_oauth_token")
//        }
//
//        // Devolvemos éxito usando su email como identificador de sesión
//        return LoginResult.Success(username = email)
//    }
//
//}
//
///**
// * Clase de datos para almacenar información del usuario
// */
//data class UserData(
//    val username: String,
//    val email: String,
//    val password: String
//)