package com.tfg.taclink.data.model

/**
 * Ciclo de vida de una solicitud de TAC (un único conjunto de estados para toda la app).
 *
 *   PENDIENTE ──(Radiología acepta)──> EN_PROCESO ──(sube informe)──> COMPLETADO ──(Neurología valida)──> ENVIADO
 *       │                                  │
 *       ├──(Urgencias cancela)──> CANCELADA └──(Radiología rechaza)──> RECHAZADA
 *       └──(Radiología rechaza)──> RECHAZADA
 *
 * Antes cada pantalla usaba estados distintos (ATENDIDA solo existía en Urgencias).
 */
enum class EstadoSolicitud(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    COMPLETADO("Informe subido"),
    ENVIADO("Validado por Neurología"),
    RECHAZADA("Rechazada"),
    CANCELADA("Cancelada");

    val esFinal: Boolean
        get() = this == ENVIADO || this == RECHAZADA || this == CANCELADA

    /** El paciente puede ver el resultado cuando ya hay informe. */
    val tieneResultado: Boolean
        get() = this == ENVIADO

    companion object {
        fun desdeTexto(valor: String?): EstadoSolicitud =
            entries.firstOrNull { it.name == valor } ?: PENDIENTE
    }
}

enum class Prioridad(val peso: Int) {
    ALTA(3), MEDIA(2), BAJA(1);

    companion object {
        fun desdeTexto(valor: String?): Prioridad =
            entries.firstOrNull { it.name == valor } ?: BAJA
    }
}

/** Estado del análisis de IA (lo rellenará el backend del TFG). */
enum class EstadoIa { SIN_ANALIZAR, EN_CURSO, LISTO, ERROR;

    companion object {
        fun desdeTexto(valor: String?): EstadoIa =
            entries.firstOrNull { it.name == valor } ?: SIN_ANALIZAR
    }
}
