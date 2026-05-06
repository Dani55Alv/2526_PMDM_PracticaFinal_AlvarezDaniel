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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.presentation.ui.navigation.AppRoutes
import com.budgetnest.Lumen.presentation.ui.navigation.LocalNavStack
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.presentation.viewmodel.ProfileViewModel
import org.koin.androidx.compose.koinViewModel

// ── Colores semánticos ────────────────────────────────────────────────────────
// Usamos colores fijos para que el diseño sea vibrante tanto en claro como oscuro
private val ColorIconInfo   = Color(0xFF0EA5E9)   // azul cielo — iconos de tarjeta de info
private val ColorIconInfoBg = Color(0xFF0EA5E9)
private val ColorLogout     = Color(0xFF4F46E5)   // índigo — botón cerrar sesión
private val ColorLogoutBg   = Color(0xFF4F46E5)
private val ColorDanger     = Color(0xFFDC2626)   // rojo — botón borrar
private val ColorDangerBg   = Color(0xFFFEE2E2)
private val ColorDangerBorder = Color(0xFFFCA5A5)
private val ColorSectionLabel = Color(0xFF4F46E5) // índigo — etiquetas de sección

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
        onResult = { uri -> if (uri != null) imageUri = uri }
    )

    val items = listOf(
        BottomNavItem(stringResource(R.string.home_nav_home), Icons.Filled.Home, AppRoutes.Home),
        BottomNavItem(stringResource(R.string.home_nav_library), Icons.Filled.BarChart, AppRoutes.Graficos),
        BottomNavItem(stringResource(R.string.home_nav_profile), Icons.Filled.Person, AppRoutes.Profile)
    )

    // --- DIÁLOGO CONFIRMACIÓN BORRAR CUENTA ---
    if (mostrarDialogoBorrar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoBorrar = false },
            title = { Text(stringResource(R.string.perfil_dialogo_borrar_titulo)) },
            text = { Text(stringResource(R.string.perfil_dialogo_borrar_texto)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarDialogoBorrar = false
                        viewModel.borrarCuenta {
                            navStack.clear()
                            navStack.add(AppRoutes.Login)
                        }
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
            }
        )
    }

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
                                AppRoutes.Home -> navStack.add(AppRoutes.Home)
                                AppRoutes.Graficos -> navStack.add(AppRoutes.Graficos)
                                AppRoutes.Profile -> {}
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── HERO: avatar + nombre + email ────────────────────────────────
            Spacer(modifier = Modifier.height(12.dp))

            Box(contentAlignment = Alignment.BottomEnd) {
                // Círculo del avatar
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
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
                        Text(
                            text = uiState.nombre.firstOrNull()?.uppercase() ?: "U",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                // Botón editar — verde esmeralda para diferenciarlo del avatar
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
                        .offset(x = 2.dp, y = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.perfil_cd_cambiar_foto),
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.perfil_cargando),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            } else {

                Text(
                    text = uiState.nombre,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.3).sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.correo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // ── SECCIÓN: información de cuenta ───────────────────────────
                ProfileSectionLabel(stringResource(R.string.perfil_info_cuenta))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = BorderStroke(1.5.dp, ColorIconInfo.copy(alpha = 0.25f))
                ) {
                    Column {
                        // Fila nombre — icono azul cielo (igual que correo)
                        ProfileDataRow(
                            icon = Icons.Filled.Person,
                            iconBackgroundColor = ColorIconInfoBg,
                            label = stringResource(R.string.perfil_nombre),
                            value = uiState.nombre
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.5.dp,
                            color = ColorIconInfo.copy(alpha = 0.12f)
                        )
                        // Fila correo — también azul cielo
                        ProfileDataRow(
                            icon = Icons.Filled.Email,
                            iconBackgroundColor = ColorIconInfoBg,
                            label = stringResource(R.string.perfil_correo),
                            value = uiState.correo
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── SECCIÓN: apariencia ──────────────────────────────────────
                ProfileSectionLabel(stringResource(R.string.perfil_seccion_apariencia))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF10B981).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.perfil_tema_titulo),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeButtonNew(
                                text = stringResource(R.string.perfil_tema_sistema),
                                isSelected = currentTheme == 0,
                                onClick = { viewModel.cambiarTema(0) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeButtonNew(
                                text = stringResource(R.string.perfil_tema_claro),
                                isSelected = currentTheme == 1,
                                onClick = { viewModel.cambiarTema(1) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeButtonNew(
                                text = stringResource(R.string.perfil_tema_oscuro),
                                isSelected = currentTheme == 2,
                                onClick = { viewModel.cambiarTema(2) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── SECCIÓN: sesión ──────────────────────────────────────────
                ProfileSectionLabel(stringResource(R.string.perfil_seccion_sesion))

                // Botón cerrar sesión — índigo sólido
                Button(
                    onClick = {
                        viewModel.logout {
                            navStack.clear()
                            navStack.add(AppRoutes.Login)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ColorLogoutBg,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.home_logout_button),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Botón borrar datos — rojo con fondo tintado
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = ColorDangerBg,
                    border = BorderStroke(1.5.dp, ColorDangerBorder),
                    onClick = { mostrarDialogoBorrar = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.perfil_btn_borrar_datos),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = ColorDanger
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ── COMPONENTES REUTILIZABLES ─────────────────────────────────────────────────

@Composable
private fun ProfileSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold
        ),
        color = ColorSectionLabel,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
    )
}

@Composable
private fun ProfileDataRow(
    icon: ImageVector,
    iconBackgroundColor: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(iconBackgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(17.dp)
            )
        }
        Column {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.8.sp
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ThemeButtonNew(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) ColorLogoutBg else Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (isSelected) ColorLogoutBg
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ),
        onClick = onClick
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (isSelected) Color.White
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp)
        )
    }
}