package com.budgetnest.Lumen.domain.repository

sealed class LoginResult {

    data class Success(val username: String, val userId: Int) : LoginResult()

    data class Error(val message: String) : LoginResult()


}