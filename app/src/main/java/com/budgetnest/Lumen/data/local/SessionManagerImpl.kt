package com.budgetnest.Lumen.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 🔧 Implementación de SessionManager usando DataStore (Versión Final Fusionada)
 */
class SessionManagerImpl(
    private val context: Context
) : SessionManager {

    private val dataStore = context.dataStorePreferences

    companion object {
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val USERNAME = stringPreferencesKey("username")
        private val USER_ID = intPreferencesKey("user_id") // 🔑 Identificador único
        private val THEME_MODE = intPreferencesKey("theme_mode")
    }

    /**
     * Guarda la sesión completa. Importante: userId viene del ID generado por Room.
     */
    override suspend fun saveSession(username: String, userId: Int) {
        dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USERNAME] = username
            preferences[USER_ID] = userId
            println("DEBUG_LUMEN: Sesión guardada en DataStore: $username con ID: $userId")
        }
    }

    override fun isUserLoggedIn(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[IS_LOGGED_IN] ?: false
        }
    }

    override fun getUserName(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[USERNAME]
        }
    }

    override fun getUserId(): Flow<Int?> {
        return dataStore.data.map { preferences ->
            val id = preferences[USER_ID]
            if (id == null) {
                println("DEBUG_LUMEN: ⚠️ getUserId() emitiendo NULL")
            }
            id
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.clear()
            println("DEBUG_LUMEN: DataStore limpiado por completo.")
        }
    }

    // --- Gestión del Tema ---
    override fun getThemeMode(): Flow<Int> {
        return dataStore.data.map { preferences ->
            preferences[THEME_MODE] ?: 0 // 0 = Sistema
        }
    }

    override suspend fun saveThemeMode(mode: Int) {
        dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode
        }
    }
}