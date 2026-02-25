package com.budgetnest.Lumen.data.local

import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.TransactionCategory

/**
 * MockDataSource simula una fuente de datos inicial para Lumen.
 * Proporciona datos estáticos para probar la interfaz antes de conectar Room.
 */
object MockDataSource {

    /**
     * Lista de importes mock basados en tu diseño de referencia
     */
    val importes = listOf(
        Importe(
            id = 1,
            description = "Créditos",
            amount = 980.0,
            date = "2026-02-25",
            category = TransactionCategory.HOUSING
        ),
        Importe(
            id = 2,
            description = "Alimentación",
            amount = 32.0,
            date = "2026-02-25",
            category = TransactionCategory.FOOD
        )

    )

    /**
     * Simulación del balance total (Suma de los importes anteriores)
     */
    val balanceSimulado: Double = importes.sumOf { it.amount }}