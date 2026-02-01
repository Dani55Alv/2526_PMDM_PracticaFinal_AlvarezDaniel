package com.budgetnest.Lumen.presentation.ui.navigation


import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.material3.Text
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes.kt.AppRoutes

//Navegacion basica home clave e id. Pero ya estan integrados en appRoutes.kt
//data object Home : AppRoutes
//data class Detail(val gameId: Int)

// ESTO ES LO QUE HACE AppRoutes pero en formato más basico es decir no es una interfaz que se aplica
// en NavGraph.
@Composable
fun BasicNavigationWrapper() {
    // La "pila" o backstack que mencionaste en tu esquema
    val backStack = remember { mutableStateListOf<Any>(AppRoutes.Splash) } //Slapsh pantalla de bienvenida.

    NavDisplay(
        backStack = backStack,
        // Lógica para volver atrás: eliminamos el último elemento de la pila
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                // El "traductor" (entryProvider) en acción
                is AppRoutes.Splash -> NavEntry(key) {
                    Text(text = "Pantalla Splash")
                }
                is AppRoutes.Login -> NavEntry(key) {
                    // Aquí llamarías a tu LoginScreen()
                    Text(text = "Pantalla de Inicio de Sesión")
                }
                is AppRoutes.Home -> NavEntry(key) {
                    Text(text = "Dashboard Principal (Lumen)")
                }
                is AppRoutes.Detail -> NavEntry(key) {
                    Text(text = "Detalle del elemento: ${key.gameId}")
                }
                // Caso por defecto en caso de error
                else -> NavEntry(Unit) {
                    Text(text = "Error: Ruta no encontrada :(")
                }
            }
        }
    )
}