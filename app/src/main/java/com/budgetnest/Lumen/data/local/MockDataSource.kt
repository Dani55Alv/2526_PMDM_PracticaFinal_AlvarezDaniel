package com.budgetnest.Lumen.data.local

import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.TransactionCategory

/**
 * MockDataSource simula una fuente de datos inicial para Lumen.
 * Proporciona datos estáticos para probar la interfaz antes de conectar Room.
 */
//object MockDataSource {
//
//    /**
//     * Lista de importes mock basados en tu diseño de referencia
//     */
//    val importes = listOf(
//        Importe(
//            id = 1,
//            concepto = "Créditos",
//            valorImporte = 980.0,
//            fechaCreacion = "2026-02-25",
//            categoria = TransactionCategory.HOUSING,
//            graficoId = 1
//
//        ),
//        Importe(
//            id = 2,
//            concepto = "Alimentación",
//            valorImporte = 32.0,
//            fechaCreacion = "2026-02-25",
//            categoria = TransactionCategory.FOOD,
//            graficoId = 1
//        )
//
//    )
//
//    /**
//     * Simulación del balance total (Suma de los importes anteriores)
//     */
//    val balanceSimulado: Double = importes.sumOf { it.valorImporte }}