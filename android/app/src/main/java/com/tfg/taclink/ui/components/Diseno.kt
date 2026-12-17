package com.tfg.taclink.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.tfg.taclink.ui.theme.Azul50
import com.tfg.taclink.ui.theme.Azul600
import com.tfg.taclink.ui.theme.Azul700
import com.tfg.taclink.ui.theme.Borde
import com.tfg.taclink.ui.theme.Rojo
import com.tfg.taclink.ui.theme.RojoSuave
import com.tfg.taclink.ui.theme.Superficie
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.Turquesa600

/*
 * Componentes visuales genéricos de TACLink (sin lógica de negocio).
 * Todas las pantallas los reutilizan para que la app tenga un aspecto uniforme.
 */

/** Degradado de marca: cabeceras, login y tarjetas destacadas. */
val DegradadoMarca: Brush
    get() = Brush.linearGradient(listOf(Azul700, Azul600, Turquesa600))

/** Logotipo: icono de cerebro sobre un cuadrado redondeado. */
@Composable
fun LogoApp(tamano: Dp = 56.dp, fondoClaro: Boolean = true) {
    Box(
        modifier = Modifier
            .size(tamano)
            .clip(RoundedCornerShape(tamano * 0.3f))
            .then(
                if (fondoClaro) Modifier.background(Color.White)
                else Modifier.background(DegradadoMarca)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Psychology,
            contentDescription = null,
            tint = if (fondoClaro) Azul600 else Color.White,
            modifier = Modifier.size(tamano * 0.6f)
        )
    }
}

/** Contenedor blanco con borde suave. [acento] pinta una franja de color a la izquierda. */
@Composable
fun TarjetaApp(
    modifier: Modifier = Modifier,
    acento: Color? = null,
    onClick: (() -> Unit)? = null,
    relleno: Dp = 16.dp,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = Superficie,
        border = BorderStroke(1.dp, Borde),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .then(
                    if (acento != null) {
                        Modifier.drawBehind {
                            drawRect(color = acento, size = Size(5.dp.toPx(), size.height))
                        }
                    } else {
                        Modifier
                    }
                )
                .padding(start = if (acento != null) relleno + 4.dp else relleno, end = relleno, top = relleno, bottom = relleno),
            content = contenido
        )
    }
}

/** Pastilla de color (prioridad, estado...). */
@Composable
fun Pastilla(texto: String, color: Color, fondo: Color, conPunto: Boolean = true) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(fondo)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (conPunto) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(texto, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

/** Círculo con las iniciales de una persona. */
@Composable
fun Avatar(nombre: String, tamano: Dp = 44.dp, color: Color = Azul600, fondo: Color = Azul50) {
    val iniciales = nombre.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifBlank { "?" }
    Box(
        modifier = Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Text(iniciales, style = MaterialTheme.typography.titleSmall, color = color)
    }
}

/** Icono dentro de un cuadrado redondeado de color suave. */
@Composable
fun IconoEnCaja(icono: ImageVector, color: Color, fondo: Color, tamano: Dp = 40.dp) {
    Box(
        modifier = Modifier
            .size(tamano)
            .clip(RoundedCornerShape(12.dp))
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(tamano * 0.55f))
    }
}

/** Fila con icono pequeño y texto secundario. */
@Composable
fun FilaIcono(icono: ImageVector, texto: String, color: Color = TextoSecundario) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.bodySmall, color = color)
    }
}

/** Título de una sección dentro de una pantalla. */
@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier, detalle: String? = null) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(texto, style = MaterialTheme.typography.titleMedium, color = TextoPrincipal, modifier = Modifier.weight(1f))
        if (detalle != null) {
            Text(detalle, style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
        }
    }
}

