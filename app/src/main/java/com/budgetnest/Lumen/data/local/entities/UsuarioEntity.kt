package com.budgetnest.Lumen.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuario") // En el PC está en singular "usuario"
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "ID_usuario") val idUsuario: Int = 0,
    @ColumnInfo(name = "Nombre_usuario") val nombreUsuario: String,
    @ColumnInfo(name = "Password") val password: String,
    @ColumnInfo(name = "Correo") val email: String // Mapeamos Correo a email
)