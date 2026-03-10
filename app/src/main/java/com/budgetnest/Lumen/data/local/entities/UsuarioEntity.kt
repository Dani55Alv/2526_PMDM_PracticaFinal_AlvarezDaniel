package com.budgetnest.Lumen.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuario") // Asegúrate que es "usuario" y no "usuarios"
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "ID_usuario")
    val idUsuario: Int = 0, // Cambiamos a Int? para ser más compatible con INTEGER de SQLite
    @ColumnInfo(name = "Nombre_usuario") val nombreUsuario: String, // Coincide con tu .schema

    @ColumnInfo(name = "Password") val password: String, // Coincide con tu .schema

    @ColumnInfo(name = "Correo") val email: String // Coincide con tu .schema
)