/** Botón principal: alto, redondeado y con icono opcional. */
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true,
    cargando: Boolean = false,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Button(
        onClick = onClick,
        enabled = enabled && !cargando,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
        } else {
            if (icono != null) {
                Icon(icono, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Botón secundario con borde. */
@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, Borde),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color, containerColor = Superficie),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

/** Campo de texto con el estilo de la app (fondo blanco, borde suave, icono opcional). */
@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    error: String? = null,
    ayuda: String? = null,
    placeholder: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    lineas: Int = 1,
    enabled: Boolean = true,
    transformacion: VisualTransformation = VisualTransformation.None,
    accionFinal: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        placeholder = placeholder?.let { texto -> @Composable { Text(texto) } },
        leadingIcon = icono?.let { ic -> @Composable { Icon(ic, contentDescription = null) } },
        trailingIcon = accionFinal,
        isError = error != null,
        supportingText = (error ?: ayuda)?.let { texto -> @Composable { Text(texto) } },
        singleLine = lineas == 1,
        minLines = lineas,
        enabled = enabled,
        visualTransformation = transformacion,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Borde,
            focusedContainerColor = Superficie,
            unfocusedContainerColor = Superficie,
            disabledContainerColor = Superficie
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Tarjeta pequeña de indicador: icono, número grande y descripción. */
@Composable
fun TarjetaKpi(
    titulo: String,
    valor: String,
    icono: ImageVector,
    color: Color,
    fondo: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = Superficie,
        border = BorderStroke(1.dp, Borde)
    ) {
        Column(Modifier.padding(14.dp)) {
            IconoEnCaja(icono, color, fondo, tamano = 34.dp)
            Spacer(Modifier.height(10.dp))
            Text(valor, style = MaterialTheme.typography.headlineSmall, color = TextoPrincipal)
            Text(titulo, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
        }
    }
}

/** Fila de filtros tipo "chip". [T] puede ser nullable (null = "Todos"). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> FiltroChips(opciones: List<Pair<T, String>>, seleccion: T, onSeleccion: (T) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        opciones.forEach { (valor, texto) ->
            val elegido = valor == seleccion
            FilterChip(
                selected = elegido,
                onClick = { onSeleccion(valor) },
                label = { Text(texto, style = MaterialTheme.typography.labelLarge) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Superficie,
                    labelColor = TextoSecundario,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = elegido,
                    borderColor = Borde,
                    selectedBorderColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

/** Miniaturas de imágenes; al tocar una se abre a pantalla completa. */
@Composable
fun GaleriaImagenes(urls: List<String>, alto: Dp = 88.dp) {
    var abierta by remember { mutableStateOf<String?>(null) }

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        urls.forEach { url ->
            AsyncImage(
                model = url,
                contentDescription = "Imagen TAC",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(alto)
                    .clip(MaterialTheme.shapes.medium)
                    .background(Color.Black)
                    .clickable { abierta = url }
            )
        }
    }

    abierta?.let { url ->
        Dialog(
            onDismissRequest = { abierta = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = url,
                    contentDescription = "Imagen TAC ampliada",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { abierta = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = Color.White)
                }
            }
        }
    }
}

/**
 * Muestra cargando / error / lista vacía, o el contenido.
 * Evita repetir los mismos cuatro casos en cada pantalla.
 */
@Composable
fun EstadoDeCarga(
    cargando: Boolean,
    error: String?,
    vacio: Boolean,
    mensajeVacio: String,
    icono: ImageVector = Icons.Outlined.Inbox,
    contenido: @Composable () -> Unit
) {
    when {
        cargando -> Centrado { CircularProgressIndicator() }
        error != null -> Centrado {
            MensajeConIcono(Icons.Outlined.ErrorOutline, "Algo ha fallado", error, Rojo, RojoSuave)
        }
        vacio -> Centrado {
            MensajeConIcono(icono, "Nada por aquí", mensajeVacio, Azul600, Azul50)
        }
        else -> contenido()
    }
}

@Composable
fun MensajeConIcono(icono: ImageVector, titulo: String, texto: String, color: Color, fondo: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(fondo),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, color = TextoPrincipal)
        Spacer(Modifier.height(4.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Centrado(contenido: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) { contenido() }
}

/** Dato de una ficha: icono, etiqueta pequeña y valor. */
@Composable
fun FilaDato(etiqueta: String, valor: String, icono: ImageVector? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            IconoEnCaja(icono, Azul600, Azul50, tamano = 36.dp)
            Spacer(Modifier.width(12.dp))
        }
        Column {
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
            Text(valor, style = MaterialTheme.typography.bodyLarge, color = TextoPrincipal)
        }
    }
}
