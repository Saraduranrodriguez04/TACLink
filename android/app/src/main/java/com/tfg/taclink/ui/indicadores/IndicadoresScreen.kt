package com.tfg.taclink.ui.indicadores

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.tfg.taclink.data.model.EstadoSolicitud
import com.tfg.taclink.data.repository.SolicitudRepositorio
import com.tfg.taclink.domain.Indicadores
import com.tfg.taclink.domain.ResumenIndicadores
import com.tfg.taclink.ui.components.BarraSuperior
import com.tfg.taclink.ui.components.FilaIcono
import com.tfg.taclink.ui.components.FiltroChips
import com.tfg.taclink.ui.components.IconoEnCaja
import com.tfg.taclink.ui.components.MensajeConIcono
import com.tfg.taclink.ui.components.TarjetaApp
import com.tfg.taclink.ui.components.TarjetaKpi
import com.tfg.taclink.ui.components.TituloSeccion
import com.tfg.taclink.ui.components.coloresEstado
import com.tfg.taclink.ui.theme.Ambar
import com.tfg.taclink.ui.theme.AmbarSuave
import com.tfg.taclink.ui.theme.Azul100
import com.tfg.taclink.ui.theme.Azul50
import com.tfg.taclink.ui.theme.Azul600
import com.tfg.taclink.ui.theme.Borde
import com.tfg.taclink.ui.theme.Gris
import com.tfg.taclink.ui.theme.Rojo
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.Turquesa100
import com.tfg.taclink.ui.theme.Turquesa600
import com.tfg.taclink.ui.theme.Verde
import com.tfg.taclink.ui.theme.VerdeSuave
import com.tfg.taclink.ui.theme.Violeta
import com.tfg.taclink.ui.theme.VioletaSuave
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class Rango(val etiqueta: String) { HOY("Hoy"), AYER("Ayer"), D7("7 días"), D30("30 días"), DIA("Elegir día") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndicadoresScreen(onVolver: () -> Unit) {
    var rango by remember { mutableStateOf(Rango.HOY) }
    var diaElegido by remember { mutableLongStateOf(Indicadores.inicioDelDia(System.currentTimeMillis())) }
    var mostrarCalendario by remember { mutableStateOf(false) }

    var resumen by remember { mutableStateOf<ResumenIndicadores?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    val calendarioState = rememberDatePickerState(initialSelectedDateMillis = diaElegido)

    // Se vuelve a suscribir al cambiar de rango y cierra el listener anterior.
    DisposableEffect(rango, diaElegido) {
        cargando = true
        val (inicio, fin) = intervalo(rango, diaElegido)
        val registro = SolicitudRepositorio.escucharRango(
            inicioMillis = inicio,
            finMillis = fin,
            onChange = { lista ->
                resumen = Indicadores.calcular(lista, inicio, fin)
                cargando = false
                error = null
            },
            onError = {
                error = it
                cargando = false
            }
        )
        onDispose { registro.remove() }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Indicadores", subtitulo = "Tiempos y volumen del proceso TAC", onVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FiltroChips(
                opciones = Rango.entries.map { it to it.etiqueta },
                seleccion = rango,
                onSeleccion = { r ->
                    rango = r
                    if (r == Rango.DIA) mostrarCalendario = true
                }
            )
            if (rango == Rango.DIA) {
                FilaIcono(
                    Icons.Outlined.CalendarToday,
                    SimpleDateFormat("EEEE, d 'de' MMMM yyyy", Locale.getDefault()).format(Date(diaElegido)),
                    Azul600
                )
            }

            val r = resumen
            when {
                cargando -> Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
                error != null -> MensajeConIcono(Icons.Outlined.Assessment, "No se pudieron cargar", error ?: "", Rojo, Azul50)
                r != null -> ContenidoIndicadores(r)
            }
        }
    }

    if (mostrarCalendario) {
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                Button(onClick = {
                    calendarioState.selectedDateMillis?.let { diaElegido = Indicadores.inicioDelDia(it) }
                    mostrarCalendario = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = calendarioState)
        }
    }
}

