package com.budgetnest.Lumen.presentation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext // Importante para el Contexto
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.budgetnest.Lumen.LumenApp
import com.budgetnest.Lumen.data.local.SessionManagerImpl
import com.budgetnest.Lumen.data.repository.AuthFakeRepositoryImpl
import com.budgetnest.Lumen.presentation.ui.screens.*
import com.budgetnest.Lumen.presentation.viewmodel.LoginViewModel
import com.budgetnest.Lumen.presentation.viewmodel.LoginViewModelFactory
import org.koin.androidx.compose.koinViewModel
import com.budgetnest.Lumen.presentation.viewmodel.RegisterViewModel
// 1. El túnel para que cualquier botón pueda usar el backStack
val LocalNavStack = staticCompositionLocalOf<MutableList<NavKey>> {
    error("No se ha proporcionado el BackStack.")
}
@Composable
fun AppNavigation() {
    // 2. OBTENER CONTEXTO Y RECURSOS AQUÍ DENTRO
    // 2. CONFIGURACIÓN DE NAVEGACIÓN



    // 4. CONFIGURACIÓN DE NAVEGACIÓN
    val backStack = rememberNavBackStack(AppRoutes.Splash)
    //val backStack = rememberNavBackStack(AppRoutes.Login)
    CompositionLocalProvider(LocalNavStack provides backStack) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {

                // Pantalla Splash
                entry(AppRoutes.Splash) {
                    SplashScreen(
                        onNavigateToLogin = {
                            backStack.clear()
                            backStack.add(AppRoutes.Login)
                        },
                        onNavigateToHome = {
                            backStack.clear()
                            backStack.add(AppRoutes.Home)
                        }
                    )
                }

                // Pantalla Login
                entry(AppRoutes.Login) {
                    // Obtenemos el ViewModel aquí dentro usando la factory
                    val loginViewModel: LoginViewModel = koinViewModel()
                    LoginScreen(
                        // Pásale el viewModel si tu LoginScreen lo requiere
                        viewModel = loginViewModel,
                        onNavigateToRegister = {
                            backStack.add(AppRoutes.Register)
                        },
                        onLoginSuccess = {
                            backStack.clear()
                            backStack.add(AppRoutes.Home)
                        }
                    )
                }

                // Pantalla Registro
                entry(AppRoutes.Register) {
                    val registerViewModel: RegisterViewModel = koinViewModel()
                    RegisterScreen(
                        onRegisterSuccess = {
                            backStack.clear()
                            backStack.add(AppRoutes.Home)
                        },
                        onNavigateToLogin = {
                            backStack.removeLastOrNull()
                            backStack.add(AppRoutes.Login)
                        }
                    )
                }

                entry(AppRoutes.Home) { HomeScreen() }
                entry(AppRoutes.Graficos) { GraficosScreen() }
                entry(AppRoutes.Profile) { ProfileScreen() }
                entry<AppRoutes.Detail> { route -> DetailScreen(route.gameId) }
            }
        )
    }
}