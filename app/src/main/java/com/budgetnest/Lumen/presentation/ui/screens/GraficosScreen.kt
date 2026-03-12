package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.navigation.LocalNavStack
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.presentation.viewmodel.GraficosViewModel

// IMPORTS DE VICO
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries

import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun GraficosScreen(
    viewModel: GraficosViewModel = koinViewModel()
) {
    val navStack = LocalNavStack.current
    var selectedItem by remember { mutableIntStateOf(1) }

    val state by viewModel.importesState.collectAsStateWithLifecycle()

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
                            if (item.route != AppRoutes.Graficos) {
                                navStack.add(item.route)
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
                .padding(horizontal = MaterialTheme.Dimens.paddingMedium)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.graficos_titulo),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (val resource = state) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is Resource.Error -> {
                    Text(
                        text = stringResource(R.string.graficos_error, resource.error.toString()),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is Resource.Success -> {
                    val datos = resource.data

                    if (datos.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.graficos_estado_vacio),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    } else {
                        val textosEjeX = datos.map { formatearFechaCorta(it.fechaCreacion) }
                        val modelProducer = remember { CartesianChartModelProducer() }

                        LaunchedEffect(datos) {
                            modelProducer.runTransaction {
                                lineSeries { series(datos.map { it.valorImporte }) }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {

                            // --- TARJETA DEL GRÁFICO (SIEMPRE EN MODO CLARO) ---
                            item {
                                // 🚀 MAGIA AQUÍ: Forzamos que todo lo de dentro use la paleta de colores clara
                                MaterialTheme(colorScheme = lightColorScheme()) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                        shape = RoundedCornerShape(16.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = stringResource(R.string.graficos_evolucion_saldo),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))

                                            CartesianChartHost(
                                                chart = rememberCartesianChart(
                                                    rememberLineCartesianLayer(),
                                                    startAxis = rememberStartAxis(
                                                        valueFormatter = { value, _, _ -> "%.0f €".format(value) }
                                                    ),
                                                    bottomAxis = rememberBottomAxis(
                                                        valueFormatter = { value, _, _ ->
                                                            val index = value.toInt()
                                                            textosEjeX.getOrElse(index) { "" }
                                                        }
                                                    ),
                                                ),
                                                modelProducer = modelProducer,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(220.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Text(
                                    text = stringResource(R.string.graficos_historial_movimientos),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // --- LA LISTA DE MOVIMIENTOS ---
                            items(datos.reversed()) { importe ->
                                ResumenMovimientoItem(importe = importe)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- COMPONENTE DE LA LISTA ---
// --- COMPONENTE DE LA LISTA ---
@Composable
fun ResumenMovimientoItem(importe: Importe) {
    val esIngreso = importe.valorImporte > 0

    val colorFondo = if (esIngreso) {
        Color(0xFF4CAF50).copy(alpha = 0.5f)
    } else {
        Color(0xFFF44336).copy(alpha = 0.5f)
    }

    val prefijoGasto = stringResource(R.string.graficos_prefijo_gasto)
    val conceptoMostrado = importe.concepto.replace("Gasto en", prefijoGasto, ignoreCase = true)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorFondo)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatearFechaCorta(importe.fechaCreacion),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            modifier = Modifier.width(60.dp)
        )

        Text(
            text = conceptoMostrado, // 👈 Ponemos nuestra variable traducida
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            maxLines = 1
        )

        Text(
            text = "${if(esIngreso) "+" else ""}${importe.valorImporte} €",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

fun formatearFechaCorta(fechaIso: String): String {
    return try {
        val formatoOriginal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fechaDate = formatoOriginal.parse(fechaIso) ?: return fechaIso

        val formatoNuevo = SimpleDateFormat("dd MMM", Locale.getDefault())
        formatoNuevo.format(fechaDate).lowercase()
    } catch (e: Exception) {
        fechaIso
    }
}