@Composable
private fun ContenidoIndicadores(r: ResumenIndicadores) {
    fun f(valor: Double?) = valor?.let { String.format(Locale.getDefault(), "%.0f min", it) } ?: "—"
    fun n(e: EstadoSolicitud) = r.porEstado[e] ?: 0

    val conInforme = n(EstadoSolicitud.COMPLETADO) + n(EstadoSolicitud.ENVIADO)
    val pctInforme = if (r.total > 0) (conInforme * 100.0 / r.total).roundToInt() else 0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // KPIs principales
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TarjetaKpi("Solicitudes", r.total.toString(), Icons.Outlined.Assessment, Azul600, Azul100, Modifier.weight(1f))
            TarjetaKpi("Con informe", "$pctInforme %", Icons.Outlined.Description, Violeta, VioletaSuave, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TarjetaKpi("Puerta → informe", f(r.mediaHastaInformeMin), Icons.Outlined.Timer, Turquesa600, Turquesa100, Modifier.weight(1f))
            TarjetaKpi("Validadas", n(EstadoSolicitud.ENVIADO).toString(), Icons.Outlined.Verified, Verde, VerdeSuave, Modifier.weight(1f))
        }

        // Por estado
        TituloSeccion("Solicitudes por estado")
        TarjetaApp {
            val estados = listOf(
                EstadoSolicitud.PENDIENTE, EstadoSolicitud.EN_PROCESO, EstadoSolicitud.COMPLETADO, EstadoSolicitud.ENVIADO
            )
            val cerradas = n(EstadoSolicitud.RECHAZADA) + n(EstadoSolicitud.CANCELADA)
            GraficoBarras(
                valores = estados.map { n(it) } + cerradas,
                colores = estados.map { coloresEstado(it).first } + Gris
            )
            Spacer(Modifier.height(12.dp))
            (estados.map { it.etiqueta to coloresEstado(it).first } + ("Rechazadas / canceladas" to Gris))
                .zip(estados.map { n(it) } + cerradas)
                .forEach { (par, valor) -> Leyenda(par.first, par.second, valor) }
        }

        // Por día
        if (r.porDia.size > 1) {
            TituloSeccion("Solicitudes por día")
            TarjetaApp { GraficoLinea(r.porDia, Azul600) }
        }

        // Tiempos
        TituloSeccion("Tiempos medios del proceso")
        TarjetaApp {
            FilaTiempo("Desde el primer síntoma", f(r.mediaSintomasMin), Icons.Outlined.Timer, Rojo, Azul50)
            FilaTiempo("En cola (solicitud → aceptada)", f(r.mediaColaMin), Icons.Outlined.HourglassEmpty, Ambar, AmbarSuave)
            FilaTiempo("Solicitud → informe radiológico", f(r.mediaHastaInformeMin), Icons.Outlined.Description, Violeta, VioletaSuave)
            FilaTiempo("Solicitud → validación Neurología", f(r.mediaHastaValidacionMin), Icons.Outlined.Verified, Verde, VerdeSuave)
        }
    }
}

@Composable
private fun Leyenda(texto: String, color: Color, valor: Int) {
    Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Text(texto, style = MaterialTheme.typography.bodySmall, color = TextoSecundario, modifier = Modifier.weight(1f))
        Text(valor.toString(), style = MaterialTheme.typography.labelLarge, color = TextoPrincipal)
    }
}

@Composable
private fun FilaTiempo(
    titulo: String,
    valor: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    fondo: Color
) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconoEnCaja(icono, color, fondo, tamano = 36.dp)
        Spacer(Modifier.width(12.dp))
        Text(titulo, style = MaterialTheme.typography.bodyMedium, color = TextoPrincipal, modifier = Modifier.weight(1f))
        Text(valor, style = MaterialTheme.typography.titleMedium, color = TextoPrincipal)
    }
}

/** [inicio, fin) del rango elegido. */
private fun intervalo(rango: Rango, diaElegido: Long): Pair<Long, Long> {
    val hoy = Indicadores.inicioDelDia(System.currentTimeMillis())
    val unDia = 24L * 60 * 60 * 1000
    fun mas(dias: Int, desde: Long) = Calendar.getInstance().apply {
        timeInMillis = desde
        add(Calendar.DAY_OF_YEAR, dias)
    }.timeInMillis
    return when (rango) {
        Rango.HOY -> hoy to mas(1, hoy)
        Rango.AYER -> mas(-1, hoy) to hoy
        Rango.D7 -> mas(-6, hoy) to mas(1, hoy)
        Rango.D30 -> mas(-29, hoy) to mas(1, hoy)
        Rango.DIA -> diaElegido to (diaElegido + unDia)
    }
}

/** Barras verticales, una por estado, cada una con su color. */
@Composable
private fun GraficoBarras(valores: List<Int>, colores: List<Color>) {
    val maximo = (valores.maxOrNull() ?: 0).coerceAtLeast(1)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        // Líneas guía horizontales
        for (i in 0..3) {
            val y = size.height * i / 3f
            drawLine(Borde, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
        }
        val hueco = size.width * 0.06f
        val ancho = (size.width - hueco * (valores.size + 1)) / valores.size
        valores.forEachIndexed { i, v ->
            val alto = (v.toFloat() / maximo * size.height).coerceAtLeast(if (v > 0) 6f else 0f)
            drawRoundRect(
                color = colores[i],
                topLeft = Offset(hueco + i * (ancho + hueco), size.height - alto),
                size = Size(ancho, alto),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
    }
}

/** Línea con área sombreada debajo. */
@Composable
private fun GraficoLinea(datos: List<Pair<Long, Int>>, color: Color) {
    val maximo = (datos.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    val formato = SimpleDateFormat("dd/MM", Locale.getDefault())
    Column {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val margen = 8f
            val w = size.width - margen * 2
            val h = size.height - margen * 2
            val puntos = datos.mapIndexed { i, (_, valor) ->
                Offset(
                    margen + i.toFloat() / (datos.size - 1) * w,
                    margen + (1f - valor.toFloat() / maximo) * h
                )
            }
            val area = Path().apply {
                moveTo(puntos.first().x, size.height)
                puntos.forEach { lineTo(it.x, it.y) }
                lineTo(puntos.last().x, size.height)
                close()
            }
            drawPath(area, color.copy(alpha = 0.12f))
            val linea = Path().apply {
                moveTo(puntos.first().x, puntos.first().y)
                puntos.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(linea, color, style = Stroke(width = 5f))
            puntos.forEach {
                drawCircle(Color.White, radius = 7f, center = it)
                drawCircle(color, radius = 5f, center = it)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formato.format(Date(datos.first().first)), style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
            Text(formato.format(Date(datos.last().first)), style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
        }
    }
}
