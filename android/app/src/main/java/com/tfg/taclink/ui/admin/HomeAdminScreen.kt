package com.tfg.taclink.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.tfg.taclink.ui.components.BarraSuperior
import com.tfg.taclink.ui.components.IconoEnCaja
import com.tfg.taclink.ui.components.TarjetaApp
import com.tfg.taclink.ui.components.TituloSeccion
import com.tfg.taclink.ui.navigation.Rutas
import com.tfg.taclink.ui.theme.Azul100
import com.tfg.taclink.ui.theme.Azul600
import com.tfg.taclink.ui.theme.Rojo
import com.tfg.taclink.ui.theme.RojoSuave
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.TextoTerciario
import com.tfg.taclink.ui.theme.Turquesa100
import com.tfg.taclink.ui.theme.Turquesa600
import com.tfg.taclink.ui.theme.Violeta
import com.tfg.taclink.ui.theme.VioletaSuave

private data class Servicio(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
    val color: Color,
    val fondo: Color,
    val ruta: String
)

/**
 * Menú del rol ADMIN: entra a cualquier servicio (sustituye a la antigua HomeMedico,
 * desde la que cualquier "médico" podía entrar a todo).
 */
@Composable
fun HomeAdminScreen(
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val servicios = listOf(
        Servicio("Urgencias", "Crear solicitudes de TAC y seguir su estado", Icons.Outlined.LocalHospital, Rojo, RojoSuave, Rutas.URGENCIAS),
        Servicio("Radiología", "Aceptar estudios, subir imágenes e informes", Icons.Outlined.ImageSearch, Azul600, Azul100, Rutas.RADIOLOGIA),
        Servicio("Neurología", "Revisar informes y validar el diagnóstico", Icons.Outlined.Psychology, Violeta, VioletaSuave, Rutas.NEUROLOGIA),
        Servicio("Indicadores", "Tiempos del proceso y volumen de estudios", Icons.Outlined.Insights, Turquesa600, Turquesa100, Rutas.INDICADORES)
    )

    Scaffold(
        topBar = {
            BarraSuperior(titulo = "Administración", subtitulo = "Panel de control", onCerrarSesion = onCerrarSesion)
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
            TituloSeccion("Servicios")
            servicios.forEach { s ->
                TarjetaApp(onClick = { onNavegar(s.ruta) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(s.icono, s.color, s.fondo, tamano = 48.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.titulo, style = MaterialTheme.typography.titleMedium, color = TextoPrincipal)
                            Text(s.descripcion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                        }
                        Icon(
                            Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TextoTerciario
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = TextoTerciario)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Los usuarios y sus roles se gestionan con firebase/scripts/seed_firestore.py " +
                        "o desde la consola de Firebase (colección usuarios, campo rol).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoTerciario
                )
            }
        }
    }
}
