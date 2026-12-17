package com.tfg.taclink.domain

import com.tfg.taclink.data.model.EstadoSolicitud
import com.tfg.taclink.data.model.SolicitudTac
import java.util.Calendar

/** Resultado de los indicadores para un conjunto de solicitudes. */
data class ResumenIndicadores(
    val total: Int,
    val porEstado: Map<EstadoSolicitud, Int>,
    val mediaSintomasMin: Double?,
    /** Solicitud -> aceptada por Radiología (tiempo en cola). */
    val mediaColaMin: Double?,
    /** Solicitud -> informe radiológico (aprox. puerta-informe). */
    val mediaHastaInformeMin: Double?,
    /** Solicitud -> validación de Neurología. */
    val mediaHastaValidacionMin: Double?,
    /** Nº de solicitudes por día, en orden, incluyendo días con 0. Pares (inicioDelDía, nº). */
    val porDia: List<Pair<Long, Int>>
)

/**
 * Cálculo de indicadores (lógica pura, separada de la pantalla para poder probarla
 * y reutilizarla después en el backend o en las métricas de IA).
 */
object Indicadores {

    fun calcular(lista: List<SolicitudTac>, inicioMillis: Long, finMillis: Long): ResumenIndicadores {
        fun minutos(desde: Long, hasta: Long?): Double? =
            hasta?.let { (it - desde) / 60000.0 }?.takeIf { it >= 0 }

        val conteoDia = lista.groupingBy { inicioDelDia(it.creadaAt) }.eachCount()
        val dias = mutableListOf<Pair<Long, Int>>()
        val cal = Calendar.getInstance().apply { timeInMillis = inicioDelDia(inicioMillis) }
        while (cal.timeInMillis < finMillis) {
            val dia = cal.timeInMillis
            dias.add(dia to (conteoDia[dia] ?: 0))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        return ResumenIndicadores(
            total = lista.size,
            porEstado = EstadoSolicitud.entries.associateWith { e -> lista.count { it.estado == e } },
            mediaSintomasMin = lista.map { it.tiempoSintomasMin.toDouble() }.mediaONull(),
            mediaColaMin = lista.mapNotNull { minutos(it.creadaAt, it.aceptadaAt) }.mediaONull(),
            mediaHastaInformeMin = lista.mapNotNull { minutos(it.creadaAt, it.informeSubidoAt) }.mediaONull(),
            mediaHastaValidacionMin = lista.mapNotNull { minutos(it.creadaAt, it.validadaAt) }.mediaONull(),
            porDia = dias
        )
    }

    fun inicioDelDia(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun List<Double>.mediaONull(): Double? = if (isEmpty()) null else average()
}
