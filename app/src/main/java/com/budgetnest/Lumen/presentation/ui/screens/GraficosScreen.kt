package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.navigation.LocalNavStack
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel // Si usas Koin
import com.budgetnest.Lumen.presentation.viewmodel.GraficosViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*

import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
@Composable
fun GraficosScreen(
    viewModel: GraficosViewModel = koinViewModel()
) {
    val navStack = LocalNavStack.current
    var selectedItem by remember { mutableIntStateOf(1) }
    val state by viewModel.importesState.collectAsStateWithLifecycle()

    val items = listOf(
        BottomNavItem("Home", Icons.Filled.Home, AppRoutes.Home),
        BottomNavItem("Library", Icons.Filled.BarChart, AppRoutes.Graficos),
        BottomNavItem("Profile", Icons.Filled.Person, AppRoutes.Profile)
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
                .padding(MaterialTheme.Dimens.paddingMedium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mi Biblioteca de Gastos",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = MaterialTheme.Dimens.paddingLarge)
            )

            when (val resource = state) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is Resource.Error -> {
                    Text("Error: ${resource.error}", color = MaterialTheme.colorScheme.error)
                }
                is Resource.Success -> {
                    val datos = resource.data as List<Any>

                    if (datos.isEmpty()) {
                        Text("No hay datos disponibles para mostrar el gráfico.")
                    } else {
                        // 1. Extraemos las fechas (textos) de la lista de pares
                        // Si usaste el índice temporal, sacará "0", "1", etc. Si usaste la fecha real, sacará "12/03", etc.
                        val textosEjeX = datos.map { (it as Pair<String, Double>).first }

                        val modelProducer = remember { CartesianChartModelProducer() }

                        LaunchedEffect(datos) {
                            modelProducer.runTransaction {
                                lineSeries {
                                    series(
                                        datos.map { item ->
                                            val pair = item as Pair<String, Double>
                                            pair.second // Solo pasamos el importe (Y)
                                        }
                                    )
                                }
                            }
                        }

                        CartesianChartHost(
                            chart = rememberCartesianChart(
                                rememberLineCartesianLayer(),

                                // 2. FORMATEADOR EJE Y: Le añadimos el símbolo € y 2 decimales
                                startAxis = rememberStartAxis(
                                    valueFormatter = { value, _, _ ->
                                        "%.2f €".format(value)
                                    }
                                ),

                                // 3. FORMATEADOR EJE X: Leemos el texto correspondiente a cada punto
                                bottomAxis = rememberBottomAxis(
                                    valueFormatter = { value, _, _ ->
                                        val index = value.toInt()
                                        // Buscamos el texto. Si por algún motivo el índice no existe, lo dejamos en blanco
                                        textosEjeX.getOrElse(index) { "" }
                                    }
                                ),
                            ),
                            modelProducer = modelProducer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                        )
                    }
                }
            }
        }
    }
}