package com.tfg.taclink.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.tfg.taclink.data.model.PerfilUsuario
import com.tfg.taclink.data.model.Rol

/**
 * Perfiles de usuario (colección "usuarios", id = uid).
 * El rol NUNCA lo cambia la app: lo asigna el script firebase/scripts/seed_firestore.py
 * o un administrador desde la consola. Las reglas de Firestore lo impiden igualmente.
 */
object UsuarioRepositorio {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val col = db.collection(Colecciones.USUARIOS)

    fun uidActual(): String? = auth.currentUser?.uid
    fun emailActual(): String = auth.currentUser?.email.orEmpty()

    /** Lee el perfil del usuario. Devuelve null en onOk si el documento no existe. */
    fun obtenerPerfil(
        uid: String,
        onOk: (PerfilUsuario?) -> Unit,
        onError: (String) -> Unit
    ) {
        col.document(uid).get()
            .addOnSuccessListener { doc ->
                onOk(if (doc.exists()) PerfilUsuario.desdeDocumento(doc) else null)
            }
            .addOnFailureListener { onError(it.message ?: "Error al leer el perfil") }
    }

    /** Se llama al registrarse: todo usuario nuevo empieza como PACIENTE. */
    fun crearPerfilPaciente(
        uid: String,
        email: String,
        onOk: (PerfilUsuario) -> Unit,
        onError: (String) -> Unit
    ) {
        val perfil = PerfilUsuario(
            uid = uid,
            email = email,
            rol = Rol.PACIENTE,
            creadoAt = System.currentTimeMillis()
        )
        col.document(uid).set(perfil.aMapa())
            .addOnSuccessListener { onOk(perfil) }
            .addOnFailureListener { onError(it.message ?: "Error al crear el perfil") }
    }

    /** Guarda solo los datos personales (no toca rol, email ni activo). */
    fun guardarDatosPersonales(
        perfil: PerfilUsuario,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = uidActual() ?: return onError("No hay sesión iniciada")
        val datos = mapOf(
            PerfilUsuario.Campos.NOMBRE to perfil.nombre.trim(),
            PerfilUsuario.Campos.APELLIDOS to perfil.apellidos.trim(),
            PerfilUsuario.Campos.DNI to normalizarDni(perfil.dni),
            PerfilUsuario.Campos.TELEFONO to perfil.telefono.trim(),
            PerfilUsuario.Campos.SEXO to perfil.sexo,
            PerfilUsuario.Campos.FECHA_NACIMIENTO to perfil.fechaNacimiento.trim()
        )
        col.document(uid).set(datos, SetOptions.merge())
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { onError(it.message ?: "Error al guardar los datos") }
    }

    /** El DNI se guarda siempre igual (sin espacios ni guiones, en mayúsculas) para poder buscar por él. */
    fun normalizarDni(dni: String): String =
        dni.trim().uppercase().replace(" ", "").replace("-", "")
}
