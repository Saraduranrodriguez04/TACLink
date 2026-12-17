package com.tfg.taclink.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tfg.taclink.ui.components.DegradadoMarca
import com.tfg.taclink.ui.components.LogoApp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tfg.taclink.data.model.PerfilUsuario
import com.tfg.taclink.data.model.Rol
import com.tfg.taclink.ui.admin.HomeAdminScreen
import com.tfg.taclink.ui.auth.AuthState
import com.tfg.taclink.ui.auth.AuthViewModel
import com.tfg.taclink.ui.auth.LoginScreen
import com.tfg.taclink.ui.auth.SignupScreen
import com.tfg.taclink.ui.indicadores.IndicadoresScreen
import com.tfg.taclink.ui.neurologia.NeurologiaScreen
import com.tfg.taclink.ui.paciente.HistorialTacScreen
import com.tfg.taclink.ui.paciente.HomePacienteScreen
import com.tfg.taclink.ui.paciente.PerfilPacienteScreen
import com.tfg.taclink.ui.paciente.ResultadoTacScreen
import com.tfg.taclink.ui.radiologia.RadiologiaScreen
import com.tfg.taclink.ui.urgencias.NuevaSolicitudScreen
import com.tfg.taclink.ui.urgencias.UrgenciasScreen

/**
 * La navegación según la sesión se decide AQUÍ, en un solo sitio:
 * - sin sesión  -> login
 * - con sesión  -> pantalla de inicio de su rol (Rutas.inicioDe)
 * Antes cada pantalla repetía su propio LaunchedEffect para volver al login.
 */
@Composable
fun AppNavigation(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val authState by authViewModel.authState.observeAsState(AuthState.Loading)
    val perfil: PerfilUsuario? = (authState as? AuthState.Authenticated)?.perfil

    LaunchedEffect(authState) {
        when (val estado = authState) {
            is AuthState.Authenticated -> irYLimpiar(navController, Rutas.inicioDe(estado.perfil.rol))
            is AuthState.Unauthenticated -> {
                val actual = navController.currentDestination?.route
                if (actual != Rutas.LOGIN && actual != Rutas.SIGNUP) {
                    irYLimpiar(navController, Rutas.LOGIN)
                }
            }
            else -> Unit
        }
    }

    // El admin entra a cada servicio desde su menú, así que en esas pantallas ve "volver".
    val volverSiAdmin: (() -> Unit)? =
        if (perfil?.rol == Rol.ADMIN) {
            { navController.popBackStack(); Unit }
        } else {
            null
        }
    val cerrarSesion = { authViewModel.signout() }
    val abrirIndicadores = { navController.navigate(Rutas.INDICADORES) }

    NavHost(navController = navController, startDestination = Rutas.CARGANDO) {

        composable(Rutas.CARGANDO) {
            PantallaCarga()
        }

        // ---------- Autenticación
        composable(Rutas.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onIrARegistro = { navController.navigate(Rutas.SIGNUP) }
            )
        }
        composable(Rutas.SIGNUP) {
            SignupScreen(
                authViewModel = authViewModel,
                onIrALogin = { navController.popBackStack() }
            )
        }

        // ---------- Administración
        composable(Rutas.ADMIN) {
            HomeAdminScreen(
                onNavegar = { ruta -> navController.navigate(ruta) },
                onCerrarSesion = cerrarSesion
            )
        }

        // ---------- Urgencias
        composable(Rutas.URGENCIAS) {
            UrgenciasScreen(
                onNuevaSolicitud = { navController.navigate(Rutas.URGENCIAS_NUEVA) },
                onIndicadores = abrirIndicadores,
                onVolver = volverSiAdmin,
                onCerrarSesion = cerrarSesion
            )
        }
        composable(Rutas.URGENCIAS_NUEVA) {
            NuevaSolicitudScreen(onVolver = { navController.popBackStack() })
        }

        // ---------- Radiología
        composable(Rutas.RADIOLOGIA) {
            RadiologiaScreen(
                onIndicadores = abrirIndicadores,
                onVolver = volverSiAdmin,
                onCerrarSesion = cerrarSesion
            )
        }

        // ---------- Neurología
        composable(Rutas.NEUROLOGIA) {
            NeurologiaScreen(
                onIndicadores = abrirIndicadores,
                onVolver = volverSiAdmin,
                onCerrarSesion = cerrarSesion
            )
        }

        // ---------- Indicadores (todo el personal sanitario)
        composable(Rutas.INDICADORES) {
            IndicadoresScreen(onVolver = { navController.popBackStack() })
        }

        // ---------- Paciente
        composable(Rutas.PACIENTE) {
            HomePacienteScreen(
                nombre = perfil?.nombre.orEmpty(),
                onMisDatos = { navController.navigate(Rutas.PACIENTE_PERFIL) },
                onMisTac = { navController.navigate(Rutas.PACIENTE_HISTORIAL) },
                onCerrarSesion = cerrarSesion
            )
        }
        composable(Rutas.PACIENTE_PERFIL) {
            PerfilPacienteScreen(onVolver = { navController.popBackStack() })
        }
        composable(Rutas.PACIENTE_HISTORIAL) {
            HistorialTacScreen(
                onVerResultado = { id -> navController.navigate(Rutas.pacienteResultado(id)) },
                onCompletarDatos = { navController.navigate(Rutas.PACIENTE_PERFIL) },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(Rutas.PACIENTE_RESULTADO) { entrada ->
            ResultadoTacScreen(
                solicitudId = entrada.arguments?.getString("id").orEmpty(),
                onVolver = { navController.popBackStack() }
            )
        }
    }
}

/** Pantalla de arranque mientras se comprueba la sesión: logo sobre el degradado de la marca. */
@Composable
private fun PantallaCarga() {
    Box(
        Modifier
            .fillMaxSize()
            .background(DegradadoMarca),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LogoApp(tamano = 88.dp)
            Spacer(Modifier.height(20.dp))
            Text("TACLink", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        }
    }
}

/** Navega y borra el historial, para que "atrás" no vuelva al login ni a la sesión anterior. */
private fun irYLimpiar(navController: NavHostController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(navController.graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
