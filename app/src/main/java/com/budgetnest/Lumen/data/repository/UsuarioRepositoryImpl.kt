package com.budgetnest.Lumen.data.repository

import com.budgetnest.Lumen.data.local.dao.UsuarioDao
import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import com.budgetnest.Lumen.domain.model.AppError
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.UsuarioRepository

class UsuarioRepositoryImpl(
    private val usuarioDao: UsuarioDao
) : UsuarioRepository {

    override suspend fun validarUsuario(nombre: String, pass: String): Resource<UsuarioEntity> {
        return try {
            val usuario = usuarioDao.login(nombre, pass)

            android.util.Log.d("LUMEN_DB", "Espacio libre detectado. Buscando a: $nombre")

            if (usuario != null) {
                Resource.Success(usuario)
            } else {
                Resource.Error(AppError.NotFound)
            }
        } catch (e: Exception) {
            Resource.Error(AppError.Unknown(e.message ?: "Error en la base de datos"))
        }
    }
}