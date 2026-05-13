//Rutas ( La ruta de la carpeta donde vive el .kt que la esta usando)
package com.budgetnest.Lumen.presentation.ui.navigation


// presentation/ui/navigation/AppRoutes.kt
import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey


@Serializable
sealed interface AppRoutes : NavKey {
    @Serializable data object Splash : AppRoutes
    @Serializable data object Onboarding : AppRoutes
    @Serializable data object Login : AppRoutes
    @Serializable data object Register : AppRoutes
    @Serializable data object Home : AppRoutes
    @Serializable data object Graficos : AppRoutes
    @Serializable data object Profile : AppRoutes
    @Serializable data class Detail(val gameId: Int) : AppRoutes
}