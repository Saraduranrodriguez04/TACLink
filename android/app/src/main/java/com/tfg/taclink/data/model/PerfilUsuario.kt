package com.tfg.taclink.data.model

import com.google.firebase.firestore.DocumentSnapshot

/**
 * Documento de la colección "usuarios" (id del documento = uid de Firebase Auth).
 * Une lo que antes estaba repartido entre "Medicos" (por email) y "pacientes" (por email).
 */
data class PerfilUsuario(
    val uid: String = "",
    val email: String = "",
    val rol: Rol = Rol.PACIENTE,
    val nombre: String = "",
    val apellidos: String = "",
    /** DNI del paciente: enlaza al usuario con sus solicitudes (solicitudes_tac.pacienteDni). */
    val dni: String = "",
    val telefono: String = "",
    val sexo: String = "No especificado",
    /** Formato dd/MM/yyyy. */
    val fechaNacimiento: String = "",
    val activo: Boolean = true,
    val creadoAt: Long = 0L
) {
    fun aMapa(): Map<String, Any> = mapOf(
        Campos.EMAIL to email,
        Campos.ROL to rol.name,
        Campos.NOMBRE to nombre,
        Campos.APELLIDOS to apellidos,
        Campos.DNI to dni,
        Campos.TELEFONO to telefono,
        Campos.SEXO to sexo,
        Campos.FECHA_NACIMIENTO to fechaNacimiento,
        Campos.ACTIVO to activo,
        Campos.CREADO_AT to creadoAt
    )

    companion object {
        fun desdeDocumento(doc: DocumentSnapshot): PerfilUsuario = PerfilUsuario(
            uid = doc.id,
            email = doc.getString(Campos.EMAIL).orEmpty(),
            rol = Rol.desdeTexto(doc.getString(Campos.ROL)),
            nombre = doc.getString(Campos.NOMBRE).orEmpty(),
            apellidos = doc.getString(Campos.APELLIDOS).orEmpty(),
            dni = doc.getString(Campos.DNI).orEmpty(),
            telefono = doc.getString(Campos.TELEFONO).orEmpty(),
            sexo = doc.getString(Campos.SEXO) ?: "No especificado",
            fechaNacimiento = doc.getString(Campos.FECHA_NACIMIENTO).orEmpty(),
            activo = doc.getBoolean(Campos.ACTIVO) ?: true,
            creadoAt = doc.getLong(Campos.CREADO_AT) ?: 0L
        )
    }

    object Campos {
        const val EMAIL = "email"
        const val ROL = "rol"
        const val NOMBRE = "nombre"
        const val APELLIDOS = "apellidos"
        const val DNI = "dni"
        const val TELEFONO = "telefono"
        const val SEXO = "sexo"
        const val FECHA_NACIMIENTO = "fechaNacimiento"
        const val ACTIVO = "activo"
        const val CREADO_AT = "creadoAt"
    }
}
