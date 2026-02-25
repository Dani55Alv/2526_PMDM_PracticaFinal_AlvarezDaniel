package com.budgetnest.Lumen.domain.model;

import kotlinx.serialization.Serializable;

@Serializable
enum class TransactionCategory {
    FOOD,       // Comida
    HOUSING,    // Vivienda
    TRANSPORT,  // Transporte
    ENTERTAINMENT, // Ocio
    INCOME,     // Ingresos
    OTHERS      // Otros
}