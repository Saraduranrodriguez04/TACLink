package com.tfg.taclink.ui.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.tfg.taclink.ui.components.BotonPrincipal
import com.tfg.taclink.ui.components.CampoTexto
import com.tfg.taclink.ui.components.DegradadoMarca
import com.tfg.taclink.ui.components.LogoApp
import com.tfg.taclink.ui.components.TarjetaApp
import com.tfg.taclink.ui.theme.Fondo
import com.tfg.taclink.ui.theme.TextoPrincipal
import com.tfg.taclink.ui.theme.TextoSecundario
import com.tfg.taclink.ui.theme.TextoTerciario

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onIrARegistro: () -> Unit
) {
    FormularioCredenciales(
        titulo = "Bienvenido/a",
        subtitulo = "Inicia sesión con tu cuenta del hospital",
        textoBoton = "Entrar",
        textoEnlace = "¿Eres paciente y no tienes cuenta? Regístrate",
        authViewModel = authViewModel,
        onEnviar = { email, password -> authViewModel.login(email, password) },
        onEnlace = onIrARegistro
    )
}

@Composable
fun SignupScreen(
    authViewModel: AuthViewModel,
    onIrALogin: () -> Unit
) {
    FormularioCredenciales(
        titulo = "Crear cuenta",
        subtitulo = "Registro de pacientes. El personal sanitario lo da de alta el administrador.",
        textoBoton = "Crear cuenta",
        textoEnlace = "¿Ya tienes cuenta? Inicia sesión",
        authViewModel = authViewModel,
        onEnviar = { email, password -> authViewModel.signup(email, password) },
        onEnlace = onIrALogin
    )
}

/** Login y registro comparten este formulario: cabecera con la marca y tarjeta con los campos. */
@Composable
private fun FormularioCredenciales(
    titulo: String,
    subtitulo: String,
    textoBoton: String,
    textoEnlace: String,
    authViewModel: AuthViewModel,
    onEnviar: (String, String) -> Unit,
    onEnlace: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var verPassword by remember { mutableStateOf(false) }

    val authState by authViewModel.authState.observeAsState()
    val context = LocalContext.current
    val cargando = authState is AuthState.Loading

    LaunchedEffect(authState) {
        val estado = authState
        if (estado is AuthState.Error) {
            Toast.makeText(context, estado.message, Toast.LENGTH_LONG).show()
            authViewModel.limpiarError()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        // Fondo superior con el degradado de la marca
        Box(
            Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(DegradadoMarca)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            LogoApp(tamano = 72.dp)
            Spacer(Modifier.height(16.dp))
            Text("TACLink", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text(
                "Gestión del TAC craneal · Código Ictus",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(32.dp))

            TarjetaApp(relleno = 24.dp) {
                Text(titulo, style = MaterialTheme.typography.headlineSmall, color = TextoPrincipal)
                Spacer(Modifier.height(4.dp))
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                Spacer(Modifier.height(24.dp))

                CampoTexto(
                    valor = email,
                    onCambio = { email = it },
                    etiqueta = "Correo electrónico",
                    icono = Icons.Outlined.Mail,
                    teclado = KeyboardType.Email
                )
                Spacer(Modifier.height(12.dp))
                CampoTexto(
                    valor = password,
                    onCambio = { password = it },
                    etiqueta = "Contraseña",
                    icono = Icons.Outlined.Lock,
                    teclado = KeyboardType.Password,
                    transformacion = if (verPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    accionFinal = {
                        IconButton(onClick = { verPassword = !verPassword }) {
                            Icon(
                                if (verPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (verPassword) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    }
                )
                Spacer(Modifier.height(24.dp))

                BotonPrincipal(
                    texto = textoBoton,
                    onClick = { onEnviar(email, password) },
                    cargando = cargando
                )
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = onEnlace,
                    enabled = !cargando,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(textoEnlace, style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = TextoTerciario,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(
                    "Acceso restringido · Datos protegidos (RGPD)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoTerciario
                )
            }
            Spacer(Modifier.width(0.dp).height(24.dp))
        }
    }
}
