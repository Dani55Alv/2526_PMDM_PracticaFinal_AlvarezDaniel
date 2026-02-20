package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.presentation.viewmodel.LoginViewModel
import com.budgetnest.Lumen.presentation.viewmodel.LoginViewModelFactory

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(LocalContext.current)  // 👈 Pasar Context

    ), // 🎯 Conexión con el ViewModel
    onNavigateToRegister: () -> Unit = {},
    onLoginSuccess: () -> Unit = {} // 🚀 Callback para cambiar de pantalla
) {
    // 👀 Observamos el estado del ViewModel
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // 🚨 Efecto para mostrar errores (Snackbars)
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    // 🚀 Efecto para navegar cuando el login es exitoso
    LaunchedEffect(uiState.isLoginSuccessful) {
        if (uiState.isLoginSuccessful) {
            onLoginSuccess()
            viewModel.resetLoginSuccess()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = MaterialTheme.Dimens.paddingMedium)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(50.dp))

            Text(
                text = stringResource(R.string.inicia_sesion_lumen),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(MaterialTheme.Dimens.extraLarge))

            // Campo Username conectado al ViewModel
            LabeledTextFieldGS(
                label = stringResource(R.string.login_label_usuario),
                value = uiState.username,
                onValueChange = { viewModel.onUsernameChange(it) },
                placeholder = stringResource(R.string.login_placeholder_usuario),
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading // Se bloquea mientras carga
            )

            Spacer(modifier = Modifier.height(MaterialTheme.Dimens.medium))

            // Campo Password conectado al ViewModel
            LabeledTextFieldGS(
                label = stringResource(R.string.login_label_password),
                value = uiState.password,
                onValueChange = { viewModel.onPasswordChange(it) },
                placeholder = stringResource(R.string.login_placeholder_password),
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(MaterialTheme.Dimens.extraLarge))

            // Botón de Login que activa la lógica del ViewModel
            RoundedButton(
                texto = if (uiState.isLoading) stringResource(R.string.login_button_cargando) else stringResource(R.string.login_button_entrar),
                onClick = { viewModel.onLoginClick() },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )

            if (uiState.isLoading) {
                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.medium))
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }

            TextButton(
                onClick = onNavigateToRegister,
                modifier = Modifier.padding(top = MaterialTheme.Dimens.large)
            ) {
                Text(
                    text = stringResource(R.string.registrarse),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text =stringResource(R.string.login_footer_corp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = MaterialTheme.Dimens.paddingMedium)
            )
        }
    }
}

// --- COMPONENTES PERSONALIZADOS (Fuera de la función principal para evitar errores) ---

@Composable
fun TextFieldGS(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    shape: RoundedCornerShape = RoundedCornerShape(MaterialTheme.Dimens.medium),
    focusedBorderColor: Color = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor: Color = MaterialTheme.colorScheme.outline,
    cursorColor: Color = MaterialTheme.colorScheme.primary,
    placeholderColor: Color = MaterialTheme.colorScheme.secondary
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        placeholder = { Text(text = placeholder, color = placeholderColor) },
        singleLine = singleLine,
        shape = shape,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        modifier = modifier,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = focusedBorderColor,
            unfocusedBorderColor = unfocusedBorderColor,
            cursorColor = cursorColor
        )
    )
}

@Composable
fun LabeledTextFieldGS(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    labelColor: Color = MaterialTheme.colorScheme.onBackground
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = labelColor
        )
        Spacer(modifier = Modifier.height(MaterialTheme.Dimens.small))
        TextFieldGS(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = visualTransformation
        )
    }
}

@Composable
fun RoundedButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colorFondo: Color = MaterialTheme.colorScheme.primary,
    colorTexto: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = colorFondo,
            contentColor = colorTexto
        ),
        shape = RoundedCornerShape(MaterialTheme.Dimens.small)
    ) {
        Text(text = texto, style = MaterialTheme.typography.titleMedium)
    }
}