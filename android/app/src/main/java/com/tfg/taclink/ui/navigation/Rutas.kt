package com.tfg.taclink.ui.navigation

import com.tfg.taclink.data.model.Rol

/** Todas las rutas en un solo sitio (antes había textos repetidos y alguno mal escrito, como "singup"). */
object Rutas {
    const val CARGANDO = "cargando"
    const val LOGIN = "login"
    const val SIGNUP = "signup"

    const val ADMIN = "admin"
    const val URGENCIAS = "urgencias"
    const val URGENCIAS_NUEVA = "urgencias/nueva"
    const val RADIOLOGIA = "radiologia"
    const val NEUROLOGIA = "neurologia"
    const val INDICADORES = "indicadores"

    const val PACIENTE = "paciente"
    const val PACIENTE_PERFIL = "paciente/perfil"
    const val PACIENTE_HISTORIAL = "paciente/historial"
    const val PACIENTE_RESULTADO = "paciente/resultado/{id}"
    fun pacienteResultado(id: String) = "paciente/resultado/$id"

    /** Pantalla de inicio de cada rol. */
    fun inicioDe(rol: Rol): String = when (rol) {
        Rol.URGENCIAS -> URGENCIAS
        Rol.RADIOLOGIA -> RADIOLOGIA
        Rol.NEUROLOGIA -> NEUROLOGIA
        Rol.PACIENTE -> PACIENTE
        Rol.ADMIN -> ADMIN
    }
}
