package com.budgetnest.Lumen.presentation.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import org.koin.androidx.compose.koinViewModel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.navigation.LocalNavStack
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.presentation.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val navStack = LocalNavStack.current
    val currentTheme by viewModel.themeMode.collectAsState()

    var mostrarDialogoBorrar by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableIntStateOf(2) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            if (uri != null) {
                imageUri = uri
            }
        }
    )

    val items = listOf(
        BottomNavItem(
            label = stringResource(R.string.home_nav_home),
            icon = Icons.Filled.Home,
            route = AppRoutes.Home
        ),
        BottomNavItem(
            label = stringResource(R.string.home_nav_library),
            icon = Icons.Filled.BarChart, // 👈 Ahora es un gráfico, no un corazón
            route = AppRoutes.Graficos
        ),
        BottomNavItem(
            label = stringResource(R.string.home_nav_profile),
            icon = Icons.Filled.Person,
            route = AppRoutes.Profile
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.perfil_titulo),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            when (item.route) {
                                AppRoutes.Home -> navStack.add(AppRoutes.Home)
                                AppRoutes.Graficos -> navStack.add(AppRoutes.Graficos)
                                AppRoutes.Profile -> { /* Ya estamos en Profile */ }
                                else -> {}
                            }
                        }
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = MaterialTheme.Dimens.paddingMedium)
                .verticalScroll(rememberScrollState()), // Añadido scroll por si el contenido es largo
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // --- AVATAR CIRCULAR CON FOTO Y BOTÓN DE EDITAR ---
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable { photoPickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = stringResource(R.string.perfil_cd_foto),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = stringResource(R.string.perfil_cd_avatar),
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.perfil_cd_cambiar_foto),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- CONTENIDO (Datos o Cargando) ---
            if (uiState.isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.perfil_cargando),
                    color = MaterialTheme.colorScheme.secondary
                )
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(MaterialTheme.Dimens.medium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(MaterialTheme.Dimens.paddingMedium)
                    ) {
                        ProfileDataItem(
                            icon = Icons.Filled.Person,
                            label = stringResource(R.string.perfil_nombre),
                            value = uiState.nombre
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color.Gray.copy(alpha = 0.2f)
                        )
                        ProfileDataItem(
                            icon = Icons.Filled.Email,
                            label = stringResource(R.string.perfil_correo),
                            value = uiState.correo
                        )
                    }
                }

                // --- AJUSTES DE LA CUENTA ---
                Text(
                    text = stringResource(R.string.perfil_ajustes),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 8.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(MaterialTheme.Dimens.medium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.perfil_tema_titulo),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Fila con los 3 botones de Tema
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeButton(
                                text = stringResource(R.string.perfil_tema_sistema),
                                isSelected = currentTheme == 0,
                                onClick = { viewModel.cambiarTema(0) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeButton(
                                text = stringResource(R.string.perfil_tema_claro),
                                isSelected = currentTheme == 1,
                                onClick = { viewModel.cambiarTema(1) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeButton(
                                text = stringResource(R.string.perfil_tema_oscuro),
                                isSelected = currentTheme == 2,
                                onClick = { viewModel.cambiarTema(2) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- BOTÓN DE CERRAR SESIÓN ---
                Button(
                    onClick = {
                        viewModel.logout {
                            navStack.clear()
                            navStack.add(AppRoutes.Login)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(MaterialTheme.Dimens.small)
                ) {
                    Text(
                        text = stringResource(R.string.home_logout_button),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- BOTÓN DE BORRAR CUENTA ---
                Button(
                    onClick = { mostrarDialogoBorrar = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = RoundedCornerShape(MaterialTheme.Dimens.small)
                ) {
                    Text(
                        text = stringResource(R.string.perfil_btn_borrar_datos),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- DIÁLOGO DE CONFIRMACIÓN ---
                if (mostrarDialogoBorrar) {
                    AlertDialog(
                        onDismissRequest = { mostrarDialogoBorrar = false },
                        title = { Text(text = stringResource(R.string.perfil_dialogo_borrar_titulo)) },
                        text = {
                            Text(text = stringResource(R.string.perfil_dialogo_borrar_texto))
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    mostrarDialogoBorrar = false
                                    viewModel.borrarCuenta(
                                        onSuccess = {
                                            navStack.clear()
                                            navStack.add(AppRoutes.Login)
                                        }
                                    )
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.perfil_dialogo_borrar_confirmar),
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { mostrarDialogoBorrar = false }) {
                                Text(
                                    text = stringResource(R.string.perfil_dialogo_borrar_cancelar),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}

// --- COMPONENTES REUTILIZABLES ---

@Composable
fun ProfileDataItem(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ThemeButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
        ),
        shape = RoundedCornerShape(50),
        border = if (!isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}