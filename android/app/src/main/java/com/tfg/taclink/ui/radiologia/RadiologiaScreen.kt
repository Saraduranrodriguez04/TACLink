package com.tfg.taclink.ui.radiologia

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tfg.taclink.data.model.EstadoSolicitud
import com.tfg.taclink.data.model.Prioridad
import com.tfg.taclink.data.model.SolicitudTac
import com.tfg.taclink.data.repository.ImagenRepositorio
import com.tfg.taclink.data.repository.SolicitudRepositorio
import com.tfg.taclink.ui.components.BarraSuperior
import com.tfg.taclink.ui.components.BotonPrincipal
import com.tfg.taclink.ui.components.BotonSecundario
import com.tfg.taclink.ui.components.CampoTexto
import com.tfg.taclink.ui.components.EstadoDeCarga
import com.tfg.taclink.ui.components.FilaIcono
import com.tfg.taclink.ui.components.FiltroChips
import com.tfg.taclink.ui.components.GaleriaImagenes
import com.tfg.taclink.ui.components.TarjetaKpi
import com.tfg.taclink.ui.components.TarjetaSolicitud
import com.tfg.taclink.ui.theme.Ambar
import com.tfg.taclink.ui.theme.AmbarSuave
import com.tfg.taclink.ui.theme.Azul100
import com.tfg.taclink.ui.theme.Azul600
import com.tfg.taclink.ui.theme.Rojo
import com.tfg.taclink.ui.theme.RojoSuave
import com.tfg.taclink.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

/**
 * Radiología: ve solo las solicitudes PENDIENTE y EN_PROCESO (consulta filtrada en Firestore,
 * antes se descargaban todas). Acepta, rechaza, sube imágenes y sube el informe.
 */
