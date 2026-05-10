package com.budgetnest.Lumen.data.local.Mappers

import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.data.remote.dto.ImporteDto // Asegúrate de que esta ruta sea la correcta
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Importe.toEntity(): ImporteEntity {
    val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val fechaConvertida: Date = try {
        formato.parse(this.fechaCreacion) ?: Date()
    } catch (e: Exception) {
        Date()
    }
    return ImporteEntity(
        idImporte = this.id,
        valorImporte = this.valorImporte,
        concepto = this.concepto,
        fechaCreacion = fechaConvertida,
        categoria = this.categoria,
        graficoId = this.graficoId
    )
}

// --- 2. Mapper para la APP: Entity -> Dominio (Uso en UI) ---
fun ImporteEntity.toDomain(): Importe {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    return Importe(
        id = this.idImporte,
        valorImporte = this.valorImporte,
        concepto = this.concepto,
        fechaCreacion = formatter.format(this.fechaCreacion),
        categoria = this.categoria,
        graficoId = this.graficoId
    )
}

// --- 3. Mapper para SUPABASE: Dominio -> DTO (Nube) ---
fun Importe.toDto(graficoIdFk: Int): ImporteDto {

    return ImporteDto(
        idImporte = this.id,
        concepto = this.concepto,
        fecha = null, // Ahora va con el formato que Supabase entiende
        importe = this.valorImporte,
        idGraficoFk = graficoIdFk,
        categoria = this.categoria.name // Convertimos el Enum a String (ej: "COMIDA")
    )
}