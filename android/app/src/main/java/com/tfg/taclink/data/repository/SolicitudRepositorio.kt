package com.tfg.taclink.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.tfg.taclink.data.model.EstadoIa
import com.tfg.taclink.data.model.EstadoSolicitud
import com.tfg.taclink.data.model.Prioridad
import com.tfg.taclink.data.model.SolicitudTac
import com.tfg.taclink.data.model.SolicitudTac.Campos

/**
 * Único punto de acceso a la colección "solicitudes_tac".
 * Sustituye a UrgenciasFirestoreRepositorio, RadiologiaRepositorio, NeurologiaRepositorio,
 * IndicadoresRepositorio y al repositorio en memoria que ya no se usaba.
 *
 * Cada "escuchar..." devuelve un ListenerRegistration: la pantalla debe llamar a remove()
 * al salir (se hace con DisposableEffect). Antes los listeners nunca se cerraban.
 *
 * Cada cambio de estado escribe también un documento en la subcolección "eventos"
 * (quién, cuándo, de qué estado a cuál), en la misma operación (batch).
 */
object SolicitudRepositorio {

    private val db = FirebaseFirestore.getInstance()
    private val col = db.collection(Colecciones.SOLICITUDES_TAC)

    // ---------------------------------------------------------------- lecturas