@Composable
fun RadiologiaScreen(
    onIndicadores: () -> Unit,
    onVolver: (() -> Unit)?,
    onCerrarSesion: () -> Unit
) {
    var solicitudes by remember { mutableStateOf<List<SolicitudTac>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var filtroEstado by remember { mutableStateOf<EstadoSolicitud?>(null) } // null = todas
    var busqueda by remember { mutableStateOf("") }                          // nombre o DNI

    var paraInforme by remember { mutableStateOf<SolicitudTac?>(null) }
    var paraRechazo by remember { mutableStateOf<SolicitudTac?>(null) }
    var idParaImagenes by remember { mutableStateOf<String?>(null) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val avisar: (String) -> Unit = { msg -> scope.launch { snackbar.showSnackbar(msg) } }
    val context = LocalContext.current

    val selectorImagenes = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        val id = idParaImagenes ?: return@rememberLauncherForActivityResult
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        avisar("Subiendo ${uris.size} imagen(es)...")
        uris.forEach { uri ->
            ImagenRepositorio.subirImagenTac(
                context = context,
                solicitudId = id,
                uri = uri,
                onOk = {},
                onError = { msg -> avisar("Error: $msg") }
            )
        }
    }

    DisposableEffect(Unit) {
        val registro = SolicitudRepositorio.escucharPorEstados(
            estados = listOf(EstadoSolicitud.PENDIENTE, EstadoSolicitud.EN_PROCESO),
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

    val visibles = remember(solicitudes, filtroEstado, busqueda) {
        val texto = busqueda.trim().lowercase()
        solicitudes
            .filter { filtroEstado == null || it.estado == filtroEstado }
            .filter {
                texto.isEmpty() ||
                    it.pacienteNombre.lowercase().contains(texto) ||
                    it.pacienteDni.lowercase().contains(texto)
            }
            .sortedWith(
                compareByDescending<SolicitudTac> { it.prioridad.peso }
                    .thenBy { if (it.estado == EstadoSolicitud.PENDIENTE) 0 else 1 }
                    .thenBy { it.creadaAt }   // la más antigua primero: lleva más tiempo esperando
            )
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Radiología",
                subtitulo = "Estudios pendientes y en curso",
                onVolver = onVolver,
                onIndicadores = onIndicadores,
                onCerrarSesion = onCerrarSesion
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            EstadoDeCarga(cargando = cargando, error = error, vacio = false, mensajeVacio = "") {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TarjetaKpi(
                                "En espera",
                                solicitudes.count { it.estado == EstadoSolicitud.PENDIENTE }.toString(),
                                Icons.Outlined.HourglassEmpty, Ambar, AmbarSuave, Modifier.weight(1f)
                            )
                            TarjetaKpi(
                                "En curso",
                                solicitudes.count { it.estado == EstadoSolicitud.EN_PROCESO }.toString(),
                                Icons.Outlined.Sync, Azul600, Azul100, Modifier.weight(1f)
                            )
                            TarjetaKpi(
                                "Alta prioridad",
                                solicitudes.count { it.prioridad == Prioridad.ALTA }.toString(),
                                Icons.Outlined.PriorityHigh, Rojo, RojoSuave, Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        CampoTexto(
                            valor = busqueda,
                            onCambio = { busqueda = it },
                            etiqueta = "Buscar paciente por nombre o DNI",
                            icono = Icons.Outlined.Search,
                            accionFinal = if (busqueda.isNotEmpty()) {
                                @Composable {
                                    IconButton(onClick = { busqueda = "" }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Borrar búsqueda")
                                    }
                                }
                            } else {
                                null
                            }
                        )
                    }
                    item {
                        FiltroChips(
                            opciones = listOf(
                                null to "Todas",
                                EstadoSolicitud.PENDIENTE to "En espera",
                                EstadoSolicitud.EN_PROCESO to "En curso"
                            ),
                            seleccion = filtroEstado,
                            onSeleccion = { filtroEstado = it }
                        )
                    }
                    if (visibles.isEmpty()) {
                        item {
                            Text(
                                if (solicitudes.isEmpty()) "No hay estudios pendientes. ¡Todo al día!"
                                else "Ningún estudio coincide con la búsqueda.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextoSecundario,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    }
                    items(visibles, key = { it.id }) { sol ->
                        TarjetaSolicitud(sol) {
                            AccionesRadiologia(
                                sol = sol,
                                onAceptar = {
                                    SolicitudRepositorio.aceptar(sol, onOk = {}, onError = { avisar("Error: $it") })
                                },
                                onRechazar = { paraRechazo = sol },
                                onSubirImagenes = {
                                    idParaImagenes = sol.id
                                    selectorImagenes.launch("image/*")
                                },
                                onSubirInforme = { paraInforme = sol }
                            )
                        }
                    }
                }
            }
        }
    }

    paraInforme?.let { sol ->
        DialogoTexto(
            titulo = "Informe radiológico",
            subtitulo = sol.pacienteNombre,
            etiqueta = "Hallazgos y conclusión",
            textoConfirmar = "Subir y completar",
            icono = Icons.Outlined.Description,
            onConfirmar = { texto ->
                paraInforme = null
                SolicitudRepositorio.subirInforme(
                    sol = sol,
                    texto = texto,
                    onOk = { avisar("Informe subido. Pasa a Neurología.") },
                    onError = { avisar("Error: $it") }
                )
            },
            onCancelar = { paraInforme = null }
        )
    }

    paraRechazo?.let { sol ->
        DialogoTexto(
            titulo = "Rechazar solicitud",
            subtitulo = sol.pacienteNombre,
            etiqueta = "Motivo del rechazo",
            textoConfirmar = "Rechazar",
            icono = Icons.Outlined.Block,
            peligro = true,
            onConfirmar = { motivo ->
                paraRechazo = null
                SolicitudRepositorio.rechazar(
                    sol = sol,
                    motivo = motivo,
                    onOk = { avisar("Solicitud rechazada") },
                    onError = { avisar("Error: $it") }
                )
            },
            onCancelar = { paraRechazo = null }
        )
    }
}

@Composable
private fun AccionesRadiologia(
    sol: SolicitudTac,
    onAceptar: () -> Unit,
    onRechazar: () -> Unit,
    onSubirImagenes: () -> Unit,
    onSubirInforme: () -> Unit
) {
    val enProceso = sol.estado == EstadoSolicitud.EN_PROCESO

    Column {
        if (sol.imagenesTac.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            FilaIcono(Icons.Outlined.Image, "Imágenes TAC (${sol.imagenesTac.size})", Azul600)
            Spacer(Modifier.height(8.dp))
            GaleriaImagenes(sol.imagenesTac)
        }

        Spacer(Modifier.height(14.dp))
        if (!enProceso) {
            BotonPrincipal("Aceptar estudio", onAceptar, icono = Icons.Outlined.CheckCircle)
        } else {
            BotonSecundario("Añadir imágenes TAC", onSubirImagenes, icono = Icons.Outlined.AddPhotoAlternate)
            Spacer(Modifier.height(8.dp))
            BotonPrincipal(
                "Redactar informe",
                onSubirInforme,
                icono = Icons.Outlined.Description,
                enabled = true
            )
        }
        TextButton(
            onClick = onRechazar,
            colors = ButtonDefaults.textButtonColors(contentColor = Rojo),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Rechazar solicitud", style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Diálogo con un campo de texto obligatorio (informe o motivo de rechazo). */
@Composable
private fun DialogoTexto(
    titulo: String,
    subtitulo: String,
    etiqueta: String,
    textoConfirmar: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    peligro: Boolean = false,
    onConfirmar: (String) -> Unit,
    onCancelar: () -> Unit
) {
    var texto by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = { Icon(icono, contentDescription = null, tint = if (peligro) Rojo else Azul600) },
        title = { Text(titulo) },
        text = {
            Column {
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                Spacer(Modifier.height(12.dp))
                CampoTexto(valor = texto, onCambio = { texto = it }, etiqueta = etiqueta, lineas = 5)
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(texto) },
                enabled = texto.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = if (peligro) Rojo else Azul600)
            ) { Text(textoConfirmar) }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
