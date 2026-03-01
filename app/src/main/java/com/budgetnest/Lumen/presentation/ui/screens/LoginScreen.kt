package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.presentation.ui.theme.Dimens
import com.budgetnest.Lumen.presentation.viewmodel.LoginViewModel
import com.budgetnest.Lumen.presentation.viewmodel.LoginViewModelFactory

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(LocalContext.current)
    ),
    onNavigateToRegister: () -> Unit = {},
    onLoginSuccess: () -> Unit = {}
) {
    // Variables para Google Sign-In
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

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

            LabeledTextFieldGS(
                label = stringResource(R.string.login_label_usuario),
                value = uiState.username,
                onValueChange = { viewModel.onUsernameChange(it) },
                placeholder = stringResource(R.string.login_placeholder_usuario),
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(MaterialTheme.Dimens.medium))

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

            RoundedButton(
                texto = if (uiState.isLoading) stringResource(R.string.login_button_cargando) else stringResource(R.string.login_button_entrar),
                onClick = { viewModel.onLoginClick() },
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            )

            // --- INICIO BOTÓN GOOGLE MODERNO ---
            Spacer(modifier = Modifier.height(MaterialTheme.Dimens.medium))
            Text(text = "O", color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(MaterialTheme.Dimens.medium))

            GoogleSignInButton(
                enabled = !uiState.isLoading,
                onClick = {
                    coroutineScope.launch {
                        // ⚠️ SUSTITUIR ESTE ID POR EL DE TU PROYECTO
                        val googleIdOption = GetGoogleIdOption.Builder()
                            .setFilterByAuthorizedAccounts(false)
                            .setServerClientId("5676003617-62dpa4tekicb298lkr6ap1evkjsgh313.apps.googleusercontent.com")
                            .setAutoSelectEnabled(true)
                            .build()

                        val request = GetCredentialRequest.Builder()
                            .addCredentialOption(googleIdOption)
                            .build()

                        try {
                            val result = credentialManager.getCredential(context, request)
                            val credential = result.credential

                            if (credential is androidx.credentials.CustomCredential &&
                                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {

                                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                viewModel.onGoogleLoginSuccess(
                                    email = googleIdTokenCredential.id,
                                    name = googleIdTokenCredential.displayName ?: "Usuario Google"
                                )
                            }
                        } catch (e: GetCredentialException) {
                            viewModel.onGoogleLoginError("Login cancelado o fallido.")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            )
            // --- FIN BOTÓN GOOGLE MODERNO ---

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
                text = stringResource(R.string.login_footer_corp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = MaterialTheme.Dimens.paddingMedium)
            )
        }
    }
}

// --- COMPONENTES ---

@Composable
fun TextFieldGS(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier, enabled: Boolean = true, singleLine: Boolean = true, visualTransformation: VisualTransformation = VisualTransformation.None, keyboardOptions: KeyboardOptions = KeyboardOptions.Default, shape: RoundedCornerShape = RoundedCornerShape(MaterialTheme.Dimens.medium), focusedBorderColor: Color = MaterialTheme.colorScheme.primary, unfocusedBorderColor: Color = MaterialTheme.colorScheme.outline, cursorColor: Color = MaterialTheme.colorScheme.primary, placeholderColor: Color = MaterialTheme.colorScheme.secondary) {
    OutlinedTextField(value = value, onValueChange = onValueChange, enabled = enabled, placeholder = { Text(text = placeholder, color = placeholderColor) }, singleLine = singleLine, shape = shape, visualTransformation = visualTransformation, keyboardOptions = keyboardOptions, modifier = modifier, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = focusedBorderColor, unfocusedBorderColor = unfocusedBorderColor, cursorColor = cursorColor))
}

@Composable
fun LabeledTextFieldGS(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier, enabled: Boolean = true, visualTransformation: VisualTransformation = VisualTransformation.None, labelColor: Color = MaterialTheme.colorScheme.onBackground) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = labelColor)
        Spacer(modifier = Modifier.height(MaterialTheme.Dimens.small))
        TextFieldGS(value = value, onValueChange = onValueChange, placeholder = placeholder, enabled = enabled, modifier = Modifier.fillMaxWidth(), visualTransformation = visualTransformation)
    }
}

@Composable
fun RoundedButton(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, colorFondo: Color = MaterialTheme.colorScheme.primary, colorTexto: Color = MaterialTheme.colorScheme.onPrimary) {
    Button(onClick = onClick, enabled = enabled, modifier = modifier, colors = ButtonDefaults.buttonColors(containerColor = colorFondo, contentColor = colorTexto), shape = RoundedCornerShape(MaterialTheme.Dimens.small)) {
        Text(text = texto, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun GoogleSignInButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(100), // Bordes estilo pastilla (pill)
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE0E0E0)), // Borde gris muy suave
        shadowElevation = 2.dp // Sombra sutil para dar profundidad
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_google_logo),
                contentDescription = "Logo de Google",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Continuar con Google",
                color = Color(0xFF1F1F1F), // Gris muy oscuro, casi negro
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
            )
        }
    }
}