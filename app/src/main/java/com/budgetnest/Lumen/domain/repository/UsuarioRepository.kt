package com.budgetnest.Lumen.domain.repository

import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import com.budgetnest.Lumen.domain.model.Resource

interface UsuarioRepository {
    suspend fun validarUsuario(nombre: String, pass: String): Resource<UsuarioEntity>
}