package com.tfg.taclink.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Tema de TACLink. Se usa siempre el esquema claro y sin "dynamic color":
 * antes la app cogía los colores del fondo de pantalla del móvil y cada dispositivo
 * la veía distinta. Una app clínica necesita una identidad fija y colores con significado.
 */
private val esquemaClaro = lightColorScheme(
    primary = Azul600,
    onPrimary = Superficie,
    primaryContainer = Azul100,
    onPrimaryContainer = Azul900,
    secondary = Turquesa600,
    onSecondary = Superficie,
    secondaryContainer = Turquesa100,
    onSecondaryContainer = Turquesa900,
    tertiary = Violeta,
    onTertiary = Superficie,
    tertiaryContainer = VioletaSuave,
    onTertiaryContainer = Violeta,
    error = Rojo,
    onError = Superficie,
    errorContainer = RojoSuave,
    onErrorContainer = Rojo,
    background = Fondo,
    onBackground = TextoPrincipal,
    surface = Superficie,
    onSurface = TextoPrincipal,
    surfaceVariant = GrisSuave,
    onSurfaceVariant = TextoSecundario,
    outline = TextoTerciario,
    outlineVariant = Borde,
    surfaceContainerLowest = Superficie,
    surfaceContainerLow = Superficie,
    surfaceContainer = Superficie,
    surfaceContainerHigh = Superficie,
    surfaceContainerHighest = GrisSuave
)

val FormasTacLink = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TacLinkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = esquemaClaro,
        typography = AppTypography,
        shapes = FormasTacLink,
        content = content
    )
}
