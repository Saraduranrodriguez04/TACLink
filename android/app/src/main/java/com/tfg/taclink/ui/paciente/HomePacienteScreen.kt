package com.tfg.taclink.ui.paciente

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tfg.taclink.R
import com.tfg.taclink.ui.components.BarraSuperior
import com.tfg.taclink.ui.components.DegradadoMarca
import com.tfg.taclink.ui.components.IconoEnCaja
import com.tfg.taclink.ui.components.LogoApp
import com.tfg.taclink.ui.components.TarjetaApp
import com.tfg.taclink.ui.components.TituloSeccion
import com.tfg.taclink.ui.theme.Azul100
import com.tfg.taclink.ui.theme.Azul50
import com.tfg.taclink.ui.theme.Azul600
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.TextoTerciario
import com.tfg.taclink.ui.theme.Turquesa100
import com.tfg.taclink.ui.theme.Turquesa600

/**
 * Inicio del paciente. Se han quitado los botones que venían de la app anterior (FibroApp)
 * y no hacían nada en TACLink: "Pedir cita", "Pruebas pendientes" y un segundo "Información personal".
 */
@Composable
fun HomePacienteScreen(
    nombre: String,
    onMisDatos: () -> Unit,
    onMisTac: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Scaffold(
        topBar = {
            BarraSuperior(titulo = stringResource(R.string.app_name), subtitulo = "Área del paciente", onCerrarSesion = onCerrarSesion)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tarjeta de bienvenida con el degradado de la marca
            Surface(shape = MaterialTheme.shapes.large, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(DegradadoMarca)
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (nombre.isBlank()) "Hola" else "Hola, $nombre",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Consulta tus pruebas de TAC y tus informes cuando estén validados.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    LogoApp(tamano = 52.dp)
                }
            }

            TituloSeccion("¿Qué quieres hacer?")
            Accion(
                titulo = stringResource(R.string.mis_tac),
                descripcion = "Historial de pruebas y resultados",
                icono = Icons.Outlined.FolderShared,
                color = Azul600,
                fondo = Azul100,
                onClick = onMisTac
            )
            Accion(
                titulo = stringResource(R.string.mis_datos),
                descripcion = "Nombre, DNI, teléfono y fecha de nacimiento",
                icono = Icons.Outlined.Badge,
                color = Turquesa600,
                fondo = Turquesa100,
                onClick = onMisDatos
            )

            Surface(color = Azul50, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = Azul600)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Tus resultados aparecen aquí cuando Neurología valida el informe. " +
                            "Asegúrate de que tu DNI está bien escrito en «Mis datos».",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario
                    )
                }
            }
        }
    }
}

@Composable
private fun Accion(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    color: Color,
    fondo: Color,
    onClick: () -> Unit
) {
    TarjetaApp(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoEnCaja(icono, color, fondo, tamano = 52.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, color = TextoPrincipal)
                Text(descripcion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = TextoTerciario)
        }
    }
}
