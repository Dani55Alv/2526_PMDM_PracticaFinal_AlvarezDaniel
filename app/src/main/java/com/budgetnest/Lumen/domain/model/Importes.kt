package com.budgetnest.Lumen.domain.model

import kotlinx.serialization.Serializable


@Serializable
data class Importe(
    val id: Int = 0,
    val valorImporte: Double,
    val concepto: String,
    val fechaCreacion: String,
    val categoria: TransactionCategory,
    val graficoId: Int
)