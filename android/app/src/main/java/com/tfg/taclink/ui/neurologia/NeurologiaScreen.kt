package com.tfg.taclink.ui.neurologia

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import com.tfg.taclink.ui.components.BotonPrincipal
import com.tfg.taclink.ui.components.CampoTexto
import com.tfg.taclink.ui.components.EstadoDeCarga
import com.tfg.taclink.ui.components.FilaIcono
import com.tfg.taclink.ui.components.GaleriaImagenes
import com.tfg.taclink.ui.components.TarjetaKpi
import com.tfg.taclink.ui.components.TarjetaSolicitud
import com.tfg.taclink.ui.components.formatearFecha
import com.tfg.taclink.ui.theme.Rojo
import com.tfg.taclink.ui.theme.RojoSuave
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.TextoTerciario
import com.tfg.taclink.ui.theme.Verde
import com.tfg.taclink.ui.theme.Violeta
import com.tfg.taclink.ui.theme.VioletaSuave
import kotlinx.coroutines.launch

/** Neurología: revisa los estudios con informe (COMPLETADO) y los valida (ENVIADO). */
@Composable
fun NeurologiaScreen(
    onIndicadores: () -> Unit,
    onVolver: (() -> Unit)?,
    onCerrarSesion: () -> Unit
) {
    var solicitudes by remember { mutableStateOf<List<SolicitudTac>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var aValidar by remember { mutableStateOf<SolicitudTac?>(null) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val registro = SolicitudRepositorio.escucharPorEstados(
            estados = listOf(EstadoSolicitud.COMPLETADO),
            onChange = { lista ->
                solicitudes = lista.sortedWith(
                    compareByDescending<SolicitudTac> { it.prioridad.peso }.thenBy { it.informeSubidoAt ?: 0L }
                )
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
        topBar = {
            BarraSuperior(
                titulo = "Neurología",
                subtitulo = "Informes pendientes de validar",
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
            EstadoDeCarga(
                cargando = cargando,
                error = error,
                vacio = solicitudes.isEmpty(),
                mensajeVacio = "No hay estudios pendientes de revisión.",
                icono = Icons.Outlined.TaskAlt
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TarjetaKpi(
                                "Por validar", solicitudes.size.toString(),
                                Icons.Outlined.Description, Violeta, VioletaSuave, Modifier.weight(1f)
                            )
                            TarjetaKpi(
                                "Alta prioridad", solicitudes.count { it.prioridad == Prioridad.ALTA }.toString(),
                                Icons.Outlined.PriorityHigh, Rojo, RojoSuave, Modifier.weight(1f)
                            )
                        }
                    }
                    items(solicitudes, key = { it.id }) { sol ->
                        TarjetaSolicitud(sol) {
                            Spacer(Modifier.height(14.dp))
                            InformeRadiologico(sol)

                            Spacer(Modifier.height(14.dp))
                            FilaIcono(Icons.Outlined.Image, "Imágenes TAC (${sol.imagenesTac.size})", TextoSecundario)
                            Spacer(Modifier.height(8.dp))
                            if (sol.imagenesTac.isEmpty()) {
                                Text("No hay imágenes adjuntas.", style = MaterialTheme.typography.bodySmall, color = TextoTerciario)
                            } else {
                                GaleriaImagenes(sol.imagenesTac, alto = 104.dp)
                            }

                            Spacer(Modifier.height(16.dp))
                            BotonPrincipal(
                                texto = "Redactar informe y validar",
                                onClick = { aValidar = sol },
                                icono = Icons.Outlined.EditNote,
                                color = Verde
                            )
                        }
                    }
                }
            }
        }
    }

    aValidar?.let { sol ->
        DialogoInformeNeurologico(
            sol = sol,
            onCancelar = { aValidar = null },
            onConfirmar = { diagnostico, informe ->
                aValidar = null
                SolicitudRepositorio.validar(
                    sol = sol,
                    diagnostico = diagnostico,
                    informe = informe,
                    onOk = { scope.launch { snackbar.showSnackbar("Informe neurológico guardado y enviado al paciente") } },
                    onError = { msg -> scope.launch { snackbar.showSnackbar("Error: $msg") } }
                )
            }
        )
    }
}

/**
 * Informe neurológico: diagnóstico (una línea) + valoración y plan.
 * Los dos son obligatorios: sin informe no se puede validar (las reglas de Firestore también lo exigen).
 */
@Composable
private fun DialogoInformeNeurologico(
    sol: SolicitudTac,
    onCancelar: () -> Unit,
    onConfirmar: (String, String) -> Unit
) {
    var diagnostico by remember { mutableStateOf("") }
    var informe by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        icon = { Icon(Icons.Outlined.Psychology, contentDescription = null, tint = Violeta) },
        title = { Text("Informe neurológico") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "${sol.pacienteNombre} · ${sol.pacienteEdad} años",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
                Spacer(Modifier.height(12.dp))
                CampoTexto(
                    valor = diagnostico,
                    onCambio = { diagnostico = it },
                    etiqueta = "Diagnóstico",
                    placeholder = "Ej.: Ictus isquémico agudo ACM izquierda"
                )
                Spacer(Modifier.height(8.dp))
                CampoTexto(
                    valor = informe,
                    onCambio = { informe = it },
                    etiqueta = "Valoración y plan",
                    lineas = 6,
                    ayuda = "Exploración, escala NIHSS, tratamiento indicado y seguimiento"
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Al validar, el paciente podrá ver ambos informes en su app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoTerciario
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(diagnostico, informe) },
                enabled = diagnostico.isNotBlank() && informe.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Verde)
            ) { Text("Validar y enviar") }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}

/** Informe en un recuadro tintado, como un documento clínico. */
@Composable
private fun InformeRadiologico(sol: SolicitudTac) {
    Surface(
        color = VioletaSuave.copy(alpha = 0.5f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, Violeta.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            FilaIcono(Icons.Outlined.Description, "Informe radiológico", Violeta)
            Spacer(Modifier.height(8.dp))
            Text(sol.informeTexto ?: "Sin informe", style = MaterialTheme.typography.bodyMedium, color = TextoPrincipal)
            Spacer(Modifier.height(8.dp))
            Text(
                "${formatearFecha(sol.informeSubidoAt)} · ${sol.informeSubidoPorEmail ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario
            )
        }
    }
}
