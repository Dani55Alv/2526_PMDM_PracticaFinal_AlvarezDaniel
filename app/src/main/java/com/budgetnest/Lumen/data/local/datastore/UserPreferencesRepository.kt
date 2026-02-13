//package com.budgetnest.Lumen.data.local.datastore
//
//import android.content.Context
//import androidx.datastore.core.DataStore
//import androidx.datastore.preferences.core.Preferences
//import androidx.datastore.preferences.core.booleanPreferencesKey
//import androidx.datastore.preferences.core.edit
//import androidx.datastore.preferences.preferencesDataStore
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.map
//
//// 1. La extensión (Debe estar activa para que la clase pueda usarla)
//val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session")
//
//// 2. La Interfaz
//interface SessionManager {
//    val isLoggedIn: Flow<Boolean>
//    suspend fun saveLoginState(isLogged: Boolean)
//
//    suspend fun clearSession() // 👈 ¡ESTA LÍNEA ES LA QUE TE FALTA!
//}
//
//// 3. La Implementación (Ahora con el código obligatorio)
//class DataStoreSessionManager(private val context: Context) : SessionManager {
//
//    companion object {
//        // Necesitamos una "llave" para guardar el booleano
//        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
//    }
//
//    // ✅ Implementación obligatoria de la lectura
//    override val isLoggedIn: Flow<Boolean> = context.dataStore.data
//        .map { preferences ->
//            preferences[IS_LOGGED_IN] ?: false
//        }
//
//    // ✅ Implementación obligatoria de la escritura
//    override suspend fun saveLoginState(isLogged: Boolean) {
//        context.dataStore.edit { preferences ->
//            preferences[IS_LOGGED_IN] = isLogged
//        }
//
//    }
//
//    override suspend fun clearSession() {
//        context.dataStore.edit { preferences ->
//            preferences.clear()
//        }
//}
//
//
//}