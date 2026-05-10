package com.budgetnest.Lumen.data.local.Mappers

import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.data.remote.dto.ImporteDto // Asegúrate de que esta ruta sea la correcta
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- 1. Mapper para ROOM: Dominio -> Entity (Local) ---
import com.budgetnest.Lumen.data.remote.dto.UsuarioDto
import com.budgetnest.Lumen.domain.model.Usuario

fun Usuario.toEntity(): UsuarioEntity {
    return UsuarioEntity(
        idUsuario = this.id, // O this.idUsuario según tu dominio
        nombreUsuario = this.nombreUsuario,
        password = this.password,
        email = this.email
    )
}

fun UsuarioEntity.toDomain(): Usuario {
    return Usuario(
        id = this.idUsuario,
        nombreUsuario = this.nombreUsuario,
        password = this.password,
        email = this.email
    )
}

fun Usuario.toDto(): UsuarioDto {
    return UsuarioDto(
        idUsuario = this.id,
        nombreUsuario = this.nombreUsuario,
        password = this.password,
        email = this.email
    )
}