    /** Todas las solicitudes, las más recientes primero (Urgencias y Administración). */
    fun escucharTodas(
        onChange: (List<SolicitudTac>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration =
        col.orderBy(Campos.CREADA_AT, Query.Direction.DESCENDING)
            .limit(200)
            .addSnapshotListener { snap, e -> entregar(snap, e?.message, onChange, onError) }

    /** Solo las que están en ciertos estados (Radiología: PENDIENTE y EN_PROCESO; Neurología: COMPLETADO). */
    fun escucharPorEstados(
        estados: List<EstadoSolicitud>,
        onChange: (List<SolicitudTac>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration =
        col.whereIn(Campos.ESTADO, estados.map { it.name })
            .addSnapshotListener { snap, e -> entregar(snap, e?.message, onChange, onError) }

    /** Historial de un paciente (por su DNI). */
    fun escucharPorDni(
        dni: String,
        onChange: (List<SolicitudTac>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration =
        col.whereEqualTo(Campos.PACIENTE_DNI, UsuarioRepositorio.normalizarDni(dni))
            .whereEqualTo(Campos.ESTADO, EstadoSolicitud.ENVIADO.name)
            .addSnapshotListener { snap, e ->
                entregar(snap, e?.message, { lista -> onChange(lista.sortedByDescending { it.creadaAt }) }, onError)
            }

    /** Una sola solicitud (antes se descargaban TODAS para buscar una). */
    fun escucharUna(
        id: String,
        onChange: (SolicitudTac?) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration =
        col.document(id).addSnapshotListener { doc, e ->
            if (e != null) {
                onError(e.message ?: "Error desconocido")
            } else {
                onChange(doc?.let { SolicitudTac.desdeDocumento(it) })
            }
        }

    /** Solicitudes creadas en un intervalo [inicio, fin) para los indicadores. */
    fun escucharRango(
        inicioMillis: Long,
        finMillis: Long,
        onChange: (List<SolicitudTac>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration =
        col.whereGreaterThanOrEqualTo(Campos.CREADA_AT, inicioMillis)
            .whereLessThan(Campos.CREADA_AT, finMillis)
            .orderBy(Campos.CREADA_AT, Query.Direction.ASCENDING)
            .addSnapshotListener { snap, e -> entregar(snap, e?.message, onChange, onError) }

    private fun entregar(
        snap: QuerySnapshot?,
        error: String?,
        onChange: (List<SolicitudTac>) -> Unit,
        onError: (String) -> Unit
    ) {
        if (error != null) {
            onError(error)
            return
        }
        onChange(snap?.documents?.mapNotNull { SolicitudTac.desdeDocumento(it) } ?: emptyList())
    }

    // ---------------------------------------------------------------- escrituras

    /** Urgencias crea una solicitud nueva en estado PENDIENTE. */
    fun crear(
        pacienteNombre: String,
        pacienteDni: String,
        pacienteEdad: Int,
        motivo: String,
        tiempoSintomasMin: Int,
        prioridad: Prioridad,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        val ahora = System.currentTimeMillis()
        val ref = col.document()
        val datos = hashMapOf<String, Any?>(
            Campos.PACIENTE_NOMBRE to pacienteNombre.trim(),
            Campos.PACIENTE_DNI to UsuarioRepositorio.normalizarDni(pacienteDni),
            Campos.PACIENTE_EDAD to pacienteEdad,
            Campos.MOTIVO to motivo.trim(),
            Campos.TIEMPO_SINTOMAS_MIN to tiempoSintomasMin,
            Campos.PRIORIDAD to prioridad.name,
            Campos.ESTADO to EstadoSolicitud.PENDIENTE.name,
            Campos.CREADA_AT to ahora,
            Campos.CREADA_POR_UID to (UsuarioRepositorio.uidActual() ?: ""),
            Campos.CREADA_POR_EMAIL to UsuarioRepositorio.emailActual(),
            Campos.IMAGENES_TAC to emptyList<String>(),
            Campos.ESTADO_IA to EstadoIa.SIN_ANALIZAR.name,
            Campos.ANALISIS_IA_ID to null
        )
        val batch = db.batch()
        batch.set(ref, datos)
        batch.set(ref.collection(Colecciones.EVENTOS).document(), evento("CREADA", null, EstadoSolicitud.PENDIENTE, ahora))
        batch.commit()
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { onError(it.message ?: "Error al guardar") }
    }

    /** Radiología acepta: PENDIENTE -> EN_PROCESO. */
    fun aceptar(sol: SolicitudTac, onOk: () -> Unit, onError: (String) -> Unit) {
        val ahora = System.currentTimeMillis()
        cambiarEstado(
            sol, EstadoSolicitud.EN_PROCESO, "ACEPTADA", ahora,
            mapOf(
                Campos.ACEPTADA_AT to ahora,
                Campos.ACEPTADA_POR_EMAIL to UsuarioRepositorio.emailActual()
            ),
            onOk, onError
        )
    }

    /** Radiología rechaza con un motivo: PENDIENTE o EN_PROCESO -> RECHAZADA. */
    fun rechazar(sol: SolicitudTac, motivo: String, onOk: () -> Unit, onError: (String) -> Unit) {
        val ahora = System.currentTimeMillis()
        cambiarEstado(
            sol, EstadoSolicitud.RECHAZADA, "RECHAZADA", ahora,
            mapOf(
                Campos.RECHAZO_MOTIVO to motivo.trim(),
                Campos.CERRADA_AT to ahora,
                Campos.CERRADA_POR_EMAIL to UsuarioRepositorio.emailActual()
            ),
            onOk, onError
        )
    }

    /** Urgencias cancela una solicitud que aún nadie ha aceptado (antes se borraba y se perdía la trazabilidad). */
    fun cancelar(sol: SolicitudTac, onOk: () -> Unit, onError: (String) -> Unit) {
        val ahora = System.currentTimeMillis()
        cambiarEstado(
            sol, EstadoSolicitud.CANCELADA, "CANCELADA", ahora,
            mapOf(
                Campos.CERRADA_AT to ahora,
                Campos.CERRADA_POR_EMAIL to UsuarioRepositorio.emailActual()
            ),
            onOk, onError
        )
    }

    /** Radiología sube el informe: EN_PROCESO -> COMPLETADO. */
    fun subirInforme(sol: SolicitudTac, texto: String, onOk: () -> Unit, onError: (String) -> Unit) {
        val ahora = System.currentTimeMillis()
        cambiarEstado(
            sol, EstadoSolicitud.COMPLETADO, "INFORME_SUBIDO", ahora,
            mapOf(
                Campos.INFORME_TEXTO to texto.trim(),
                Campos.INFORME_SUBIDO_AT to ahora,
                Campos.INFORME_SUBIDO_POR_EMAIL to UsuarioRepositorio.emailActual()
            ),
            onOk, onError
        )
    }

    /**
     * Neurología redacta su informe (diagnóstico + valoración) y valida: COMPLETADO -> ENVIADO.
     * Desde aquí el paciente puede ver el resultado.
     */
    fun validar(
        sol: SolicitudTac,
        diagnostico: String,
        informe: String,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        val ahora = System.currentTimeMillis()
        cambiarEstado(
            sol, EstadoSolicitud.ENVIADO, "VALIDADA", ahora,
            mapOf(
                Campos.VALIDADA_AT to ahora,
                Campos.VALIDADA_POR_EMAIL to UsuarioRepositorio.emailActual(),
                Campos.DIAGNOSTICO_NEUROLOGICO to diagnostico.trim(),
                Campos.INFORME_NEUROLOGICO to informe.trim()
            ),
            onOk, onError
        )
    }

    /** Añade la URL de una imagen ya subida a Storage (no cambia el estado). */
    fun anadirImagen(solicitudId: String, url: String, onOk: () -> Unit, onError: (String) -> Unit) {
        val ref = col.document(solicitudId)
        val batch = db.batch()
        batch.update(ref, Campos.IMAGENES_TAC, FieldValue.arrayUnion(url))
        batch.set(
            ref.collection(Colecciones.EVENTOS).document(),
            evento("IMAGEN_SUBIDA", null, null, System.currentTimeMillis())
        )
        batch.commit()
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { onError(it.message ?: "Error guardando la imagen") }
    }

    private fun cambiarEstado(
        sol: SolicitudTac,
        nuevo: EstadoSolicitud,
        tipoEvento: String,
        ahora: Long,
        camposExtra: Map<String, Any?>,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        val ref = col.document(sol.id)
        val datos = HashMap<String, Any?>(camposExtra)
        datos[Campos.ESTADO] = nuevo.name

        val batch = db.batch()
        batch.update(ref, datos)
        batch.set(ref.collection(Colecciones.EVENTOS).document(), evento(tipoEvento, sol.estado, nuevo, ahora))
        batch.commit()
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { onError(it.message ?: "Error al actualizar") }
    }

    private fun evento(
        tipo: String,
        anterior: EstadoSolicitud?,
        nuevo: EstadoSolicitud?,
        fecha: Long
    ): Map<String, Any?> = mapOf(
        "tipo" to tipo,
        "estadoAnterior" to anterior?.name,
        "estadoNuevo" to nuevo?.name,
        "usuarioUid" to (UsuarioRepositorio.uidActual() ?: ""),
        "usuarioEmail" to UsuarioRepositorio.emailActual(),
        "fecha" to fecha
    )
}
