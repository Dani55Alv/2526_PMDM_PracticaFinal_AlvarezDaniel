package com.budgetnest.Lumen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.presentation.ui.navigation.AppNavigation
import com.budgetnest.Lumen.presentation.ui.theme.LumenTheme
import org.koin.compose.KoinContext
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // 1. Iniciamos Koin primero
            KoinContext {
                // 2. Inyectamos tu DataStore (SessionManager)
                val sessionManager: SessionManager = koinInject()

                // 3. Escuchamos el tema seleccionado (0=Sistema, 1=Claro, 2=Oscuro)
                val themeMode by sessionManager.getThemeMode().collectAsState(initial = 0)

                // 4. Decidimos qué boolean enviarle al Tema
                val isDark = when(themeMode) {
                    1 -> false // Forzar Claro
                    2 -> true  // Forzar Oscuro
                    else -> isSystemInDarkTheme() // Seguir al móvil (Sistema)
                }

                // 5. Aplicamos el tema
                LumenTheme(darkTheme = isDark) {
                    AppNavigation()
                }
            }
        }
    }
}