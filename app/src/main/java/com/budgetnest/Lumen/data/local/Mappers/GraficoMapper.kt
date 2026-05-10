package com.budgetnest.Lumen.data.local.Mappers

import com.budgetnest.Lumen.data.local.entities.GraficoEntity
import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.data.remote.dto.GraficoDto
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.data.remote.dto.ImporteDto // Asegúrate de que esta ruta sea la correcta
import com.budgetnest.Lumen.domain.model.Grafico
import com.budgetnest.Lumen.domain.model.TransactionCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- 1. Mapper para ROOM: Dominio -> Entity (Local) ---
fun Grafico.toEntity(): GraficoEntity {
    val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val fechaConvertida = try {
        formato.parse(this.fechaCreacion) ?: Date()
    } catch (e: Exception) { Date() }

    return GraficoEntity(
        idGrafico = this.id,
        nombre = this.nombre,
        fechaCreacion = fechaConvertida,
        idUsuarioFK = this.usuarioId // O this.idUsuarioFk según tu dominio
    )
}

fun GraficoEntity.toDomain(): Grafico {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return Grafico(
        id = this.idGrafico,
        nombre = this.nombre,
        fechaCreacion = formatter.format(this.fechaCreacion),
        usuarioId = this.idUsuarioFK
    )
}

fun Grafico.toDto(): GraficoDto {
    val formatoEntrada = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val formatoSalidaISO = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.getDefault())

    val fechaDate = try {
        formatoEntrada.parse(this.fechaCreacion) ?: Date()
    } catch (e: Exception) { Date() }

    return GraficoDto(
        idGrafico = this.id,
        nombre = this.nombre,
        fechaCreacion = formatoSalidaISO.format(fechaDate), // Formato para Supabase
        idUsuarioFk = this.usuarioId
    )
}


//Mappers para la sincronizacion con la nube.

fun GraficoDto.toEntity(): GraficoEntity {
    // Supabase suele enviar las fechas en formato ISO (con T y Z)
    val formatoISO = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    val fechaConvertida = try {
        // Intentamos parsear la fecha que viene de la nube
        formatoISO.parse(this.fechaCreacion) ?: Date()
    } catch (e: Exception) {
        Date() // Si falla, ponemos la fecha actual
    }

    return GraficoEntity(
        idGrafico = this.idGrafico,
        nombre = this.nombre,
        fechaCreacion = fechaConvertida,
        idUsuarioFK = this.idUsuarioFk
    )
}

fun ImporteDto.toEntity(): ImporteEntity {
    // 1. Traducción de la fecha de la nube (String ISO) a Date de Room
    val formatoISO = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    val fechaConvertida = try {
        this.fecha?.let { formatoISO.parse(it) } ?: Date()
    } catch (e: Exception) {
        Date()
    }
    val categoriaOficial = try {
        TransactionCategory.valueOf(this.categoria.uppercase())
    } catch (e: Exception) {
        TransactionCategory.OTROS
    }
    return ImporteEntity(
        idImporte = this.idImporte,    // ID que viene de Supabase
        concepto = this.concepto,
        fechaCreacion = fechaConvertida,
        valorImporte = this.importe,
        graficoId = this.idGraficoFk,
        categoria = categoriaOficial
)
}