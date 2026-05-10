package com.budgetnest.Lumen.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable // Esta etiqueta es la magia que convierte la clase en texto JSON
data class ImporteDto(
    // A la izquierda el nombre exacto de la nube, a la derecha tu variable en Kotlin
    @SerialName("id_importe") val idImporte: Int,
    @SerialName("concepto") val concepto: String,
    @SerialName("fecha") val fecha: String, // ¡Ojo! Lo mandamos como String ("2023-10-25") para que no haya fallos al viajar
    @SerialName("importe") val importe: Double,
    @SerialName("id_grafico_fk") val idGraficoFk: Int,
    @SerialName("categoria") val categoria: String // Mandamos el texto del Enum ("OTROS", "COMIDA")
)