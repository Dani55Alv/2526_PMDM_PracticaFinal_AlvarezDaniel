package com.budgetnest.Lumen.domain.model


sealed class Resource<out T> {


    data object Loading : Resource<Nothing>()


    data class Success<T>(val data: T) : Resource<T>()


    data class Error(val error: AppError) : Resource<Nothing>()
}

