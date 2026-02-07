package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.presentation.ui.theme.Dimens // Importa tu extensión

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit = {},
    onLoginSuccess: () -> Unit = {}
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background, // Usa tu azul claro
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
                    .padding(top = 50.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.large))

                Text(
                    text = stringResource(R.string.inicia_sesion_lumen),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary // Azul principal
                )

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.extraLarge))

                // Campo Username
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Nombre de usuario") },
                    placeholder = { Text("Introduce tu nombre de usuario") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 50.dp)
                        .padding(bottom = 35.dp),

                    singleLine = true
                )

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.small))

                // Campo Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    placeholder = { Text("Introduce tu contraseña") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 50.dp)
                    ,
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(MaterialTheme.Dimens.large))

                Button(
                    onClick= onLoginSuccess,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp), // Altura estándar de botón
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {

                    Text("Iniciar Sesión")
                }

                Spacer(modifier = Modifier
                    .height(MaterialTheme.Dimens.large)
                    .padding(top = 35.dp))
                TextButton(onClick = onNavigateToRegister) {
                    Text(
                        text = "Registrarse",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }


                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "Lumen Corp",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = MaterialTheme.Dimens.paddingMedium)
                )
            }
        }

        @Composable
        fun TextFieldGS(
            value: String,
            onValueChange: (String) -> Unit,
            placeholder: String,
            modifier: Modifier = Modifier,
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
                placeholder = {
                    Text(
                        text = placeholder,
                        color = placeholderColor
                    )
                },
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
            singleLine: Boolean = true,
            visualTransformation: VisualTransformation = VisualTransformation.None,
            keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
            shape: RoundedCornerShape = RoundedCornerShape(16.dp),
            focusedBorderColor: Color = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor: Color = MaterialTheme.colorScheme.outline,
            cursorColor: Color = MaterialTheme.colorScheme.primary,
            placeholderColor: Color = MaterialTheme.colorScheme.secondary,
            labelColor: Color = MaterialTheme.colorScheme.onBackground,
            spacerHeight: Dp = MaterialTheme.Dimens.small
        ) {
            val dimens = MaterialTheme.Dimens

            Column(modifier = modifier) {
                // Label
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = labelColor,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(spacerHeight))

                // TextField
                TextFieldGS(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = placeholder,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = singleLine,
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    shape = shape,
                    focusedBorderColor = focusedBorderColor,
                    unfocusedBorderColor = unfocusedBorderColor,
                    cursorColor = cursorColor,
                    placeholderColor = placeholderColor
                )
            }
        }



    }


    @Composable
    fun BaseBoton(
        texto: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        colorFondo: Color = MaterialTheme.colorScheme.primary, // Color por defecto
        colorTexto: Color = MaterialTheme.colorScheme.onPrimary,
        shape: RoundedCornerShape
    ) {
        Button(
            onClick = onClick,
            modifier = modifier,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorFondo,
                contentColor = colorTexto
            ),
            shape = shape
        ) {
            Text(text = texto,style = MaterialTheme.typography.titleMedium)
        }
    }

    @Composable
    fun RoundedButton(
        texto: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        shape: RoundedCornerShape = RoundedCornerShape(MaterialTheme.Dimens.small),
        colorFondo: Color = MaterialTheme.colorScheme.primary, // Color por defecto
        colorTexto: Color = MaterialTheme.colorScheme.onPrimary,
    ) {
        BaseBoton(
            texto = texto,
            onClick = onClick,
            colorFondo = colorFondo,
            colorTexto = colorTexto,
            shape = shape,
            modifier = modifier
        )
    }
}