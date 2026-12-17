package com.tfg.taclink.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.tfg.taclink.data.model.PerfilUsuario
import com.tfg.taclink.data.repository.UsuarioRepositorio

/**
 * Sesión del usuario. El rol se lee de Firestore (usuarios/{uid}.rol),
 * no de una lista de correos escrita en el código como en la versión anterior.
 */
class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _authState = MutableLiveData<AuthState>(AuthState.Loading)
    val authState: LiveData<AuthState> = _authState

    init {
        comprobarSesion()
    }

    /** Al abrir la app: si ya había sesión, carga el perfil; si no, va al login. */
    fun comprobarSesion() {
        val user = auth.currentUser
        if (user == null) {
            _authState.value = AuthState.Unauthenticated
        } else {
            cargarPerfil(user.uid, user.email.orEmpty())
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Email o contraseña vacíos")
            return
        }
        _authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    _authState.value = AuthState.Error("No se pudo iniciar sesión")
                } else {
                    cargarPerfil(user.uid, user.email.orEmpty())
                }
            }
            .addOnFailureListener {
                _authState.value = AuthState.Error(it.message ?: "Algo ha fallado al hacer login")
            }
    }

    /** Registro público: solo crea pacientes. El personal sanitario lo crea el script de seed. */
    fun signup(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Email o contraseña vacíos")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("La contraseña debe tener al menos 6 caracteres")
            return
        }
        _authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    _authState.value = AuthState.Error("No se pudo crear la cuenta")
                    return@addOnSuccessListener
                }
                UsuarioRepositorio.crearPerfilPaciente(
                    uid = user.uid,
                    email = user.email.orEmpty(),
                    onOk = { perfil -> _authState.value = AuthState.Authenticated(perfil) },
                    onError = { msg -> _authState.value = AuthState.Error(msg) }
                )
            }
            .addOnFailureListener {
                _authState.value = AuthState.Error(it.message ?: "Algo ha fallado al hacer el registro")
            }
    }

    fun signout() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }

    /** Tras mostrar un error, vuelve al estado normal para no repetir el aviso. */
    fun limpiarError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Unauthenticated
        }
    }

    private fun cargarPerfil(uid: String, email: String) {
        UsuarioRepositorio.obtenerPerfil(
            uid = uid,
            onOk = { perfil ->
                when {
                    perfil == null -> {
                        // Usuario de Auth sin documento en "usuarios" (p. ej. cuentas antiguas):
                        // se le crea un perfil de paciente.
                        UsuarioRepositorio.crearPerfilPaciente(
                            uid = uid,
                            email = email,
                            onOk = { nuevo -> _authState.value = AuthState.Authenticated(nuevo) },
                            onError = { msg -> _authState.value = AuthState.Error(msg) }
                        )
                    }
                    !perfil.activo -> {
                        auth.signOut()
                        _authState.value = AuthState.Error("Usuario desactivado")
                    }
                    else -> _authState.value = AuthState.Authenticated(perfil)
                }
            },
            onError = { msg -> _authState.value = AuthState.Error(msg) }
        )
    }
}

sealed class AuthState {
    data class Authenticated(val perfil: PerfilUsuario) : AuthState()
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Error(val message: String) : AuthState()
}
