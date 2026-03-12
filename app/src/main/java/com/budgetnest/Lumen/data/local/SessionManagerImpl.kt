package com.budgetnest.Lumen.data.local

import kotlinx.coroutines.flow.Flow
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.map
import kotlin.collections.get
import kotlinx.coroutines.flow.firstOrNull
/**
 * 🔧 Implementación de SessionManager usando DataStore
 *
 * @param context Contexto de la aplicación para acceder a DataStore
 */
class SessionManagerImpl(
    private val context: Context
) : SessionManager {

    // Acceso al DataStore a través de la extensión
    private val dataStore = context.dataStorePreferences

    companion object {
        /**
         * Keys tipadas para acceder a las preferencias
         * Usar keys garantiza type-safety y evita errores de tipeo
         */
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val USERNAME = stringPreferencesKey("username")

        private val USER_ID = intPreferencesKey("user_id")
    }

    /**
     * Guarda la sesión del usuario en DataStore
     */
    override suspend fun saveSession(username: String, userId: Int) { // 👈 Añadimos userId
        dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USERNAME] = username
            preferences[USER_ID] = userId // 👈 Guardamos el ID
        }
    }

    /**
     * Verifica si el usuario tiene sesión activa
     *
     * @return Flow que emite true si está logueado, false en caso contrario
     */
    override fun isUserLoggedIn(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[IS_LOGGED_IN] ?: false
        }
    }

    /**
     * Obtiene el nombre del usuario de la sesión activa
     *
     * @return Flow que emite el username o null si no hay sesión
     */
    override fun getUserName(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[USERNAME]
        }
    }

    /**
     * Limpia toda la sesión del usuario
     */
    override suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    override fun getUserId(): Flow<Int?> {
        return dataStore.data.map { preferences ->
            // Si no existe la llave USER_ID, devolvemos NULL explícitamente
            if (preferences.contains(USER_ID)) {
                preferences[USER_ID]
            } else {
                println("DEBUG_LUMEN: ⚠️ DataStore NO contiene la llave USER_ID aún.")
                null
            }
        }
    }
}