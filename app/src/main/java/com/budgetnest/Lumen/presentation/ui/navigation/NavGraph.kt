package com.budgetnest.Lumen.presentation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.budgetnest.Lumen.data.local.SessionManager
import org.koin.core.context.GlobalContext
import com.budgetnest.Lumen.presentation.ui.screens.*
import com.budgetnest.Lumen.presentation.viewmodel.RegisterViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

val LocalNavStack = staticCompositionLocalOf<MutableList<NavKey>> {
    error("No se ha proporcionado el BackStack.")
}

@Composable
fun AppNavigation() {
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(AppRoutes.Splash)

    CompositionLocalProvider(LocalNavStack provides backStack) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {

                // ── SPLASH ───────────────────────────────────────────────────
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

                // ── ONBOARDING ───────────────────────────────────────────────
                // Solo se llega aquí desde Login o Register, nunca desde Splash
                entry(AppRoutes.Onboarding) {
                    OnboardingScreen(
                        onFinish = {
                            backStack.clear()
                            backStack.add(AppRoutes.Home)
                        }
                    )
                }

                // ── LOGIN ────────────────────────────────────────────────────
                entry(AppRoutes.Login) {
                    LoginScreen(
                        onNavigateToRegister = {
                            backStack.add(AppRoutes.Register)
                        },
                        onLoginSuccess = {
                            scope.launch {
                                val sessionManager = GlobalContext.get().get<SessionManager>()
                                val seen = sessionManager.hasSeenOnboarding().first()
                                println("DEBUG_ONBOARDING: seen = $seen")  // 👈
                                backStack.clear()
                                if (!seen) backStack.add(AppRoutes.Onboarding)
                                else backStack.add(AppRoutes.Home)
                            }
                        }
                    )
                }

                // ── REGISTER ─────────────────────────────────────────────────
                entry(AppRoutes.Register) {
                    val registerViewModel: RegisterViewModel = koinViewModel()
                    RegisterScreen(
                        onRegisterSuccess = {
                            scope.launch {
                                val sessionManager = GlobalContext.get().get<SessionManager>()
                                val seen = sessionManager.hasSeenOnboarding().first()
                                backStack.clear()
                                if (!seen) backStack.add(AppRoutes.Onboarding)
                                else backStack.add(AppRoutes.Home)
                            }
                        },
                        onNavigateToLogin = {
                            backStack.removeLastOrNull()
                            backStack.add(AppRoutes.Login)
                        }
                    )
                }

                // ── MAIN SCREENS ─────────────────────────────────────────────
                entry(AppRoutes.Home)     { HomeScreen() }
                entry(AppRoutes.Graficos) { GraficosScreen() }
                entry(AppRoutes.Profile)  { ProfileScreen() }
                entry<AppRoutes.Detail>   { route -> DetailScreen(route.gameId) }
            }
        )
    }
}