package com.tfg.taclink.domain

import com.tfg.taclink.data.model.Prioridad

/**
 * Regla actual para proponer la prioridad de una solicitud.
 * En el TFG este es el punto que se sustituirá (o se comparará) con el agente de triaje de IA:
 * misma entrada (motivo + tiempo desde síntomas), misma salida (Prioridad).
 *
 * Es lógica pura (sin Android ni Firebase), así que se puede probar con tests unitarios
 * (ver app/src/test/.../CalculadoraPrioridadTest.kt).
 */
object CalculadoraPrioridad {

    private val palabrasAlta = listOf(
        "ictus",
        "convulsion", "convulsión",
        "perdida de fuerza", "pérdida de fuerza",
        "perdida de conciencia", "pérdida de conciencia"
    )

    fun calcular(tiempoSintomasMin: Int, motivo: String): Prioridad {
        val texto = motivo.lowercase()
        return when {
            tiempoSintomasMin >= 60 -> Prioridad.ALTA
            palabrasAlta.any { texto.contains(it) } -> Prioridad.ALTA
            tiempoSintomasMin in 30..59 -> Prioridad.MEDIA
            else -> Prioridad.BAJA
        }
    }
}
