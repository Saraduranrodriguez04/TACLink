package com.tfg.taclink.ui.paciente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.ListenerRegistration
import com.tfg.taclink.data.model.SolicitudTac
import com.tfg.taclink.data.repository.SolicitudRepositorio
import com.tfg.taclink.data.repository.UsuarioRepositorio
import com.tfg.taclink.ui.components.BarraSuperior
import com.tfg.taclink.ui.components.BotonPrincipal
import com.tfg.taclink.ui.components.EstadoDeCarga
import com.tfg.taclink.ui.components.EtiquetaEstado
import com.tfg.taclink.ui.components.FilaIcono
import com.tfg.taclink.ui.components.IconoEnCaja
import com.tfg.taclink.ui.components.MensajeConIcono
import com.tfg.taclink.ui.components.TarjetaApp
import com.tfg.taclink.ui.components.coloresEstado
import com.tfg.taclink.ui.components.formatearFecha
import com.tfg.taclink.ui.theme.Ambar
import com.tfg.taclink.ui.theme.AmbarSuave
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.TextoTerciario

/**
 * Historial del paciente. Antes se escribía un DNI cualquiera y se veían los TAC de esa persona
 * (fallo de privacidad). Ahora se usa el DNI del propio perfil y las reglas de Firestore
 * solo dejan leer las solicitudes con ese DNI.
 */
@Composable
fun HistorialTacScreen(
    onVerResultado: (String) -> Unit,
    onCompletarDatos: () -> Unit,
    onVolver: () -> Unit
) {
    var solicitudes by remember { mutableStateOf<List<SolicitudTac>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var sinDni by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        var registro: ListenerRegistration? = null
        var activo = true
        val uid = UsuarioRepositorio.uidActual()

        if (uid == null) {
            cargando = false
            error = "No hay sesión iniciada"
        } else {
            UsuarioRepositorio.obtenerPerfil(
                uid = uid,
                onOk = { perfil ->
                    val dni = perfil?.dni.orEmpty()
                    if (activo && dni.isBlank()) {
                        sinDni = true
                        cargando = false
                    } else if (activo) {
                        registro = SolicitudRepositorio.escucharPorDni(
                            dni = dni,
                            onChange = {
                                solicitudes = it.sortedByDescending { s -> s.creadaAt }
                                cargando = false
                                error = null
                            },
                            onError = {
                                error = it
                                cargando = false
                            }
                        )
                    }
                },
                onError = {
                    error = it
                    cargando = false
                }
            )
        }
        onDispose {
            activo = false
            registro?.remove()
        }
    }

    Scaffold(topBar = { BarraSuperior(titulo = "Mis TAC", subtitulo = "Historial de pruebas", onVolver = onVolver) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (sinDni) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MensajeConIcono(
                            Icons.Outlined.Badge,
                            "Falta tu DNI",
                            "Lo necesitamos para mostrarte tus pruebas de TAC.",
                            Ambar,
                            AmbarSuave
                        )
                        Spacer(Modifier.height(20.dp))
                        BotonPrincipal("Completar mis datos", onCompletarDatos)
                    }
                }
                return@Column
            }

            EstadoDeCarga(
                cargando = cargando,
                error = error,
                vacio = solicitudes.isEmpty(),
                mensajeVacio = "Todavía no tienes pruebas de TAC registradas.",
                icono = Icons.Outlined.FolderOpen
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(solicitudes, key = { it.id }) { sol ->
                        val disponible = sol.estado.tieneResultado
                        val (color, fondo) = coloresEstado(sol.estado)
                        TarjetaApp(onClick = if (disponible) ({ onVerResultado(sol.id) }) else null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconoEnCaja(
                                    if (disponible) Icons.Outlined.Psychology else Icons.Outlined.HourglassEmpty,
                                    color, fondo, tamano = 48.dp
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("TAC craneal", style = MaterialTheme.typography.titleMedium, color = TextoPrincipal)
                                    Text(formatearFecha(sol.creadaAt), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                                    Spacer(Modifier.height(6.dp))
                                    EtiquetaEstado(sol.estado)
                                }
                                if (disponible) {
                                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "Ver resultado", tint = TextoTerciario)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            FilaIcono(
                                Icons.Outlined.FolderOpen,
                                if (disponible) "Resultado disponible · toca para verlo" else "Resultado aún no disponible",
                                if (disponible) color else TextoTerciario
                            )
                        }
                    }
                }
            }
        }
    }
}
