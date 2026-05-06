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
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

// ── Colores semánticos ────────────────────────────────────────────────────────
private val ColorIngreso        = Color(0xFF2E7D32)  // verde oscuro — texto importe ingreso
private val ColorIngresoFondo   = Color(0x2E4CAF50)  // verde claro ~18% opacidad — fondo tarjeta
private val ColorIngresoIconBg  = Color(0x4C4CAF50)  // verde ~30% — fondo icono flecha
private val ColorGasto          = Color(0xFFC62828)  // rojo oscuro — texto importe gasto
private val ColorGastoFondo     = Color(0x2EF44336)  // rojo claro ~18% opacidad — fondo tarjeta
private val ColorGastoIconBg    = Color(0x40F44336)  // rojo ~25% — fondo icono flecha
private val ColorSeccion        = Color(0xFF4F46E5)  // índigo — etiquetas de sección
private val ColorChartBorde     = Color(0xFFE0E7FF)  // índigo muy claro — borde tarjeta gráfico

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
        containerColor = MaterialTheme.colorScheme.background,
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
            Spacer(modifier = Modifier.height(MaterialTheme.Dimens.paddingMedium))

            // ── TÍTULO ───────────────────────────────────────────────────────
            Text(
                text = stringResource(R.string.graficos_titulo),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.graficos_subtitulo),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (val resource = state) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is Resource.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.graficos_error, resource.error.toString()),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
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

                        val datosOrdenados = remember(datos) {
                            try {
                                datos.sortedBy { it.fechaCreacion }
                            } catch (_: Exception) {
                                datos
                            }
                        }

                        val balanceAcumulado = remember(datosOrdenados) {
                            try {
                                datosOrdenados
                                    .runningFold(0.0) { acumulado, importe ->
                                        val valor = importe.valorImporte
                                        if (valor.isNaN() || valor.isInfinite()) acumulado
                                        else acumulado + valor
                                    }
                                    .drop(1)
                            } catch (_: Exception) {
                                emptyList()
                            }
                        }

                        val textosEjeX = remember(datosOrdenados) {
                            datosOrdenados.map { formatearFechaCorta(it.fechaCreacion) }
                        }

                        val modelProducer = remember { CartesianChartModelProducer() }

                        LaunchedEffect(balanceAcumulado) {
                            if (balanceAcumulado.isNotEmpty()) {
                                try {
                                    modelProducer.runTransaction {
                                        lineSeries { series(balanceAcumulado) }
                                    }
                                } catch (e: Exception) {
                                    println("DEBUG_LUMEN: Error actualizando gráfico Vico: ${e.message}")
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {

                            // ── TARJETA DEL GRÁFICO ──────────────────────────
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    elevation = CardDefaults.cardElevation(0.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.5.dp, ColorChartBorde
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = stringResource(R.string.graficos_evolucion_saldo).uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 1.2.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = ColorSeccion
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))

                                        if (balanceAcumulado.isNotEmpty()) {
                                            CartesianChartHost(
                                                chart = rememberCartesianChart(
                                                    rememberLineCartesianLayer(),
                                                    startAxis = rememberStartAxis(
                                                        valueFormatter = { value, _, _ ->
                                                            try { "%.0f €".format(value) }
                                                            catch (_: Exception) { "$value €" }
                                                        }
                                                    ),
                                                    bottomAxis = rememberBottomAxis(
                                                        valueFormatter = { value, _, _ ->
                                                            try { textosEjeX.getOrElse(value.toInt()) { "" } }
                                                            catch (_: Exception) { "" }
                                                        }
                                                    ),
                                                ),
                                                modelProducer = modelProducer,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(200.dp)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(200.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.graficos_estado_vacio),
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // ── ETIQUETA SECCIÓN HISTORIAL ───────────────
                                Text(
                                    text = stringResource(R.string.graficos_historial_movimientos).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.2.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = ColorSeccion
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            // ── LISTA DE MOVIMIENTOS ─────────────────────────
                            items(
                                items = try { datosOrdenados.reversed() }
                                catch (_: Exception) { datosOrdenados }
                            ) { importe ->
                                MovimientoItem(importe = importe)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── COMPONENTE ITEM ───────────────────────────────────────────────────────────
@Composable
fun MovimientoItem(importe: Importe) {
    val esIngreso = try { importe.valorImporte > 0 } catch (_: Exception) { false }

    val colorFondo   = if (esIngreso) ColorIngresoFondo  else ColorGastoFondo
    val colorIconBg  = if (esIngreso) ColorIngresoIconBg else ColorGastoIconBg
    val colorImporte = if (esIngreso) ColorIngreso       else ColorGasto
    val prefijoGasto = stringResource(R.string.graficos_prefijo_gasto)

    val conceptoMostrado = try {
        importe.concepto.replace("Gasto en", prefijoGasto, ignoreCase = true)
    } catch (_: Exception) { importe.concepto }

    val importeTexto = try {
        "${"%.2f".format(importe.valorImporte)} €"
    } catch (_: Exception) { "${importe.valorImporte} €" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colorFondo)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Flecha (icono direccional)
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(colorIconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (esIngreso) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                contentDescription = null,
                tint = colorImporte,
                modifier = Modifier.size(18.dp)
            )
        }

        // Concepto + fecha (apilados)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = conceptoMostrado,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatearFechaCorta(importe.fechaCreacion),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            )
        }

        // Importe en color según tipo
        Text(
            text = importeTexto,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = colorImporte
        )
    }
}

// ── HELPER ────────────────────────────────────────────────────────────────────
fun formatearFechaCorta(fechaIso: String): String {
    return try {
        val formatoOriginal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fechaDate = formatoOriginal.parse(fechaIso) ?: return fechaIso
        val formatoNuevo = SimpleDateFormat("dd MMM", Locale.getDefault())
        formatoNuevo.format(fechaDate).lowercase()
    } catch (_: Exception) {
        fechaIso
    }
}