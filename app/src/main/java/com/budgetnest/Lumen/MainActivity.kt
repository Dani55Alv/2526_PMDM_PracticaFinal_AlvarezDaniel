package com.budgetnest.Lumen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen // 👈 Importante
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.presentation.ui.navigation.AppNavigation
import com.budgetnest.Lumen.presentation.ui.theme.LumenTheme
import org.koin.compose.KoinContext
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 🚀 1. INSTALAMOS EL SPLASH ANTES DE SUPER.ONCREATE
        // Esto lee el tema "Theme.App.Starting" que pusimos en el Manifest
        installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // 2. Iniciamos Koin
            KoinContext {
                // 3. Inyectamos tu DataStore (SessionManager)
                val sessionManager: SessionManager = koinInject()

                // 4. Escuchamos el tema seleccionado (0=Sistema, 1=Claro, 2=Oscuro)
                val themeMode by sessionManager.getThemeMode().collectAsState(initial = 0)

                // 5. Decidimos qué boolean enviarle al Tema
                val isDark = when(themeMode) {
                    1 -> false // Forzar Claro
                    2 -> true  // Forzar Oscuro
                    else -> isSystemInDarkTheme() // Seguir al móvil (Sistema)
                }

                // 6. Aplicamos el tema
                LumenTheme(darkTheme = isDark) {
                    AppNavigation()
                }
            }
        }
    }
}