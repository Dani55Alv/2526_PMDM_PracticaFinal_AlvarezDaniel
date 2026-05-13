package com.budgetnest.Lumen.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionManagerImpl(
    private val context: Context
) : SessionManager {

    private val dataStore = context.dataStorePreferences

    companion object {
        private val IS_LOGGED_IN       = booleanPreferencesKey("is_logged_in")
        private val USERNAME           = stringPreferencesKey("username")
        private val USER_ID            = intPreferencesKey("user_id")
        private val THEME_MODE         = intPreferencesKey("theme_mode")
        private val ONBOARDING_SEEN    = booleanPreferencesKey("onboarding_seen") // 👈 nuevo
    }

    override suspend fun saveSession(username: String, userId: Int) {
        dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USERNAME] = username
            preferences[USER_ID] = userId
            println("DEBUG_LUMEN: Sesión guardada: $username con ID: $userId")
        }
    }

    override fun isUserLoggedIn(): Flow<Boolean> =
        dataStore.data.map { it[IS_LOGGED_IN] ?: false }

    override fun getUserName(): Flow<String?> =
        dataStore.data.map { it[USERNAME] }

    override fun getUserId(): Flow<Int?> =
        dataStore.data.map { preferences ->
            val id = preferences[USER_ID]
            if (id == null) println("DEBUG_LUMEN: ⚠️ getUserId() emitiendo NULL")
            id
        }

    override suspend fun clearSession() {
        dataStore.edit { preferences ->
            // Solo limpiamos los datos de sesión, NO el onboarding
            // (el usuario ya vio el onboarding, no tiene sentido mostrárselo de nuevo)
            preferences.remove(IS_LOGGED_IN)
            preferences.remove(USERNAME)
            preferences.remove(USER_ID)
            println("DEBUG_LUMEN: Sesión limpiada.")
        }
    }

    // --- Tema ---
    override fun getThemeMode(): Flow<Int> =
        dataStore.data.map { it[THEME_MODE] ?: 0 }

    override suspend fun saveThemeMode(mode: Int) {
        dataStore.edit { it[THEME_MODE] = mode }
    }

    // --- Onboarding ---
    override fun hasSeenOnboarding(): Flow<Boolean> =
        dataStore.data.map { it[ONBOARDING_SEEN] ?: false }

    override suspend fun setOnboardingSeen() {
        dataStore.edit { it[ONBOARDING_SEEN] = true }
        println("DEBUG_LUMEN: ✅ Onboarding marcado como completado.")
    }
}