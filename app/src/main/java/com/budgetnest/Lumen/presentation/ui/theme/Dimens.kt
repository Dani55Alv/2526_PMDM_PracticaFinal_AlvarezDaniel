package com.budgetnest.Lumen.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Clase de datos que define las dimensiones estándar de Lumen.
 */
data class Dimens(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp,
    val paddingSmall: Dp = 8.dp,
    val paddingMedium: Dp = 16.dp,
    val paddingLarge: Dp = 24.dp,
    val cardElevation: Dp = 4.dp,
    val buttonHeightMedium : Dp = 56.dp
)

// Configuraciones según tamaño de pantalla
val CompactDimens = Dimens(
    paddingSmall = 8.dp,
    paddingMedium = 16.dp,
    paddingLarge = 24.dp
)

val MediumDimens = Dimens(
    paddingSmall = 12.dp,
    paddingMedium = 24.dp,
    paddingLarge = 36.dp
)

val ExpandedDimens = Dimens(
    paddingSmall = 16.dp,
    paddingMedium = 32.dp,
    paddingLarge = 48.dp
)

// --- Lógica de Integración (Lo que hace que MaterialTheme.Dimens funcione) ---

/**
 * Creamos el CompositionLocal para almacenar las dimensiones actuales.
 */

 val LocalAppDimens = staticCompositionLocalOf { Dimens() }


/**
 * Extensión para MaterialTheme que permite acceder a Dimens desde cualquier Composable.
 */
val MaterialTheme.Dimens: Dimens
    @Composable
    @ReadOnlyComposable
    get() = LocalAppDimens.current

