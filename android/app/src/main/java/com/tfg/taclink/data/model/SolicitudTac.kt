package com.tfg.taclink.data.model

import com.google.firebase.firestore.DocumentSnapshot

/**
 * Documento de la colección "solicitudes_tac".
 * Todas las fechas son milisegundos desde 1970 (Long), igual que en la versión anterior,
 * para que el backend en Python las lea sin conversiones.
 */
data class SolicitudTac(
    val id: String = "",

    // Paciente (copia mínima de sus datos en el momento de la solicitud)
    val pacienteNombre: String = "",
    val pacienteDni: String = "",
    val pacienteEdad: Int = 0,

    // Datos clínicos
    val motivo: String = "",
    val tiempoSintomasMin: Int = 0,
    val prioridad: Prioridad = Prioridad.BAJA,
    val estado: EstadoSolicitud = EstadoSolicitud.PENDIENTE,

    // Urgencias
    val creadaAt: Long = 0L,
    val creadaPorUid: String = "",
    val creadaPorEmail: String = "",

    // Radiología
    val aceptadaAt: Long? = null,
    val aceptadaPorEmail: String? = null,
    val imagenesTac: List<String> = emptyList(),
    val informeTexto: String? = null,
    val informeSubidoAt: Long? = null,
    val informeSubidoPorEmail: String? = null,

    // Neurología
    val validadaAt: Long? = null,
    val validadaPorEmail: String? = null,
    /** Diagnóstico neurológico (una línea) y valoración/plan del neurólogo. */
    val diagnosticoNeurologico: String? = null,
    val informeNeurologico: String? = null,

    // Cierres alternativos
    val rechazoMotivo: String? = null,
    val cerradaAt: Long? = null,
    val cerradaPorEmail: String? = null,

    // IA (se usará en el TFG; ver docs/MODELO_DATOS.md)
    val estadoIa: EstadoIa = EstadoIa.SIN_ANALIZAR,
    val analisisIaId: String? = null
) {
    companion object {
        /** Convierte un documento de Firestore. Devuelve null si le faltan los campos básicos. */
        fun desdeDocumento(doc: DocumentSnapshot): SolicitudTac? {
            val nombre = doc.getString(Campos.PACIENTE_NOMBRE) ?: return null
            val dni = doc.getString(Campos.PACIENTE_DNI) ?: return null

            @Suppress("UNCHECKED_CAST")
            val imagenes = (doc.get(Campos.IMAGENES_TAC) as? List<String>) ?: emptyList()

            return SolicitudTac(
                id = doc.id,
                pacienteNombre = nombre,
                pacienteDni = dni,
                pacienteEdad = (doc.getLong(Campos.PACIENTE_EDAD) ?: 0L).toInt(),
                motivo = doc.getString(Campos.MOTIVO).orEmpty(),
                tiempoSintomasMin = (doc.getLong(Campos.TIEMPO_SINTOMAS_MIN) ?: 0L).toInt(),
                prioridad = Prioridad.desdeTexto(doc.getString(Campos.PRIORIDAD)),
                estado = EstadoSolicitud.desdeTexto(doc.getString(Campos.ESTADO)),
                creadaAt = doc.getLong(Campos.CREADA_AT) ?: 0L,
                creadaPorUid = doc.getString(Campos.CREADA_POR_UID).orEmpty(),
                creadaPorEmail = doc.getString(Campos.CREADA_POR_EMAIL).orEmpty(),
                aceptadaAt = doc.getLong(Campos.ACEPTADA_AT),
                aceptadaPorEmail = doc.getString(Campos.ACEPTADA_POR_EMAIL),
                imagenesTac = imagenes,
                informeTexto = doc.getString(Campos.INFORME_TEXTO),
                informeSubidoAt = doc.getLong(Campos.INFORME_SUBIDO_AT),
                informeSubidoPorEmail = doc.getString(Campos.INFORME_SUBIDO_POR_EMAIL),
                validadaAt = doc.getLong(Campos.VALIDADA_AT),
                validadaPorEmail = doc.getString(Campos.VALIDADA_POR_EMAIL),
                diagnosticoNeurologico = doc.getString(Campos.DIAGNOSTICO_NEUROLOGICO),
                informeNeurologico = doc.getString(Campos.INFORME_NEUROLOGICO),
                rechazoMotivo = doc.getString(Campos.RECHAZO_MOTIVO),
                cerradaAt = doc.getLong(Campos.CERRADA_AT),
                cerradaPorEmail = doc.getString(Campos.CERRADA_POR_EMAIL),
                estadoIa = EstadoIa.desdeTexto(doc.getString(Campos.ESTADO_IA)),
                analisisIaId = doc.getString(Campos.ANALISIS_IA_ID)
            )
        }
    }

    /** Nombres de los campos en Firestore (un solo sitio para no equivocarse al escribirlos). */
    object Campos {
        const val PACIENTE_NOMBRE = "pacienteNombre"
        const val PACIENTE_DNI = "pacienteDni"
        const val PACIENTE_EDAD = "pacienteEdad"
        const val MOTIVO = "motivo"
        const val TIEMPO_SINTOMAS_MIN = "tiempoSintomasMin"
        const val PRIORIDAD = "prioridad"
        const val ESTADO = "estado"
        const val CREADA_AT = "creadaAt"
        const val CREADA_POR_UID = "creadaPorUid"
        const val CREADA_POR_EMAIL = "creadaPorEmail"
        const val ACEPTADA_AT = "aceptadaAt"
        const val ACEPTADA_POR_EMAIL = "aceptadaPorEmail"
        const val IMAGENES_TAC = "imagenesTac"
        const val INFORME_TEXTO = "informeTexto"
        const val INFORME_SUBIDO_AT = "informeSubidoAt"
        const val INFORME_SUBIDO_POR_EMAIL = "informeSubidoPorEmail"
        const val VALIDADA_AT = "validadaAt"
        const val VALIDADA_POR_EMAIL = "validadaPorEmail"
        const val DIAGNOSTICO_NEUROLOGICO = "diagnosticoNeurologico"
        const val INFORME_NEUROLOGICO = "informeNeurologico"
        const val RECHAZO_MOTIVO = "rechazoMotivo"
        const val CERRADA_AT = "cerradaAt"
        const val CERRADA_POR_EMAIL = "cerradaPorEmail"
        const val ESTADO_IA = "estadoIa"
        const val ANALISIS_IA_ID = "analisisIaId"
    }
}
