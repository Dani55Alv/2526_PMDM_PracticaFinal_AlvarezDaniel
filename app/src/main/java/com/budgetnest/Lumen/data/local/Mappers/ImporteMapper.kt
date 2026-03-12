package com.budgetnest.Lumen.data.local.Mappers

import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.domain.model.Importe
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//Mapper para tranformalo a un objeto para room, es decir la bd


// Archivo: ImporteMapper.kt
fun Importe.toEntity(): ImporteEntity {

    // Definimos cómo leer el String de tu dominio
    val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Intentamos convertirlo, si falla usamos la fecha de hoy por seguridad
    val fechaConvertida: Date = try {
        formato.parse(this.fechaCreacion) ?: Date()
    } catch (e: Exception) {
        Date()
    }
    return ImporteEntity(
        // Cambiamos los nombres de la IZQUIERDA para que coincidan con tu Entity
        idImporte = this.id,
        valorImporte = this.valorImporte,
        concepto = this.concepto,
        fechaCreacion = fechaConvertida,
        categoria = this.categoria, // 👈 Aquí pasamos el objeto entero si la Entity lo admite
        graficoId = this.graficoId
    )


}

// Este es el que te faltaba: De la BD (Entity) -> A la App (Dominio)
fun ImporteEntity.toDomain(): Importe {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    return Importe(
        id = this.idImporte,
        valorImporte = this.valorImporte,
        concepto = this.concepto,
        // Convertimos el Date de la BD al String que usa tu modelo de dominio
        fechaCreacion = formatter.format(this.fechaCreacion),
        categoria = this.categoria,
        graficoId = this.graficoId
    )
}