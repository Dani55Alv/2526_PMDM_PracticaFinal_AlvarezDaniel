package com.budgetnest.Lumen.domain.model

sealed class AppError {

    /**
     *  Error de red
     *
     * Ocurre cuando:
     * - No hay conexión a Internet
     * - Timeout de la petición
     * - Error del servidor (5xx)
     *
     * @param message Descripción del error
     *
     * Ejemplo de uso:
     * ```
     * when (error) {
     *     is AppError.NetworkError -> {
     *         showSnackbar("Check your internet connection")
     *     }
     * }
     * ```
     */
    data class NetworkError(val message: String) : AppError()

    /**
     *  Error de base de datos
     *
     * Ocurre cuando:
     * - No se puede acceder a la base de datos
     * - Datos corruptos
     * - Falta de espacio en disco
     *
     * @param message Descripción del error
     */
    data class DatabaseError(val message: String) : AppError()

    /**
     *  Recurso no encontrado (404)
     *
     * Ocurre cuando:
     * - El juego con ID especificado no existe
     * - La búsqueda no tiene resultados
     * - La categoría no tiene juegos
     *
     * Ejemplo de uso:
     * ```
     * when (error) {
     *     is AppError.NotFound -> {
     *         showEmptyState("No games found")
     *     }
     * }
     * ```
     */
    data object NotFound : AppError()

    /**
     *  No autorizado (401/403)
     *
     * Ocurre cuando:
     * - El usuario no tiene sesión activa
     * - El token de autenticación expiró
     * - No tiene permisos para la operación
     *
     * Ejemplo de uso:
     * ```
     * when (error) {
     *     is AppError.Unauthorized -> {
     *         navigateToLogin()
     *     }
     * }
     * ```
     */
    data object Unauthorized : AppError()

    /**
     * ⚠️ Error de validación
     *
     * Ocurre cuando:
     * - Query de búsqueda inválido
     * - Parámetros fuera de rango
     * - Formato de datos incorrecto
     *
     * @param message Descripción del error de validación
     *
     * Ejemplo de uso:
     * ```
     * when (error) {
     *     is AppError.ValidationError -> {
     *         showError(error.message)
     *     }
     * }
     * ```
     */
    data class ValidationError(val message: String) : AppError()

    /**
     * ❓ Error desconocido
     *
     * Ocurre cuando:
     * - Excepción no prevista
     * - Error sin categoría específica
     *
     * @param message Descripción del error
     *
     * Ejemplo de uso:
     * ```
     * when (error) {
     *     is AppError.Unknown -> {
     *         logError(error.message)
     *         showGenericError()
     *     }
     * }
     * ```
     */
    data class Unknown(val message: String) : AppError()
}