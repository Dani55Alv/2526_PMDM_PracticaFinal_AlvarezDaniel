package com.budgetnest.Lumen.domain.model

import kotlinx.serialization.Serializable

/**
 * Modelo de dominio que representa un movimiento financiero
 * * @property id ID único de la transacción
 * @property amount Importe (positivo para ingresos, negativo para gastos)
 * @property description Concepto del movimiento
 * @property date Fecha en formato ISO (yyyy-MM-dd)
 * @property category Categoría asociada
 */
@Serializable
data class Importe(
    val id: Int = 0,
    val amount: Double,
    val description: String,
    val date: String,
    val category: TransactionCategory
)