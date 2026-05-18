package com.budgetnest.Lumen.domain.model


data class Usuario(
    val id: Int = 0,
    val nombreUsuario: String,
    val password: String,
    val email: String
)