package com.tfg.taclink.ui.paciente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tfg.taclink.data.model.PerfilUsuario
import com.tfg.taclink.data.repository.UsuarioRepositorio
import com.tfg.taclink.domain.Validaciones
import com.tfg.taclink.ui.components.Avatar
import com.tfg.taclink.ui.components.BarraSuperior
import com.tfg.taclink.ui.components.BotonPrincipal
import com.tfg.taclink.ui.components.CampoTexto
import com.tfg.taclink.ui.components.FilaIcono
import com.tfg.taclink.ui.components.FiltroChips
import com.tfg.taclink.ui.components.TarjetaApp
import com.tfg.taclink.ui.components.TituloSeccion
import com.tfg.taclink.ui.theme.Superficie
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

/**
 * Datos personales del paciente. Antes el botón "Actualizar" solo escribía en el Log;
 * ahora carga y guarda de verdad en usuarios/{uid}. El email ya no se edita (es el de la cuenta).
 */
@Composable
fun PerfilPacienteScreen(onVolver: () -> Unit) {
    var cargando by remember { mutableStateOf(true) }
    var guardando by remember { mutableStateOf(false) }

    var email by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var fechaNacimiento by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    val opcionesSexo = listOf("No especificado", "Mujer", "Hombre")
    var sexo by remember { mutableStateOf(opcionesSexo[0]) }

    var errDni by remember { mutableStateOf<String?>(null) }
    var errTelefono by remember { mutableStateOf<String?>(null) }
    var errFecha by remember { mutableStateOf<String?>(null) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val uid = UsuarioRepositorio.uidActual()
        if (uid == null) {
            cargando = false
            return@LaunchedEffect
        }
        UsuarioRepositorio.obtenerPerfil(
            uid = uid,
            onOk = { perfil ->
                if (perfil != null) {
                    email = perfil.email
                    nombre = perfil.nombre
                    apellidos = perfil.apellidos
                    dni = perfil.dni
                    fechaNacimiento = perfil.fechaNacimiento
                    telefono = perfil.telefono
                    sexo = perfil.sexo.takeIf { it in opcionesSexo } ?: opcionesSexo[0]
                }
                cargando = false
            },
            onError = { msg ->
                cargando = false
                scope.launch { snackbar.showSnackbar("Error: $msg") }
            }
        )
    }

    fun validar(): Boolean {
        errDni = if (dni.isNotBlank() && !Validaciones.dniValido(dni)) "DNI/NIE no válido" else null
        errTelefono = if (telefono.isNotBlank() && !Validaciones.telefonoValido(telefono)) "Teléfono no válido" else null
        errFecha = if (fechaNacimiento.isNotBlank() && !Validaciones.fechaValida(fechaNacimiento)) "Formato dd/MM/aaaa" else null
        return errDni == null && errTelefono == null && errFecha == null
    }

    fun guardar() {
        if (!validar()) return
        guardando = true
        UsuarioRepositorio.guardarDatosPersonales(
            perfil = PerfilUsuario(
                nombre = nombre,
                apellidos = apellidos,
                dni = dni,
                telefono = telefono,
                sexo = sexo,
                fechaNacimiento = fechaNacimiento
            ),
            onOk = {
                guardando = false
                scope.launch { snackbar.showSnackbar("Datos guardados") }
            },
            onError = { msg ->
                guardando = false
                scope.launch { snackbar.showSnackbar("Error: $msg") }
            }
        )
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Mis datos", subtitulo = "Información personal", onVolver = onVolver) },
        bottomBar = {
            if (!cargando) {
                Surface(color = Superficie, shadowElevation = 8.dp) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp)
                    ) {
                        BotonPrincipal("Guardar cambios", { guardar() }, icono = Icons.Outlined.Save, cargando = guardando)
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        if (cargando) {
            Box(
                Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cabecera con avatar
            TarjetaApp {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar("$nombre $apellidos", tamano = 56.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "$nombre $apellidos".trim().ifBlank { "Paciente" },
                            style = MaterialTheme.typography.titleLarge,
                            color = TextoPrincipal
                        )
                        Spacer(Modifier.height(2.dp))
                        FilaIcono(Icons.Outlined.Mail, email.ifBlank { "—" })
                    }
                }
            }

            TituloSeccion("Identificación")
            TarjetaApp {
                CampoTexto(nombre, { nombre = it }, "Nombre", icono = Icons.Outlined.Person)
                Spacer(Modifier.height(8.dp))
                CampoTexto(apellidos, { apellidos = it }, "Apellidos", icono = Icons.Outlined.Person)
                Spacer(Modifier.height(8.dp))
                CampoTexto(
                    dni, { dni = it; errDni = null }, "DNI / NIE",
                    icono = Icons.Outlined.Badge, error = errDni,
                    ayuda = "Sirve para mostrarte tus TAC. Escríbelo igual que en Urgencias."
                )
            }

            TituloSeccion("Contacto y datos personales")
            TarjetaApp {
                CampoTexto(
                    fechaNacimiento, { fechaNacimiento = it; errFecha = null }, "Fecha de nacimiento",
                    icono = Icons.Outlined.CalendarToday, error = errFecha, placeholder = "dd/MM/aaaa"
                )
                Spacer(Modifier.height(8.dp))
                CampoTexto(
                    telefono, { telefono = it; errTelefono = null }, "Teléfono",
                    icono = Icons.Outlined.Phone, error = errTelefono, teclado = KeyboardType.Phone
                )
                Spacer(Modifier.height(12.dp))
                Text("Sexo", style = MaterialTheme.typography.labelLarge, color = TextoSecundario)
                Spacer(Modifier.height(8.dp))
                FiltroChips(
                    opciones = opcionesSexo.map { it to it },
                    seleccion = sexo,
                    onSeleccion = { sexo = it }
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
