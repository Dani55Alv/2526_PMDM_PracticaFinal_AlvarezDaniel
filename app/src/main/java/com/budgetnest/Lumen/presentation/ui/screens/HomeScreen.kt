package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.data.local.SessionManagerImpl
import com.budgetnest.Lumen.data.repository.MockImporteRepositoryImpl
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.navigation.LocalNavStack
import com.budgetnest.Lumen.presentation.ui.theme.Black
import com.budgetnest.Lumen.presentation.ui.theme.BlueLightPrimary
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.presentation.viewmodel.HomeViewModel
import com.budgetnest.Lumen.presentation.viewmodel.HomeViewModelFactory
import kotlinx.coroutines.launch

// Clase de datos para los items del BottomBar
data class BottomNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: AppRoutes
)

@Composable
fun HomeScreen() { // 👈 CORREGIDO: Parámetros limpios.

    val context = LocalContext.current
    val navStack = LocalNavStack.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManagerImpl(context) }

    // 1. Creamos el repositorio aquí dentro pasándole tu base de datos Room real
    val repository = remember {
        MockImporteRepositoryImpl(
            importeDao = com.budgetnest.Lumen.LumenApp.database.importeDao()
        )
    }

    // 2. Inicializamos el ViewModel con tu Factory y el repo
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(repository)
    )

    // 3. Observamos los estados
    val balanceResource by viewModel.balanceState.collectAsState()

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(MaterialTheme.Dimens.paddingMedium),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Hola, Usuario 👋",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(MaterialTheme.Dimens.medium))

            // --- TARJETA DE BALANCE DINÁMICA ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(MaterialTheme.Dimens.medium)
            ) {
                Column(modifier = Modifier.padding(MaterialTheme.Dimens.paddingMedium)) {
                    Text(
                        text = "Balance Actual",
                        style = MaterialTheme.typography.titleSmall,
                        color = BlueLightPrimary
                    )

                    // Lógica para reflejar el estado real de Room
                    when (val resource = balanceResource) {
                        is Resource.Loading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp).padding(top = 8.dp),
                                color = BlueLightPrimary
                            )
                        }
                        is Resource.Success -> {
                            Text(
                                text = "${resource.data} €",
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Black
                            )
                        }
                        is Resource.Error -> {
                            Text(
                                text = "Error de conexión",
                                color = Color.Red,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    scope.launch {
                        sessionManager.clearSession()
                        navStack.clear()
                        navStack.add(AppRoutes.Login)
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue.copy(alpha = 0.8f),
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