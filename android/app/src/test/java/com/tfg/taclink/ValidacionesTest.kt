package com.tfg.taclink

import com.tfg.taclink.domain.Validaciones
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun dniConLetraCorrecta() {
        assertTrue(Validaciones.dniValido("12345678Z"))
        assertTrue(Validaciones.dniValido(" 12345678-z "))
    }

    @Test
    fun dniConLetraIncorrectaOFormatoMalo() {
        assertFalse(Validaciones.dniValido("12345678A"))
        assertFalse(Validaciones.dniValido("1234"))
    }

    @Test
    fun nieValido() {
        assertTrue(Validaciones.dniValido("X1234567L"))
    }

    @Test
    fun telefonos() {
        assertTrue(Validaciones.telefonoValido("612345678"))
        assertTrue(Validaciones.telefonoValido("+34 612 345 678"))
        assertFalse(Validaciones.telefonoValido("12345"))
    }

    @Test
    fun fechas() {
        assertTrue(Validaciones.fechaValida("07/04/2006"))
        assertFalse(Validaciones.fechaValida("2006-04-07"))
    }
}
