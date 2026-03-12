package com.budgetnest.Lumen.data.local

import kotlinx.coroutines.flow.Flow

/**
 * 📋 Interfaz que define las operaciones de gestión de sesión
 *
 * Usar una interfaz permite:
 * - Cambiar la implementación (DataStore, Room, etc.) sin modificar el código que la usa
 * - Crear implementaciones de prueba para testing
 * - Aplicar el principio de Inversión de Dependencias
 */


//La extensión: Añade automáticamente .preferences_pb.
// El _pb viene de Protocol Buffers, que es un formato de Google
// para guardar datos de forma binaria,
// mucho más rápido y ligero que el antiguo XML de las SharedPreferences.
interface SessionManager {

    /**
     * Guarda la sesión del usuario
     *
     * @param username Nombre del usuario autenticado
     */

    suspend fun saveSession(username: String)


    /**
     *
     * Preferencias con DataStore
     */

    fun getThemeMode(): Flow<Int>
    suspend fun saveThemeMode(mode: Int)

    /**
     * Verifica si hay un usuario con sesión activa
     *
     * @return Flow que emite true si hay sesión activa, false en caso contrario
     */
    fun isUserLoggedIn(): Flow<Boolean>

    /**
     * Obtiene el nombre del usuario de la sesión activa
     *
     * @return Flow que emite el username o null si no hay sesión
     */
    fun getUserName(): Flow<String?>

    /**
     * Limpia la sesión del usuario (logout)
     */
    suspend fun clearSession()
}