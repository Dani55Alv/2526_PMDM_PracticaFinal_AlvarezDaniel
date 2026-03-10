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
            // Buscamos al usuario "Daniel" con su "pass123"
            val usuario = usuarioDao.login(nombre, pass)

            //Mensaje de debugeo
            android.util.Log.d("LUMEN_DB", "Espacio libre detectado. Buscando a: $nombre")

            if (usuario != null) {
                Resource.Success(usuario)
            } else {
                // Si no coincide, devolvemos un error de "No encontrado"
                Resource.Error(AppError.NotFound)
            }
        } catch (e: Exception) {
            Resource.Error(AppError.Unknown(e.message ?: "Error en la base de datos"))
        }
    }
}