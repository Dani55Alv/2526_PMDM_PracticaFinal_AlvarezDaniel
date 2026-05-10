package com.budgetnest.Lumen.domain.model

/**
 * Modelo de dominio que representa un Gráfico (o "Presupuesto/Cartera") del usuario.
 * * @property id ID único del gráfico (0 por defecto si es nuevo).
 * @property nombre Nombre descriptivo del gráfico (ej. "Mi Presupuesto Principal").
 * @property fechaCreacion Fecha de creación en formato String (ej. "yyyy-MM-dd").
 * @property usuarioId ID del usuario al que le pertenece este gráfico.
 */
data class Grafico(
    val id: Int = 0,
    val nombre: String,
    val fechaCreacion: String,
    val usuarioId: Int
)