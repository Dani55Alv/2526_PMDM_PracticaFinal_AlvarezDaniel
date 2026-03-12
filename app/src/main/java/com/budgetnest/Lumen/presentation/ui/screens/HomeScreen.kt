package com.budgetnest.Lumen.presentation.ui.screens

import android.R.attr.onClick
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.model.TransactionCategory
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.navigation.LocalNavStack
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.presentation.viewmodel.HomeViewModel
import org.koin.androidx.compose.koinViewModel

// Clase de datos para los items del BottomBar
data class BottomNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: AppRoutes
)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel()
) {
    val navStack = LocalNavStack.current

    // 3. Observamos los estados
    val nombre by viewModel.userName.collectAsState()
    val balanceResource by viewModel.balanceState.collectAsState()

    val dialogState by viewModel.dialogState.collectAsState()

// 2. Si el estado dice que hay que mostrarlo...
    if (dialogState.isShowing) {
        AlertDialog(
            onDismissRequest = { viewModel.cerrarDialogo() },
            title = {
                Text(
                    text = "Nuevo gasto: ${dialogState.categoria?.name?.lowercase()?.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    Text("Introduce el importe:")
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = dialogState.monto,
                        onValueChange = { viewModel.onMontoChanged(it) },
                        placeholder = { Text("0.00 €") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmarGasto() },
                    enabled = dialogState.monto.isNotEmpty() // Solo se activa si hay texto
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cerrarDialogo() }) {
                    Text("Cancelar")
                }
            }
        )
    }
    var selectedItem by remember { mutableIntStateOf(0) }

    val items = listOf(
        BottomNavItem(stringResource(R.string.home_nav_home), Icons.Filled.Home, AppRoutes.Home),
        BottomNavItem(stringResource(R.string.home_nav_library), Icons.Filled.BarChart, AppRoutes.Graficos),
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
                text = "Hola, $nombre 👋",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(MaterialTheme.Dimens.medium))

            // --- TARJETA DE BALANCE DINÁMICA ---
            Card(
                modifier = Modifier.fillMaxWidth()
               ,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(MaterialTheme.Dimens.medium)
            ) {
                Column(modifier = Modifier.padding(MaterialTheme.Dimens.paddingMedium)) {
                    Text(
                        text = "Balance Actual",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary // 👈 Arreglado
                    )

                    // Lógica para reflejar el estado real de Room
                    when (val resource = balanceResource) {
                        is Resource.Loading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp).padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.primary // 👈 Arreglado
                            )
                        }
                        is Resource.Success -> {
                            Text(
                                text = "${resource.data} €",
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer // 👈 Arreglado y adaptativo
                            )
                        }
                        is Resource.Error -> {
                            Text(
                                text = "Error de conexión",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- NUEVA SECCIÓN: CATEGOORIA IMPORTES---
            Text(
                text = "Creacion de importes por categoria",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Fila con scroll horizontal para las tarjetas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CategoriaImporte(
                    symbol = "Gimnasio",
                    iconRes = R.drawable.gym,
                    onClick = { viewModel.abrirDialogo(TransactionCategory.GYM) }
                )
                CategoriaImporte(
                    symbol = "Restaurante",
                    iconRes = R.drawable.restaurante,
                    onClick = { viewModel.abrirDialogo(TransactionCategory.RESTAURANT) }
                )
                CategoriaImporte(
                    symbol = "Mercado",
                    iconRes = R.drawable.supermercado,
                    onClick = { viewModel.abrirDialogo(TransactionCategory.SUPERMARKET) }
                )
                CategoriaImporte(
                    symbol = "Ocio",
                    iconRes = R.drawable.ocio,
                    onClick = { viewModel.abrirDialogo(TransactionCategory.IEISURE) } // O LEISURE según tu Enum
                )
            }
            Spacer(modifier = Modifier.weight(1f))

            // --- BOTÓN CERRAR SESIÓN ---
            Button(
                onClick = {
                    viewModel.logout {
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
                ),
                shape = RoundedCornerShape(MaterialTheme.Dimens.small)
            ) {
                Text(
                    text = stringResource(R.string.home_logout_button),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

// --- COMPONENTE VISUAL PARA LAS TARJETAS CRYPTO ---
@Composable
fun CategoriaImporte(
    symbol: String,
    iconRes: Int, // ID de la imagen (ej: R.drawable.gym)
    onClick: () -> Unit // 1. Agregamos el parámetro de acción
) {
    Card(
        modifier = Modifier.width(160.dp) .clickable { onClick() }, // Mantenemos el ancho para el scroll horizontal
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            // ✅ Centramos todo el contenido horizontalmente
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. EL TEXTO DEL SÍMBOLO (Arriba)
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp)) // Espacio entre texto e imagen

            // 2. LA IMAGEN (Grande y Debajo)
            Box(
                modifier = Modifier
                    .size(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = symbol,
                    modifier = Modifier.size(100.dp).clip(RoundedCornerShape(16.dp)),
                    // ✅ Asegura que la imagen se ajuste bien sin deformarse
                )
            }

            // ... resto de tu código (puedes borrar los Spacers y Rows vacíos que tenías abajo)
        }
    }
}