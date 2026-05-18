package com.budgetnest.Lumen.domain.model

sealed class AppError {


    data class NetworkError(val message: String) : AppError()


    data class DatabaseError(val message: String) : AppError()


    data object NotFound : AppError()


    data object Unauthorized : AppError()


    data class ValidationError(val message: String) : AppError()


    data class Unknown(val message: String) : AppError()
}