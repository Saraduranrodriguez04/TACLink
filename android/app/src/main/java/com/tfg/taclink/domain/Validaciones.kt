package com.tfg.taclink.domain

/** Validaciones de formularios (lógica pura, con tests en app/src/test). */
object Validaciones {

    private const val LETRAS_DNI = "TRWAGMYFPDXBNJZSQVHLCKE"

    /** DNI (12345678Z) o NIE (X1234567L), comprobando la letra de control. */
    fun dniValido(entrada: String): Boolean {
        val valor = entrada.trim().uppercase().replace(" ", "").replace("-", "")
        val normalizado = when (valor.firstOrNull()) {
            'X' -> "0" + valor.drop(1)
            'Y' -> "1" + valor.drop(1)
            'Z' -> "2" + valor.drop(1)
            else -> valor
        }
        if (!Regex("^\\d{8}[A-Z]$").matches(normalizado)) return false
        val numero = normalizado.take(8).toInt()
        return LETRAS_DNI[numero % 23] == normalizado.last()
    }

    /** Móvil o fijo español, con o sin prefijo +34. */
    fun telefonoValido(telefono: String): Boolean =
        Regex("^(\\+34|0034|34)?[6789]\\d{8}$").matches(telefono.replace(" ", ""))

    /** Fecha en formato dd/MM/yyyy (comprobación de formato, no de calendario). */
    fun fechaValida(fecha: String): Boolean =
        Regex("^(0[1-9]|[12]\\d|3[01])/(0[1-9]|1[0-2])/(19|20)\\d{2}$").matches(fecha.trim())
}
