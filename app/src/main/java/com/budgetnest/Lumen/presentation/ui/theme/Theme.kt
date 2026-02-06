package com.budgetnest.Lumen.presentation.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

//private val LocalDimens = staticCompositionLocalOf { Dimens() } esta linea la tenemos publica en dimens

// Esquema para MODO OSCURO
private val DarkColorScheme = darkColorScheme(
    primary = BlueDarkSecondary,   // Azul más brillante para que resalte
    secondary = BlueDarkPrimary,
    background = BlueDarkBackground,
    surface = BlueDarkBackground,
    onPrimary = White,
    onBackground = White,
    onSurface = White
)

// Esquema para MODO CLARO
private val LightColorScheme = lightColorScheme(
    primary = BlueLightPrimary,
    secondary = BlueLightSecondary,
    background = BlueLightBackground,
    surface = BlueLightBackground,
    onPrimary = White,
    onBackground = Black,
    onSurface = Black
)

@Composable
fun LumenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disponible en Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // 1. Lógica de Color (Soporta Material You)
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // 2. Lógica para diseño adaptativo (Dimensiones)
    // Obtenemos el ancho de la pantalla actual
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp.dp

    // Clasificamos según los breakpoints oficiales de Material Design
    val dimens = when {
        screenWidthDp < 600.dp -> CompactDimens
        screenWidthDp < 840.dp -> MediumDimens
        else -> ExpandedDimens
    }


    @Composable
    fun ProvideDimensions(
        dimens: Dimens,
        content: @Composable () -> Unit) {

        val dimensionSet = remember { dimens }

        // Permite proporcionar las dimensiones a lo largo del arbol de compose.
        CompositionLocalProvider(LocalAppDimens provides dimensionSet, content = content)
    }

    // 3. Proveedor de Dimensiones y MaterialTheme
    // Usamos ProvideDimensions para inyectar nuestras dimens personalizadas
    ProvideDimensions(dimens = dimens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }


}