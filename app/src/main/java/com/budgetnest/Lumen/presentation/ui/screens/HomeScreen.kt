package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.navigation.LocalNavStack
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.SessionManagerImpl
import com.budgetnest.Lumen.R

// 1. IMPORTANTE: Importar el SessionManager y Coroutines
import kotlinx.coroutines.launch

// Clase de datos para los items del BottomBar
data class BottomNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: AppRoutes
)

@Composable
fun HomeScreen() {
    // Para logout
    val context = LocalContext.current
    val navStack = LocalNavStack.current
    val scope = rememberCoroutineScope() // Necesario para llamar a funciones suspend

    // 2. Instanciamos el SessionManager para poder borrar la sesión
    val sessionManager = remember { SessionManagerImpl(context) }

    var selectedItem by remember { mutableIntStateOf(0) }

    val items = listOf(
        BottomNavItem(stringResource(R.string.home_nav_home), Icons.Filled.Home, AppRoutes.Home),
        BottomNavItem(stringResource(R.string.home_nav_library), Icons.Filled.Favorite, AppRoutes.Graficos),
        BottomNavItem(stringResource(R.string.home_nav_profile), Icons.Filled.Person, AppRoutes.Profile)
    )


    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            when (item.route) {
                                AppRoutes.Graficos -> navStack.add(AppRoutes.Graficos)
                                AppRoutes.Profile -> navStack.add(AppRoutes.Profile)
                                else -> {}
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(MaterialTheme.Dimens.paddingMedium)
        ) {
            // Contenido central
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = stringResource(R.string.home_welcome_title),
                style = MaterialTheme.typography.headlineMedium
            )

            // 3. BOTÓN DE LOGOUT (Se integra al fondo del contenido)
            Button(
                onClick = {
                    scope.launch {
                        // 1. Limpiar sesión en DataStore
                        sessionManager.clearSession()

                        // 2. Limpiar historial de navegación
                        navStack.clear()

                        // 3. Navegar a Login
                        navStack.add(AppRoutes.Login)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter) // Lo pegamos abajo
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red.copy(alpha = 0.8f),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = stringResource(R.string.home_logout_button),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}