package com.tfg.taclink.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tfg.taclink.data.model.EstadoSolicitud
import com.tfg.taclink.data.model.Prioridad
import com.tfg.taclink.data.model.SolicitudTac
import com.tfg.taclink.ui.theme.Ambar
import com.tfg.taclink.ui.theme.AmbarSuave
import com.tfg.taclink.ui.theme.Azul100
import com.tfg.taclink.ui.theme.Azul600
import com.tfg.taclink.ui.theme.Borde
import com.tfg.taclink.ui.theme.Gris
import com.tfg.taclink.ui.theme.GrisSuave
import com.tfg.taclink.ui.theme.Rojo
import com.tfg.taclink.ui.theme.RojoSuave
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.TextoTerciario
import com.tfg.taclink.ui.theme.Verde
import com.tfg.taclink.ui.theme.VerdeSuave
import com.tfg.taclink.ui.theme.Violeta
import com.tfg.taclink.ui.theme.VioletaSuave
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Fecha legible a partir de milisegundos. */
fun formatearFecha(millis: Long?): String {
    if (millis == null || millis <= 0L) return "—"
    return SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault()).format(Date(millis))
}

/** Tiempo transcurrido en lenguaje natural: "hace 25 min", "hace 2 h 10 min"... */
fun haceCuanto(millis: Long?): String {
    if (millis == null || millis <= 0L) return "—"
    val min = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0L)
    return when {
        min < 1 -> "ahora"
        min < 60 -> "hace $min min"
        min < 24 * 60 -> if (min % 60 == 0L) "hace ${min / 60} h" else "hace ${min / 60} h ${min % 60} min"
        else -> "hace ${min / (24 * 60)} d"
    }
}

/** Color de texto y de fondo de cada prioridad. */
fun coloresPrioridad(prioridad: Prioridad): Pair<Color, Color> = when (prioridad) {
    Prioridad.ALTA -> Rojo to RojoSuave
    Prioridad.MEDIA -> Ambar to AmbarSuave
    Prioridad.BAJA -> Verde to VerdeSuave
}

/** Color de texto y de fondo de cada estado. */
fun coloresEstado(estado: EstadoSolicitud): Pair<Color, Color> = when (estado) {
    EstadoSolicitud.PENDIENTE -> Ambar to AmbarSuave
    EstadoSolicitud.EN_PROCESO -> Azul600 to Azul100
    EstadoSolicitud.COMPLETADO -> Violeta to VioletaSuave
    EstadoSolicitud.ENVIADO -> Verde to VerdeSuave
    EstadoSolicitud.RECHAZADA -> Rojo to RojoSuave
    EstadoSolicitud.CANCELADA -> Gris to GrisSuave
}

@Composable
fun EtiquetaPrioridad(prioridad: Prioridad) {
    val (color, fondo) = coloresPrioridad(prioridad)
    val texto = when (prioridad) {
        Prioridad.ALTA -> "Prioridad alta"
        Prioridad.MEDIA -> "Prioridad media"
        Prioridad.BAJA -> "Prioridad baja"
    }
    Pastilla(texto, color, fondo)
}

@Composable
fun EtiquetaEstado(estado: EstadoSolicitud) {
    val (color, fondo) = coloresEstado(estado)
    Pastilla(estado.etiqueta, color, fondo, conPunto = false)
}

/**
 * Tarjeta de una solicitud: franja del color de su prioridad, datos del paciente
 * y, debajo, lo que cada servicio necesite ([extra]: botones, informe, imágenes...).
 */
@Composable
fun TarjetaSolicitud(
    sol: SolicitudTac,
    modifier: Modifier = Modifier,
    mostrarProgreso: Boolean = true,
    onClick: (() -> Unit)? = null,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    TarjetaApp(modifier = modifier, acento = coloresPrioridad(sol.prioridad).first, onClick = onClick) {
        CabeceraSolicitud(sol)
        if (mostrarProgreso) {
            Spacer(Modifier.height(14.dp))
            ProgresoSolicitud(sol.estado)
        }
        extra()
    }
}

