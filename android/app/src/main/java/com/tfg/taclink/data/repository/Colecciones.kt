package com.tfg.taclink.data.repository

/** Nombres de colecciones y carpetas. Deben coincidir con firebase/firestore.rules y el bucket de Supabase. */
object Colecciones {
    const val USUARIOS = "usuarios"
    const val SOLICITUDES_TAC = "solicitudes_tac"
    /** Subcolección de cada solicitud con el historial de cambios (auditoría, RF10). */
    const val EVENTOS = "eventos"

    /** Bucket de Supabase Storage para las imágenes TAC: tac/{solicitudId}/{archivo} */
    const val STORAGE_TAC = "tac"
}
