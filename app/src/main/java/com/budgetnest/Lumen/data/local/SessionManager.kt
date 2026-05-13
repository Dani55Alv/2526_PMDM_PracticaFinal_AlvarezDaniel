package com.budgetnest.Lumen.data.local

import kotlinx.coroutines.flow.Flow

interface SessionManager {


    suspend fun saveSession(username: String, userId: Int)

    fun isUserLoggedIn(): Flow<Boolean>


    fun getUserName(): Flow<String?>


    suspend fun clearSession()

    fun getUserId(): Flow<Int?> // 👈 Añade esto


    fun getThemeMode(): Flow<Int>


    suspend fun saveThemeMode(mode: Int)
    fun hasSeenOnboarding(): Flow<Boolean>

    suspend fun setOnboardingSeen()
}