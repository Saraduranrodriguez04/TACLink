package com.tfg.taclink.ui.urgencias

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tfg.taclink.data.model.EstadoSolicitud
import com.tfg.taclink.data.model.Prioridad
import com.tfg.taclink.data.model.SolicitudTac
import com.tfg.taclink.data.repository.SolicitudRepositorio
import com.tfg.taclink.ui.components.BarraSuperior
import com.tfg.taclink.ui.components.BotonSecundario
import com.tfg.taclink.ui.components.EstadoDeCarga
import com.tfg.taclink.ui.components.FiltroChips
import com.tfg.taclink.ui.components.FilaIcono
import com.tfg.taclink.ui.components.TarjetaKpi
import com.tfg.taclink.ui.components.TarjetaSolicitud
import com.tfg.taclink.ui.components.formatearFecha
import com.tfg.taclink.ui.theme.Ambar
import com.tfg.taclink.ui.theme.AmbarSuave
import com.tfg.taclink.ui.theme.Azul100
import com.tfg.taclink.ui.theme.Azul600
import com.tfg.taclink.ui.theme.Rojo
import com.tfg.taclink.ui.theme.RojoSuave
import com.tfg.taclink.ui.theme.Verde
import com.tfg.taclink.ui.theme.VerdeSuave
import kotlinx.coroutines.launch

/**
 * Urgencias: crea solicitudes y sigue su estado.
 * Cambios respecto a la versión anterior:
 * - Ya no marca "En proceso" ni "Atendida" (eso lo hace Radiología; ATENDIDA no existía en el resto de la app).
 * - "Eliminar" pasa a "Cancelar" y solo si aún está PENDIENTE (no se pierde la trazabilidad).
 */
@Composable
fun UrgenciasScreen(
    onNuevaSolicitud: () -> Unit,
    onIndicadores: () -> Unit,
    onVolver: (() -> Unit)?,
    onCerrarSesion: () -> Unit
) {
    var solicitudes by remember { mutableStateOf<List<SolicitudTac>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var filtro by remember { mutableStateOf<EstadoSolicitud?>(null) } // null = todas
    var aCancelar by remember { mutableStateOf<SolicitudTac?>(null) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val registro = SolicitudRepositorio.escucharTodas(
            onChange = {
                solicitudes = it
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

    val visibles = remember(solicitudes, filtro) {
        solicitudes
            .filter { filtro == null || it.estado == filtro }
            .sortedWith(
                compareBy<SolicitudTac> { it.estado.esFinal }          // abiertas primero
                    .thenByDescending { it.prioridad.peso }
                    .thenByDescending { it.creadaAt }
            )
    }

    val opcionesFiltro: List<Pair<EstadoSolicitud?, String>> =
        listOf<Pair<EstadoSolicitud?, String>>(null to "Todas") + EstadoSolicitud.entries.map { it to it.etiqueta }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Urgencias",
                subtitulo = "Solicitudes de TAC craneal",
                onVolver = onVolver,
                onIndicadores = onIndicadores,
                onCerrarSesion = onCerrarSesion
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevaSolicitud,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nueva solicitud") }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            EstadoDeCarga(
                cargando = cargando,
                error = error,
                vacio = false,
                mensajeVacio = ""
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TarjetaKpi(
                                "Pendientes",
                                solicitudes.count { it.estado == EstadoSolicitud.PENDIENTE }.toString(),
                                Icons.Outlined.HourglassEmpty, Ambar, AmbarSuave, Modifier.weight(1f)
                            )
                            TarjetaKpi(
                                "Prioridad alta",
                                solicitudes.count { it.prioridad == Prioridad.ALTA && !it.estado.esFinal }.toString(),
                                Icons.Outlined.PriorityHigh, Rojo, RojoSuave, Modifier.weight(1f)
                            )
                            TarjetaKpi(
                                "Validadas",
                                solicitudes.count { it.estado == EstadoSolicitud.ENVIADO }.toString(),
                                Icons.Outlined.CheckCircle, Verde, VerdeSuave, Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        FiltroChips(opciones = opcionesFiltro, seleccion = filtro, onSeleccion = { filtro = it })
                    }
                    if (visibles.isEmpty()) {
                        item {
                            Text(
                                "No hay solicitudes para este filtro.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    }
                    items(visibles, key = { it.id }) { sol ->
                        TarjetaSolicitud(sol) {
                            if (sol.aceptadaAt != null) {
                                Spacer(Modifier.height(10.dp))
                                FilaIcono(
                                    Icons.Outlined.CheckCircle,
                                    "Aceptada por Radiología · ${formatearFecha(sol.aceptadaAt)}",
                                    Azul600
                                )
                            }
                            if (sol.estado == EstadoSolicitud.RECHAZADA) {
                                Spacer(Modifier.height(10.dp))
                                FilaIcono(Icons.Outlined.Block, "Rechazada: ${sol.rechazoMotivo ?: "sin motivo"}", Rojo)
                            }
                            if (sol.estado == EstadoSolicitud.PENDIENTE) {
                                Spacer(Modifier.height(14.dp))
                                BotonSecundario(
                                    texto = "Cancelar solicitud",
                                    onClick = { aCancelar = sol },
                                    color = Rojo
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    aCancelar?.let { sol ->
        AlertDialog(
            onDismissRequest = { aCancelar = null },
            icon = { Icon(Icons.Outlined.Block, contentDescription = null, tint = Rojo) },
            title = { Text("Cancelar solicitud") },
            text = { Text("¿Cancelar la solicitud de ${sol.pacienteNombre}? Quedará registrada como cancelada.") },
            confirmButton = {
                Button(
                    onClick = {
                        aCancelar = null
                        SolicitudRepositorio.cancelar(
                            sol = sol,
                            onOk = { scope.launch { snackbar.showSnackbar("Solicitud cancelada") } },
                            onError = { msg -> scope.launch { snackbar.showSnackbar("Error: $msg") } }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                ) { Text("Cancelar solicitud") }
            },
            dismissButton = {
                OutlinedButton(onClick = { aCancelar = null }) { Text("Volver") }
            }
        )
    }
}
