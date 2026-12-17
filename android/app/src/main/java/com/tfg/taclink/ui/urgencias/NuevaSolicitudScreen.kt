package com.tfg.taclink.ui.urgencias

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tfg.taclink.data.model.Prioridad
import com.tfg.taclink.data.repository.SolicitudRepositorio
import com.tfg.taclink.domain.CalculadoraPrioridad
import com.tfg.taclink.domain.Validaciones
import com.tfg.taclink.ui.components.BarraSuperior
import com.tfg.taclink.ui.components.BotonPrincipal
import com.tfg.taclink.ui.components.CampoTexto
import com.tfg.taclink.ui.components.IconoEnCaja
import com.tfg.taclink.ui.components.TarjetaApp
import com.tfg.taclink.ui.components.TituloSeccion
import com.tfg.taclink.ui.components.coloresPrioridad
import com.tfg.taclink.ui.theme.Borde
import com.tfg.taclink.ui.theme.Superficie
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.Verde
import kotlinx.coroutines.launch

@Composable
fun NuevaSolicitudScreen(onVolver: () -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var dni by rememberSaveable { mutableStateOf("") }
    var edad by rememberSaveable { mutableStateOf("") }
    var motivo by rememberSaveable { mutableStateOf("") }
    var tiempo by rememberSaveable { mutableStateOf("") }

    var errNombre by remember { mutableStateOf<String?>(null) }
    var errDni by remember { mutableStateOf<String?>(null) }
    var errEdad by remember { mutableStateOf<String?>(null) }
    var errMotivo by remember { mutableStateOf<String?>(null) }
    var errTiempo by remember { mutableStateOf<String?>(null) }

    var enviando by remember { mutableStateOf(false) }
    var enviadaOk by remember { mutableStateOf(false) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Vista previa de la prioridad mientras se escribe (la misma regla que se guardará).
    val tiempoInt = tiempo.trim().toIntOrNull()
    val prioridadPrevista = CalculadoraPrioridad.calcular(tiempoInt ?: 0, motivo)

    fun validar(): Boolean {
        errNombre = if (nombre.isBlank()) "Campo obligatorio" else null
        errDni = when {
            dni.isBlank() -> "Campo obligatorio"
            !Validaciones.dniValido(dni) -> "DNI/NIE no válido (8 números y letra)"
            else -> null
        }
        val edadInt = edad.trim().toIntOrNull()
        errEdad = when {
            edad.isBlank() -> "Campo obligatorio"
            edadInt == null || edadInt !in 0..120 -> "Edad no válida"
            else -> null
        }
        errMotivo = if (motivo.isBlank()) "Campo obligatorio" else null
        errTiempo = when {
            tiempo.isBlank() -> "Campo obligatorio"
            tiempoInt == null || tiempoInt < 0 -> "Valor no válido"
            else -> null
        }
        return listOf(errNombre, errDni, errEdad, errMotivo, errTiempo).all { it == null }
    }

    fun enviar() {
        if (enviando || !validar()) return
        enviando = true
        SolicitudRepositorio.crear(
            pacienteNombre = nombre,
            pacienteDni = dni,
            pacienteEdad = edad.trim().toInt(),
            motivo = motivo,
            tiempoSintomasMin = tiempo.trim().toInt(),
            prioridad = prioridadPrevista,
            onOk = {
                enviando = false
                enviadaOk = true
            },
            onError = { msg ->
                enviando = false
                scope.launch { snackbar.showSnackbar("Error al enviar: $msg") }
            }
        )
    }

    Scaffold(
        topBar = {
            BarraSuperior(titulo = "Nueva solicitud", subtitulo = "TAC craneal · Código Ictus", onVolver = onVolver)
        },
        bottomBar = {
            // Botón fijo abajo: siempre visible aunque el formulario sea largo.
            Surface(color = Superficie, shadowElevation = 8.dp) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Superficie)
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    BotonPrincipal(
                        texto = "Enviar a Radiología",
                        onClick = { enviar() },
                        icono = Icons.AutoMirrored.Outlined.Send,
                        cargando = enviando
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaPrioridad(prioridadPrevista)

            TituloSeccion("Datos del paciente")
            TarjetaApp {
                CampoTexto(nombre, { nombre = it; errNombre = null }, "Nombre y apellidos", icono = Icons.Outlined.Person, error = errNombre)
                Spacer(Modifier.height(8.dp))
                CampoTexto(dni, { dni = it; errDni = null }, "DNI / NIE", icono = Icons.Outlined.Badge, error = errDni)
                Spacer(Modifier.height(8.dp))
                CampoTexto(
                    edad, { edad = it; errEdad = null }, "Edad",
                    icono = Icons.Outlined.Cake, error = errEdad, teclado = KeyboardType.Number
                )
            }

            TituloSeccion("Datos clínicos")
            TarjetaApp {
                CampoTexto(
                    motivo, { motivo = it; errMotivo = null }, "Motivo / síntomas",
                    icono = Icons.Outlined.Description, error = errMotivo, lineas = 3,
                    ayuda = "Ej.: pérdida de fuerza, convulsión, pérdida de conciencia"
                )
                Spacer(Modifier.height(8.dp))
                CampoTexto(
                    tiempo, { tiempo = it; errTiempo = null }, "Minutos desde el primer síntoma",
                    icono = Icons.Outlined.Timer, error = errTiempo, teclado = KeyboardType.Number
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (enviadaOk) {
        AlertDialog(
            onDismissRequest = {},
            icon = { Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Verde) },
            title = { Text("Solicitud enviada") },
            text = { Text("La solicitud de TAC se ha registrado y Radiología ya la ve en su lista.") },
            confirmButton = {
                Button(onClick = {
                    enviadaOk = false
                    onVolver()
                }) { Text("Aceptar") }
            }
        )
    }
}

/** Prioridad calculada en directo, con el color de su nivel. */
@Composable
private fun TarjetaPrioridad(prioridad: Prioridad) {
    val (color, fondo) = coloresPrioridad(prioridad)
    val (titulo, texto) = when (prioridad) {
        Prioridad.ALTA -> "Prioridad alta" to "Signos de alarma o 60 min o más de evolución: atención inmediata."
        Prioridad.MEDIA -> "Prioridad media" to "Entre 30 y 59 min de evolución: tras las de prioridad alta."
        Prioridad.BAJA -> "Prioridad baja" to "Sin signos de alarma. Se recalcula mientras escribes."
    }
    Surface(
        color = fondo,
        shape = MaterialTheme.shapes.large,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoEnCaja(Icons.Outlined.Speed, color, Superficie, tamano = 44.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Prioridad calculada", style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
                Text(titulo, style = MaterialTheme.typography.titleMedium, color = color)
                Text(texto, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
        }
    }
}
