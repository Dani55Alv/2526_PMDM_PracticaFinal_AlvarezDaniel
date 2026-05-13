package com.budgetnest.Lumen.domain.repository

import com.budgetnest.Lumen.domain.model.Resource


interface AuthRepository {

    suspend fun login(
        username: String,
        password: String)
    : LoginResult


    suspend fun loginWithGoogle(email: String,
                                name: String
    ): LoginResult



    suspend fun register(
        username: String,
        email: String,
        password: String
    ): RegisterResult



    suspend fun eliminarCuentaCompleta(usuarioId: Int): Resource<Unit>

}