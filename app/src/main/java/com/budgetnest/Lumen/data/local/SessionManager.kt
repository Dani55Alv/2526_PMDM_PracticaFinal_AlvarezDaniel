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
    suspend fun saveSession(username: String, userId: Int)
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

    fun getUserId(): Flow<Int?> // 👈 Añade esto

    // --- Gestión del Tema ---

    /**
     * Obtiene el modo de tema guardado (0=Sistema, 1=Claro, 2=Oscuro)
     */
    fun getThemeMode(): Flow<Int>

    /**
     * Guarda la preferencia del modo de tema
     */
    suspend fun saveThemeMode(mode: Int)
    // --- Onboarding ---
    /** Devuelve true si el usuario ya ha visto el onboarding */
    fun hasSeenOnboarding(): Flow<Boolean>

    /** Marca el onboarding como completado */
    suspend fun setOnboardingSeen()
}