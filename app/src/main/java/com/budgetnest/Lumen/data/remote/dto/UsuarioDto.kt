package com.budgetnest.Lumen.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class UsuarioDto(
    @SerialName("id_usuario") val idUsuario: Int,
    @SerialName("nombre_usuario") val nombreUsuario: String,
    @SerialName("password") val password: String,
    @SerialName("email") val email: String
)