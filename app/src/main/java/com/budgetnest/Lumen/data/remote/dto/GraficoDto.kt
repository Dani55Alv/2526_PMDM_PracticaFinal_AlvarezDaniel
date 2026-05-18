package com.budgetnest.Lumen.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class GraficoDto(
    @SerialName("id_grafico") val idGrafico: Int,
    @SerialName("nombre") val nombre: String,
    @SerialName("fecha_creacion") val fechaCreacion: String,
    @SerialName("id_usuario_fk") val idUsuarioFk: Int
)