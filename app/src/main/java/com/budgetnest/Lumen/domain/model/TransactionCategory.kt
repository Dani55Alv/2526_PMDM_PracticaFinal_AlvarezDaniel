package com.budgetnest.Lumen.domain.model;

import kotlinx.serialization.Serializable;

@Serializable
enum class TransactionCategory {
    SUPERMARKET, // Supermercado
    GYM,       // Comida
    LEISURE,    // OCIO,
    RESTAURANT,     // Ingresos
    OTROS      // Otros
    ,

}