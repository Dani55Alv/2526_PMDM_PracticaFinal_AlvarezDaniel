package com.budgetnest.Lumen.presentation.ui.navigation


import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.screens.DetailScreen
import com.budgetnest.Lumen.presentation.ui.screens.GraficosScreen
// Importamos tus pantallas reales de Lumen
//import com.budgetnest.Lumen.presentation.ui.screens.DetailScreen
import com.budgetnest.Lumen.presentation.ui.screens.HomeScreen
//import com.budgetnest.Lumen.presentation.ui.screens.LibraryScreen
import com.budgetnest.Lumen.presentation.ui.screens.LoginScreen
import com.budgetnest.Lumen.presentation.ui.screens.ProfileScreen
import com.budgetnest.Lumen.presentation.ui.screens.RegisterScreen
//import com.budgetnest.Lumen.presentation.ui.screens.ProfileScreen
//import com.budgetnest.Lumen.presentation.ui.screens.RegisterScreen
import com.budgetnest.Lumen.presentation.ui.screens.SplashScreen

// El túnel para que cualquier botón pueda usar el backStack
val LocalNavStack = staticCompositionLocalOf<MutableList<NavKey>> {
    error("No se ha proporcionado el BackStack.")
}

@Composable
fun AppNavigation() {
    // Iniciamos en Splash para cargar los datos de Lumen
    val backStack = rememberNavBackStack(AppRoutes.Splash)

    // Proveemos el historial a toda la aplicación
    CompositionLocalProvider(LocalNavStack provides backStack) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {

                // 1. Pantalla de Bienvenida (splash)
                entry(AppRoutes.Splash) {
                    val navStack = LocalNavStack.current

                    SplashScreen(onNavigateToLogin = {
                        navStack.clear()
                        navStack.add(AppRoutes.Login)  },
                        onNavigateToHome = {
                            navStack.clear()
                            navStack.add(AppRoutes.Home)
                        }
                    )
                }

                // 2. Pantalla de Inicio de Sesión
                entry(AppRoutes.Login) {
                   // val navStack = LocalNavStack.current

                    LoginScreen(

                        onNavigateToRegister = {
                            //Aqui se implementa la "ida" del login al registro, añadiendo la ruta a la pagina de registro

                            backStack.add(AppRoutes.Register) //NO se limpia por si el usuario quiere ir el registro en el inicio.
                        },

                        onLoginSuccess = {
                            backStack.clear()
                            backStack.add(AppRoutes.Home)
                        }

                    )
                }

                // 3. Pantalla de Registro
                entry(AppRoutes.Register) {
                    val navStack = LocalNavStack.current
                    RegisterScreen(
                        onRegisterSuccess = {
                            navStack.clear()
                            navStack.add(AppRoutes.Home)  // 👈 Ir a Home tras registro
                        },
                        onNavigateToLogin = {
                            navStack.removeLastOrNull()
                            navStack.add(AppRoutes.Login) // 👈 Volver a Login
                        }
                    )
                }

                // 4. Dashboard Principal (Gastos/Ingresos)
                entry(AppRoutes.Home) {
                    HomeScreen()
                }

                // 5. Biblioteca o historial de movimientos
                entry(AppRoutes.Graficos) {
                    GraficosScreen()
                }

                // 6. Perfil del usuario maduro
                entry(AppRoutes.Profile) {
                    ProfileScreen()
                }

                // 7. Detalle de un movimiento específico
                entry<AppRoutes.Detail> { route ->
                    DetailScreen(route.gameId)
                }


            }
        )
    }
}