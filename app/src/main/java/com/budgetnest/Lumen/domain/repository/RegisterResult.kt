package com.budgetnest.Lumen.domain.repository


sealed class RegisterResult {

    data class Success(val username: String, val userId: Int) : RegisterResult()


    data class Error(val message: String) : RegisterResult()
}
