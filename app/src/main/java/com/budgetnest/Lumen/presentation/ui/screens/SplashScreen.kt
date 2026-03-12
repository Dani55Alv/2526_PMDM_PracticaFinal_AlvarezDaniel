package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.navigation.LocalNavStack
import com.budgetnest.Lumen.presentation.viewmodel.SplashViewModel
import com.budgetnest.Lumen.presentation.viewmodel.SplashViewModelFactory
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToLogin: () -> Unit = {}, //Para poder navegar
                 onNavigateToHome: () -> Unit = {},
    // 1. Integramos el ViewModel con su Factory
    viewModel: SplashViewModel = viewModel(
        factory = SplashViewModelFactory(LocalContext.current)
    )
) {
    // 2. Obtenemos el acceso a la navegación
    val navStack = LocalNavStack.current

    // 3. Observamos el estado de sesión desde el DataStore a través del ViewModel
    val isLoggedIn by viewModel.isUserLoggedIn.collectAsState()

    // 4. Lógica de decisión de navegación
    LaunchedEffect(Unit) {
        delay(2000) // Mostrar el logo de Lumen durante 2 segundos

        navStack.clear() // Limpiamos el Splash del historial

        if (isLoggedIn) {
            onNavigateToHome() // Esto ejecutará lo que definiste en el NavHost
        } else {
            onNavigateToLogin() // Esto ejecutará lo que definiste en el NavHost
        }
    }

    // UI del Splash Screen
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B111D)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_lumen),
            contentDescription = "Logo de la aplicación",
            modifier = Modifier.size(250.dp)
        )
    }
}