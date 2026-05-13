package com.budgetnest.Lumen.data.local.Mappers

import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import com.budgetnest.Lumen.data.remote.dto.UsuarioDto
import com.budgetnest.Lumen.domain.model.Usuario

fun Usuario.toEntity(): UsuarioEntity {
    return UsuarioEntity(
        idUsuario = this.id,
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