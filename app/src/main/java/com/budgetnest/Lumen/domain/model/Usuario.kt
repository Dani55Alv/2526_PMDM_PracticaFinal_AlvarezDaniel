package com.budgetnest.Lumen.domain.model

/**
 * Modelo de dominio que representa a un usuario de la aplicación.
 * * @property id ID único del usuario (0 por defecto si aún no se ha guardado en BD).
 * @property nombreUsuario El nombre o alias del usuario.
 * @property password La contraseña del usuario para iniciar sesión.
 * @property email El correo electrónico de contacto o registro.
 */
data class Usuario(
    val id: Int = 0,
    val nombreUsuario: String,
    val password: String,
    val email: String
)