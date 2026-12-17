package com.tfg.taclink.data.model

/**
 * Roles de la aplicación. Se guardan en Firestore como texto (usuarios/{uid}.rol).
 * Sustituye a la lista de correos fija y a la colección "Medicos" de la versión anterior.
 */
enum class Rol(val etiqueta: String) {
    URGENCIAS("Urgencias"),
    RADIOLOGIA("Radiología"),
    NEUROLOGIA("Neurología"),
    PACIENTE("Paciente"),
    ADMIN("Administración");

    /** Personal sanitario: puede ver todas las solicitudes y los indicadores. */
    val esPersonalSanitario: Boolean
        get() = this != PACIENTE

    companion object {
        /** Convierte el texto guardado en Firestore. Si no se reconoce, se trata como paciente. */
        fun desdeTexto(valor: String?): Rol =
            entries.firstOrNull { it.name == valor } ?: PACIENTE
    }
}
