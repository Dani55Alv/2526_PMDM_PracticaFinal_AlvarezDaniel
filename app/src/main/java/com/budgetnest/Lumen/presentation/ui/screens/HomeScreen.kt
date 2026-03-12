package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

    // Observamos los estados
    val nombre by viewModel.userName.collectAsState()
    val balanceResource by viewModel.balanceState.collectAsState()
    val dialogState by viewModel.dialogState.collectAsState()
    val ingresoDialogState by viewModel.ingresoDialogState.collectAsState()

    // --- DIÁLOGO PARA AÑADIR GASTO ---
    if (dialogState.isShowing) {
        val nombreCategoria = dialogState.categoria?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: ""
        AlertDialog(
            onDismissRequest = { viewModel.cerrarDialogo() },
            title = {
                Text(
                    text = stringResource(R.string.home_dialogo_gasto_titulo, nombreCategoria),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    Text(stringResource(R.string.home_dialogo_gasto_instruccion))
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = dialogState.monto,
                        onValueChange = { viewModel.onMontoChanged(it) },
                        placeholder = { Text(stringResource(R.string.home_dialogo_placeholder_monto)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmarGasto() },
                    enabled = dialogState.monto.isNotEmpty()
                ) {
                    Text(stringResource(R.string.home_dialogo_btn_guardar))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cerrarDialogo() }) {
                    Text(stringResource(R.string.home_dialogo_btn_cancelar))
                }
            }
        )
    }

    // --- DIÁLOGO PARA AÑADIR INGRESO ---
    if (ingresoDialogState.isShowing) {
        AlertDialog(
            onDismissRequest = { viewModel.cerrarDialogoIngreso() },
            title = {
                Text(stringResource(R.string.home_dialogo_ingreso_titulo), style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Column {
                    Text(stringResource(R.string.home_dialogo_ingreso_instruccion))
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = ingresoDialogState.concepto,
                        onValueChange = { viewModel.onConceptoIngresoChanged(it) },
                        placeholder = { Text(stringResource(R.string.home_dialogo_ingreso_placeholder_concepto)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = ingresoDialogState.monto,
                        onValueChange = { viewModel.onMontoIngresoChanged(it) },
                        placeholder = { Text(stringResource(R.string.home_dialogo_placeholder_monto)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmarIngreso() },
                    enabled = ingresoDialogState.monto.isNotEmpty()
                ) {
                    Text(stringResource(R.string.home_dialogo_ingreso_btn_guardar))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cerrarDialogoIngreso() }) {
                    Text(stringResource(R.string.home_dialogo_btn_cancelar))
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
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.abrirDialogoIngreso() },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Filled.TrendingUp,
                        contentDescription = stringResource(R.string.home_fab_add_ingreso_desc)
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.home_fab_add_ingreso_desc),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            )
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
                text = stringResource(R.string.home_saludo, nombre),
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
                        text = stringResource(R.string.home_balance_titulo),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    when (val resource = balanceResource) {
                        is Resource.Loading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp).padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        is Resource.Success -> {
                            Text(
                                text = stringResource(R.string.home_balance_format, resource.data.toString()),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        is Resource.Error -> {
                            Text(
                                text = stringResource(R.string.home_balance_error),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- SECCIÓN CATEGORÍAS IMPORTES ---
            Text(
                text = stringResource(R.string.home_seccion_categorias),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CategoriaImporte(
                    symbol = stringResource(R.string.home_categoria_gimnasio),
                    iconRes = R.drawable.gym,
                    onClick = { viewModel.abrirDialogo(TransactionCategory.GYM) }
                )
                CategoriaImporte(
                    symbol = stringResource(R.string.home_categoria_restaurante),
                    iconRes = R.drawable.restaurante,
                    onClick = { viewModel.abrirDialogo(TransactionCategory.RESTAURANT) }
                )
                CategoriaImporte(
                    symbol = stringResource(R.string.home_categoria_mercado),
                    iconRes = R.drawable.supermercado,
                    onClick = { viewModel.abrirDialogo(TransactionCategory.SUPERMARKET) }
                )
                CategoriaImporte(
                    symbol = stringResource(R.string.home_categoria_ocio),
                    iconRes = R.drawable.ocio,
                    onClick = { viewModel.abrirDialogo(TransactionCategory.LEISURE) }
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun CategoriaImporte(
    symbol: String,
    iconRes: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.width(160.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier.size(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = symbol,
                    modifier = Modifier.size(100.dp).clip(RoundedCornerShape(16.dp))
                )
            }
        }
    }
}