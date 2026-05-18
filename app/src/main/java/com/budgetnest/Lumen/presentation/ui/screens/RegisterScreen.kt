package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.presentation.viewmodel.RegisterViewModel

// 1. Asegúrate de tener este import arriba
import org.koin.androidx.compose.koinViewModel

@Composable
fun RegisterScreen(
    // Koin se encarga de todo, ya no necesitas LocalContext ni Factory
    viewModel: RegisterViewModel = koinViewModel(),
    onRegisterSuccess: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    // ... resto del código igual
    val snackbarHostState = remember { SnackbarHostState() }

    // Mostrar errores
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    // Navegar tras registro exitoso
    LaunchedEffect(uiState.isRegisterSuccessful) {
        if (uiState.isRegisterSuccessful) {
            onRegisterSuccess()
            viewModel.resetRegisterSuccess()
        }
    }

    // --- DIÁLOGO POLÍTICA DE PRIVACIDAD ---
    // Se muestra cuando el usuario toca el enlace "Política de Privacidad"
    if (uiState.showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onDismissPrivacyDialog() },
            title = {
                Text(
                    text = stringResource(R.string.register_privacy_titulo),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                // Scroll para que el texto largo no desborde el diálogo
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.register_privacy_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Secciones de la política
                    PrivacySection(
                        titulo = stringResource(R.string.register_privacy_s1_titulo),
                        cuerpo = stringResource(R.string.register_privacy_s1_cuerpo)
                    )
                    PrivacySection(
                        titulo = stringResource(R.string.register_privacy_s2_titulo),
                        cuerpo = stringResource(R.string.register_privacy_s2_cuerpo)
                    )
                    PrivacySection(
                        titulo = stringResource(R.string.register_privacy_s3_titulo),
                        cuerpo = stringResource(R.string.register_privacy_s3_cuerpo)
                    )
                    PrivacySection(
                        titulo = stringResource(R.string.register_privacy_s4_titulo),
                        cuerpo = stringResource(R.string.register_privacy_s4_cuerpo)
                    )
                    PrivacySection(
                        titulo = stringResource(R.string.register_privacy_s5_titulo),
                        cuerpo = stringResource(R.string.register_privacy_s5_cuerpo)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.register_privacy_footer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            },
            confirmButton = {
                // Aceptar marca el checkbox automáticamente
                Button(onClick = { viewModel.onAcceptPrivacyPolicy() }) {
                    Text(stringResource(R.string.register_privacy_btn_aceptar))
                }
            },
            dismissButton = {
                // Cerrar sin aceptar — el checkbox sigue desmarcado
                TextButton(onClick = { viewModel.onDismissPrivacyDialog() }) {
                    Text(stringResource(R.string.register_privacy_btn_cerrar))
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = Modifier.padding(MaterialTheme.Dimens.paddingMedium)
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.large))

                Text(
                    text = stringResource(R.string.crea_cuenta_titulo),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.extraLarge))

                // Username
                LabeledTextFieldGS(
                    label = stringResource(R.string.label_usuario),
                    value = uiState.username,
                    onValueChange = viewModel::onUsernameChange,
                    placeholder = stringResource(R.string.placeHolder_usuario),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.small))

                // Email
                LabeledTextFieldGS(
                    label = stringResource(R.string.label_email),
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChange,
                    placeholder = stringResource(R.string.placeHolder_email),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.small))

                // Password
                LabeledTextFieldGS(
                    label = stringResource(R.string.password),
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChange,
                    placeholder = stringResource(R.string.introduce_password),
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.small))

                // Confirm Password
                LabeledTextFieldGS(
                    label = stringResource(R.string.confirmar_password_label),
                    value = uiState.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChange,
                    placeholder = stringResource(R.string.confirmar_password_placeHolder),
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.large))

                // --- CHECKBOX POLÍTICA DE PRIVACIDAD ---
                // El usuario debe marcar este checkbox antes de poder registrarse
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = uiState.acceptedPrivacyPolicy,
                        onCheckedChange = { viewModel.onPrivacyPolicyChecked(it) },
                        enabled = !uiState.isLoading,
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))

                    // Texto compuesto: "He leído y acepto la [Política de Privacidad]"
                    // La parte entre corchetes actúa como enlace y abre el diálogo
                    val annotatedText = buildAnnotatedString {
                        append(stringResource(R.string.register_privacy_prefijo))
                        append(" ")
                        withStyle(
                            SpanStyle(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append(stringResource(R.string.register_privacy_enlace))
                        }
                    }

                    TextButton(
                        onClick = { viewModel.onShowPrivacyDialog() },
                        enabled = !uiState.isLoading,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = annotatedText,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.medium))

                // Botón Register
                RoundedButton(
                    texto = if (uiState.isLoading) stringResource(R.string.creando_cuenta) else stringResource(R.string.registrarse),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(MaterialTheme.Dimens.buttonHeightMedium),
                    onClick = viewModel::onRegisterClick,
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.medium))

                // Link a Login
                TextButton(onClick = onNavigateToLogin) {
                    Text(
                        text = stringResource(R.string.ya_tienes_cuenta_login_Pregunta),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = MaterialTheme.Dimens.paddingMedium)
                )
            }

            // Loading indicator
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = 100.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// --- Componenete de la política de datos ---
// Muestra un título en color primario y el cuerpo en gris claro
@Composable
private fun PrivacySection(titulo: String, cuerpo: String) {
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = titulo,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = cuerpo,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
    )
}