/** Parte común de la tarjeta de una solicitud (se reutiliza en todas las pantallas del personal). */
@Composable
fun CabeceraSolicitud(sol: SolicitudTac) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(sol.pacienteNombre)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(sol.pacienteNombre, style = MaterialTheme.typography.titleMedium, color = TextoPrincipal)
                Text(
                    "DNI ${sol.pacienteDni} · ${sol.pacienteEdad} años",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
            }
            Text(haceCuanto(sol.creadaAt), style = MaterialTheme.typography.labelSmall, color = TextoTerciario)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EtiquetaPrioridad(sol.prioridad)
            EtiquetaEstado(sol.estado)
        }
        Spacer(Modifier.height(12.dp))

        Surface(color = GrisSuave, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp)) {
                Icon(
                    Icons.Outlined.Description,
                    contentDescription = null,
                    tint = TextoSecundario,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(sol.motivo, style = MaterialTheme.typography.bodyMedium, color = TextoPrincipal)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FilaIcono(Icons.Outlined.Timer, "${sol.tiempoSintomasMin} min desde síntomas")
        }
        Spacer(Modifier.height(4.dp))
        FilaIcono(Icons.Outlined.PersonOutline, "Solicitada por ${sol.creadaPorEmail.ifBlank { "—" }}")
    }
}

/**
 * Progreso de la solicitud en 4 pasos: Solicitada → Aceptada → Informe → Validada.
 * Si se rechazó o canceló, se muestra un aviso en su lugar.
 */
@Composable
fun ProgresoSolicitud(estado: EstadoSolicitud) {
    if (estado == EstadoSolicitud.RECHAZADA || estado == EstadoSolicitud.CANCELADA) return

    val pasos = listOf("Solicitada", "Aceptada", "Informe", "Validada")
    val actual = when (estado) {
        EstadoSolicitud.PENDIENTE -> 0
        EstadoSolicitud.EN_PROCESO -> 1
        EstadoSolicitud.COMPLETADO -> 2
        else -> 3
    }
    val activo = MaterialTheme.colorScheme.primary

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        pasos.forEachIndexed { i, paso ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (i == 0) Color.Transparent else if (i <= actual) activo else Borde)
                    )
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (i <= actual) activo else Borde),
                        contentAlignment = Alignment.Center
                    ) {
                        if (i < actual || (i == actual && i == pasos.lastIndex)) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        } else if (i == actual) {
                            Box(
                                Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (i == pasos.lastIndex) Color.Transparent else if (i < actual) activo else Borde)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    paso,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i <= actual) TextoPrincipal else TextoTerciario,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Historia de la solicitud en vertical, con fecha de cada paso (pantalla de detalle). */
@Composable
fun LineaTiempo(sol: SolicitudTac) {
    data class Paso(val titulo: String, val fecha: Long?, val detalle: String?)

    val pasos = buildList {
        add(Paso("Solicitud creada en Urgencias", sol.creadaAt, sol.creadaPorEmail.ifBlank { null }))
        add(Paso("Aceptada por Radiología", sol.aceptadaAt, sol.aceptadaPorEmail))
        add(Paso("Informe radiológico", sol.informeSubidoAt, sol.informeSubidoPorEmail))
        add(Paso("Validado por Neurología", sol.validadaAt, sol.validadaPorEmail))
        if (sol.estado == EstadoSolicitud.RECHAZADA || sol.estado == EstadoSolicitud.CANCELADA) {
            add(Paso(sol.estado.etiqueta, sol.cerradaAt, sol.rechazoMotivo ?: sol.cerradaPorEmail))
        }
    }

    Column {
        pasos.forEachIndexed { i, paso ->
            val hecho = paso.fecha != null && paso.fecha > 0L
            val cierre = i == pasos.lastIndex &&
                (sol.estado == EstadoSolicitud.RECHAZADA || sol.estado == EstadoSolicitud.CANCELADA)
            val color = when {
                cierre -> Rojo
                hecho -> MaterialTheme.colorScheme.primary
                else -> Borde
            }
            Row {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    if (i != pasos.lastIndex) {
                        Box(
                            Modifier
                                .width(2.dp)
                                .height(44.dp)
                                .background(if (hecho) color.copy(alpha = 0.4f) else Borde)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.padding(bottom = 8.dp)) {
                    Text(
                        paso.titulo,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (hecho) TextoPrincipal else TextoTerciario
                    )
                    Text(
                        if (hecho) formatearFecha(paso.fecha) else "Pendiente",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario
                    )
                    if (hecho && !paso.detalle.isNullOrBlank()) {
                        Text(paso.detalle, style = MaterialTheme.typography.bodySmall, color = TextoTerciario)
                    }
                }
            }
        }
    }
}
