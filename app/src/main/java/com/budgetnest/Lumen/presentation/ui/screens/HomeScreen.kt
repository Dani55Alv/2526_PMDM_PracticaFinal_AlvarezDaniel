package com.budgetnest.Lumen.presentation.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.navigation.LocalNavStack
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.presentation.viewmodel.HomeViewModel
import org.koin.androidx.compose.koinViewModel

data class BottomNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: AppRoutes
)

// Colores semánticos fijos (no dependen del tema)
private val ColorIngreso = Color(0xFF10B981)
private val ColorIngresoFondo = Color(0x2610B981)
private val ColorGasto = Color(0xFFF87171)
private val ColorGastoFondo = Color(0x20F87171)
private val ColorShare = Color(0xFF818CF8)
private val ColorShareFondo = Color(0x20818CF8)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val navStack = LocalNavStack.current

    val nombre by viewModel.userName.collectAsState()
    val balanceResource by viewModel.balanceState.collectAsState()
    val ingresoDialogState by viewModel.ingresoDialogState.collectAsState()
    val gastoDialogState by viewModel.gastoDialogState.collectAsState()
    val resumenMensual by viewModel.resumenMensual.collectAsState()
    val borrarDialogState by viewModel.borrarDialogState.collectAsState()

    // --- DIÁLOGO AÑADIR INGRESO ---
    if (ingresoDialogState.isShowing) {
        AlertDialog(
            onDismissRequest = { viewModel.cerrarDialogoIngreso() },
            title = {
                Text(
                    stringResource(R.string.home_dialogo_ingreso_titulo),
                    style = MaterialTheme.typography.titleMedium
                )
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

    // --- DIÁLOGO AÑADIR GASTO ---
    if (gastoDialogState.isShowing) {
        AlertDialog(
            onDismissRequest = { viewModel.cerrarDialogoGasto() },
            title = {
                Text(
                    stringResource(R.string.home_dialogo_gasto_titulo),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    Text(stringResource(R.string.home_dialogo_gasto_instruccion))
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = gastoDialogState.concepto,
                        onValueChange = { viewModel.onConceptoGastoChanged(it) },
                        placeholder = { Text(stringResource(R.string.home_dialogo_gasto_placeholder_concepto)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = gastoDialogState.monto,
                        onValueChange = { viewModel.onMontoGastoChanged(it) },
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
                    enabled = gastoDialogState.monto.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorGasto)
                ) {
                    Text(stringResource(R.string.home_dialogo_gasto_btn_guardar))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cerrarDialogoGasto() }) {
                    Text(stringResource(R.string.home_dialogo_btn_cancelar))
                }
            }
        )
    }

    // --- DIÁLOGO BORRAR IMPORTE ---

    if (borrarDialogState.isShowing) {
        AlertDialog(
            onDismissRequest = { viewModel.cerrarDialogoBorrar() },
            title = { Text(stringResource(R.string.home_borrar_titulo)) },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(borrarDialogState.movimientos) { movimiento ->

                        val esIngreso = movimiento.valorImporte > 0
                        val montoAbsoluto = kotlin.math.abs(movimiento.valorImporte)

                        Surface(
                            // Le pasamos el objeto completo a la función
                            onClick = { viewModel.eliminarMovimiento(movimiento) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(movimiento.concepto, fontWeight = FontWeight.Bold)
                                    Text(movimiento.fechaCreacion, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = stringResource(
                                        id = if (esIngreso) R.string.formato_ingreso else R.string.formato_gasto,
                                        montoAbsoluto
                                    ),
                                    color = if (esIngreso) ColorIngreso else ColorGasto,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {}, // No hace falta botón de confirmar, el click en la lista confirma
            dismissButton = {
                TextButton(onClick = { viewModel.cerrarDialogoBorrar() }) {
                    Text(stringResource(R.string.home_borrar_cancelar))
                }
            }


            )
    }


    // Construimos el texto del resumen aquí, en el scope Composable
    val lineaAhorro = if (resumenMensual.ahorro >= 0) {
        stringResource(
            R.string.share_resumen_ahorro_positivo,
            "%.2f".format(resumenMensual.ahorro)
        )
    } else {
        stringResource(
            R.string.share_resumen_ahorro_negativo,
            "%.2f".format(Math.abs(resumenMensual.ahorro))
        )
    }
    val textoResumen = stringResource(
        R.string.share_resumen_completo,
        nombre,
        resumenMensual.mes,
        "%.2f".format(resumenMensual.ingresos),
        "%.2f".format(resumenMensual.gastos),
        lineaAhorro
    )
    val tituloChooser = stringResource(R.string.share_chooser_titulo)

    var selectedItem by remember { mutableIntStateOf(0) }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MaterialTheme.Dimens.paddingMedium)
                .padding(top = MaterialTheme.Dimens.paddingMedium),
        ) {

            // ── HEADER: saludo + avatar ──────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.home_saludo, nombre),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = resumenMensual.mes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
                // Avatar con inicial del nombre
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nombre.firstOrNull()?.uppercase() ?: "U",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── TARJETA HÉROE: balance total ─────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = stringResource(R.string.home_balance_titulo).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    when (val resource = balanceResource) {
                        is Resource.Loading -> CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                        is Resource.Success -> {
                            val balance = resource.data
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "%.2f".format(balance),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = (-1).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "€",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }
                        is Resource.Error -> Text(
                            text = stringResource(R.string.home_balance_error),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Línea de tendencia del mes (solo si hay datos)
                    if (resumenMensual.ingresos > 0 || resumenMensual.gastos > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val ahorro = resumenMensual.ahorro
                        val esPositivo = ahorro >= 0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (esPositivo) ColorIngreso else ColorGasto)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    R.string.home_balance_tendencia,
                                    if (esPositivo) "+" else "",
                                    "%.2f".format(ahorro)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (esPositivo) ColorIngreso else ColorGasto
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── MINITARJETAS: ingresos y gastos del mes ──────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Ingresos del mes
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(ColorIngresoFondo),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = ColorIngreso,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.home_stat_ingresos).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "+%.2f €".format(resumenMensual.ingresos),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ColorIngreso
                        )
                    }
                }

                // Gastos del mes
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(ColorGastoFondo),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TrendingDown,
                                    contentDescription = null,
                                    tint = ColorGasto,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.home_stat_gastos).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "-%.2f €".format(resumenMensual.gastos),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ColorGasto
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── SECCIÓN: acciones rápidas ────────────────────────────────────
            Text(
                text = stringResource(R.string.home_seccion_acciones).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Botón Añadir Ingreso
                ActionButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.home_fab_add_ingreso_desc),
                    icon = Icons.Filled.TrendingUp,
                    iconTint = ColorIngreso,
                    iconBackground = ColorIngresoFondo,
                    containerColor = ColorIngresoFondo,
                    borderColor = ColorIngreso.copy(alpha = 0.3f),
                    textColor = ColorIngreso,
                    onClick = { viewModel.abrirDialogoIngreso() }
                )

                // Botón Añadir Gasto
                ActionButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.home_btn_add_gasto),
                    icon = Icons.Filled.TrendingDown,
                    iconTint = ColorGasto,
                    iconBackground = ColorGastoFondo,
                    containerColor = ColorGastoFondo,
                    borderColor = ColorGasto.copy(alpha = 0.3f),
                    textColor = ColorGasto,
                    onClick = { viewModel.abrirDialogoGasto() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón Compartir (ancho completo)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = ColorShareFondo,
                border = androidx.compose.foundation.BorderStroke(
                    0.5.dp,
                    ColorShare.copy(alpha = 0.3f)
                ),
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, textoResumen)
                    }
                    context.startActivity(Intent.createChooser(intent, tituloChooser))
                }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        tint = ColorShare,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.share_btn_compartir),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ColorShare
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                //Boton borrar movimiento

                ActionButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.home_btn_eliminar_importe),
                    icon = Icons.Filled.Delete,
                    iconTint = ColorGasto,
                    iconBackground = ColorGastoFondo,
                    containerColor = ColorGastoFondo,
                    borderColor = ColorGasto.copy(alpha = 0.3f),
                    textColor = ColorGasto,
                    onClick = { viewModel.abrirDialogoBorrar() }                )


            }
        }
    }



}

// ── COMPONENTE REUTILIZABLE: botón de acción ─────────────────────────────────
@Composable
private fun ActionButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBackground: Color,
    containerColor: Color,
    borderColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, borderColor),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}