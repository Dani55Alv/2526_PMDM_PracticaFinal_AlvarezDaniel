package com.budgetnest.Lumen.domain.model

import kotlinx.serialization.Serializable

/**
 * Modelo de dominio que representa un movimiento financiero
 * * @property id ID único de la transacción
 * @property valorImporte Importe (positivo para ingresos, negativo para gastos)
 * @property concepto Concepto del movimiento
 * @property fechaCreacion Fecha en formato ISO (yyyy-MM-dd)
 * @property categoria Categoría asociada
 */
@Serializable
data class Importe(
    val id: Int = 0,
    val valorImporte: Double,
    val concepto: String,
    val fechaCreacion: String,
    val categoria: TransactionCategory,
    val graficoId: Int
)