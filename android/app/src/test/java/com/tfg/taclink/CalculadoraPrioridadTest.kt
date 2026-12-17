package com.tfg.taclink

import com.tfg.taclink.data.model.Prioridad
import com.tfg.taclink.domain.CalculadoraPrioridad
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculadoraPrioridadTest {

    @Test
    fun masDeUnaHoraEsAlta() {
        assertEquals(Prioridad.ALTA, CalculadoraPrioridad.calcular(75, "cefalea"))
    }

    @Test
    fun palabraClaveEsAltaAunqueHayaPocoTiempo() {
        assertEquals(Prioridad.ALTA, CalculadoraPrioridad.calcular(10, "Sospecha de ICTUS"))
        assertEquals(Prioridad.ALTA, CalculadoraPrioridad.calcular(5, "pérdida de fuerza en brazo"))
    }

    @Test
    fun entre30y59EsMedia() {
        assertEquals(Prioridad.MEDIA, CalculadoraPrioridad.calcular(30, "mareo"))
        assertEquals(Prioridad.MEDIA, CalculadoraPrioridad.calcular(59, "mareo"))
    }

    @Test
    fun menosDe30SinPalabrasEsBaja() {
        assertEquals(Prioridad.BAJA, CalculadoraPrioridad.calcular(10, "mareo"))
    }
}
