package com.tfg.taclink.ui.paciente

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tfg.taclink.data.model.SolicitudTac
import com.tfg.taclink.data.repository.SolicitudRepositorio
import com.tfg.taclink.ui.components.BarraSuperior
import com.tfg.taclink.ui.components.BotonPrincipal
import com.tfg.taclink.ui.components.EstadoDeCarga
import com.tfg.taclink.ui.components.EtiquetaEstado
import com.tfg.taclink.ui.components.GaleriaImagenes
import com.tfg.taclink.ui.components.IconoEnCaja
import com.tfg.taclink.ui.components.LineaTiempo
import com.tfg.taclink.ui.components.TarjetaApp
import com.tfg.taclink.ui.components.TituloSeccion
import com.tfg.taclink.ui.components.formatearFecha
import com.tfg.taclink.ui.theme.Azul100
import com.tfg.taclink.ui.theme.Azul50
import com.tfg.taclink.ui.theme.Azul600
import com.tfg.taclink.ui.theme.Borde
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.TextoTerciario
import com.tfg.taclink.ui.theme.Violeta
import com.tfg.taclink.ui.theme.VioletaSuave

/**
 * Resultado de un TAC para el paciente. Escucha SOLO ese documento (antes descargaba todas
 * las solicitudes para buscar una). El botón "Descargar" no hacía nada: ahora comparte el informe.
 */
@Composable
fun ResultadoTacScreen(solicitudId: String, onVolver: () -> Unit) {
    var solicitud by remember { mutableStateOf<SolicitudTac?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    DisposableEffect(solicitudId) {
        val registro = SolicitudRepositorio.escucharUna(
            id = solicitudId,
            onChange = {
                solicitud = it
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

    Scaffold(topBar = { BarraSuperior(titulo = "Resultado TAC", subtitulo = "Informe y evolución", onVolver = onVolver) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            EstadoDeCarga(
                cargando = cargando,
                error = error,
                vacio = solicitud == null,
                mensajeVacio = "No se encontró el TAC."
            ) {
                val sol = solicitud ?: return@EstadoDeCarga
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Resumen
                    TarjetaApp {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Outlined.Psychology, Azul600, Azul100, tamano = 52.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("TAC craneal", style = MaterialTheme.typography.titleLarge, color = TextoPrincipal)
                                Text(formatearFecha(sol.creadaAt), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                            }
                            EtiquetaEstado(sol.estado)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Motivo de la prueba", style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
                        Text(sol.motivo, style = MaterialTheme.typography.bodyMedium, color = TextoPrincipal)
                    }

                    // Informe
                    TituloSeccion("Informe radiológico")
                    Surface(
                        color = Azul50,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, Borde),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Description, contentDescription = null, tint = Azul600)
                                Spacer(Modifier.width(8.dp))
                                Text("Hallazgos y conclusión", style = MaterialTheme.typography.titleSmall, color = Azul600)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (sol.estado.tieneResultado) sol.informeTexto ?: "Sin texto"
                                else "Aún no hay informe disponible.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextoPrincipal
                            )
                        }
                    }

                    // Informe neurológico (solo cuando Neurología ya ha validado)
                    if (sol.estado.tieneResultado && !sol.informeNeurologico.isNullOrBlank()) {
                        TituloSeccion("Informe neurológico")
                        Surface(
                            color = VioletaSuave.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, Violeta.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Psychology, contentDescription = null, tint = Violeta)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Diagnóstico", style = MaterialTheme.typography.titleSmall, color = Violeta)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    sol.diagnosticoNeurologico.orEmpty(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextoPrincipal
                                )
                                Spacer(Modifier.height(12.dp))
                                Text("Valoración y plan", style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
                                Spacer(Modifier.height(4.dp))
                                Text(sol.informeNeurologico.orEmpty(), style = MaterialTheme.typography.bodyLarge, color = TextoPrincipal)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "${formatearFecha(sol.validadaAt)} · ${sol.validadaPorEmail ?: "—"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoSecundario
                                )
                            }
                        }
                    }

                    // Imágenes
                    TituloSeccion("Imágenes TAC", detalle = "${sol.imagenesTac.size}")
                    if (sol.imagenesTac.isEmpty()) {
                        Text("No hay imágenes adjuntas.", style = MaterialTheme.typography.bodyMedium, color = TextoTerciario)
                    } else {
                        GaleriaImagenes(sol.imagenesTac, alto = 120.dp)
                        Text("Toca una imagen para ampliarla.", style = MaterialTheme.typography.bodySmall, color = TextoTerciario)
                    }

                    // Evolución
                    TituloSeccion("Evolución de la solicitud")
                    TarjetaApp { LineaTiempo(sol) }

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = TextoTerciario)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Este informe no sustituye la valoración de tu médico. Si tienes dudas, consúltalas en tu próxima cita.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoTerciario
                        )
                    }

                    BotonPrincipal(
                        texto = "Compartir informe",
                        icono = Icons.Outlined.Share,
                        enabled = sol.estado.tieneResultado,
                        onClick = {
                            val texto = buildString {
                                appendLine("Informe TAC craneal - TACLink")
                                appendLine("Fecha: ${formatearFecha(sol.creadaAt)}")
                                appendLine("Motivo: ${sol.motivo}")
                                appendLine()
                                appendLine("INFORME RADIOLÓGICO")
                                appendLine(sol.informeTexto.orEmpty())
                                if (!sol.informeNeurologico.isNullOrBlank()) {
                                    appendLine()
                                    appendLine("INFORME NEUROLÓGICO")
                                    appendLine("Diagnóstico: ${sol.diagnosticoNeurologico.orEmpty()}")
                                    appendLine(sol.informeNeurologico)
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Informe TAC")
                                putExtra(Intent.EXTRA_TEXT, texto)
                            }
                            context.startActivity(Intent.createChooser(intent, "Compartir informe"))
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
