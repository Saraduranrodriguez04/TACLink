package com.tfg.taclink.data.repository

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.tfg.taclink.BuildConfig
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Subida de imágenes TAC a Supabase Storage: bucket "tac", ruta {solicitudId}/{uuid}.{ext}
 *
 * Firebase Storage exige el plan de pago Blaze, así que las imágenes se guardan en Supabase,
 * que además aloja la BD relacional de IA (modelo híbrido). La URL pública resultante se
 * sigue guardando en solicitudes_tac.imagenesTac (Firestore), así que las pantallas que
 * muestran imágenes no cambian.
 *
 * Se usa la API REST de Supabase Storage directamente (sin SDK) para no añadir dependencias.
 * Las claves vienen de local.properties (SUPABASE_URL, SUPABASE_ANON_KEY) vía BuildConfig.
 */
object ImagenRepositorio {

    private const val BUCKET = Colecciones.STORAGE_TAC
    private val hiloPrincipal = Handler(Looper.getMainLooper())

    /** Sube la imagen, guarda su URL en la solicitud y devuelve la URL. */
    fun subirImagenTac(
        context: Context,
        solicitudId: String,
        uri: Uri,
        onOk: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val clave = BuildConfig.SUPABASE_ANON_KEY
        if (baseUrl.isBlank() || clave.isBlank()) {
            onError("Falta SUPABASE_URL o SUPABASE_ANON_KEY en local.properties")
            return
        }

        val resolver = context.applicationContext.contentResolver
        val tipo = resolver.getType(uri) ?: "image/jpeg"
        val extension = when (tipo) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val ruta = "$solicitudId/${UUID.randomUUID()}.$extension"

        // La red no puede usarse en el hilo principal: se sube en un hilo aparte
        // y los callbacks se devuelven al hilo principal (igual que hacía Firebase).
        Thread {
            try {
                val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("No se pudo leer la imagen")

                val conexion = URL("$baseUrl/storage/v1/object/$BUCKET/$ruta")
                    .openConnection() as HttpURLConnection
                try {
                    conexion.requestMethod = "POST"
                    conexion.doOutput = true
                    conexion.connectTimeout = 15_000
                    conexion.readTimeout = 60_000
                    conexion.setRequestProperty("Authorization", "Bearer $clave")
                    conexion.setRequestProperty("apikey", clave)
                    conexion.setRequestProperty("Content-Type", tipo)
                    conexion.setRequestProperty("x-upsert", "false")
                    conexion.outputStream.use { it.write(bytes) }

                    val codigo = conexion.responseCode
                    if (codigo !in 200..299) {
                        val detalle = conexion.errorStream?.bufferedReader()?.use { it.readText() }
                        throw IllegalStateException("Supabase respondió $codigo: ${detalle ?: "sin detalle"}")
                    }
                } finally {
                    conexion.disconnect()
                }

                // El bucket es público para lectura: Coil puede cargar esta URL sin cabeceras.
                val urlPublica = "$baseUrl/storage/v1/object/public/$BUCKET/$ruta"
                hiloPrincipal.post {
                    SolicitudRepositorio.anadirImagen(
                        solicitudId = solicitudId,
                        url = urlPublica,
                        onOk = { onOk(urlPublica) },
                        onError = onError
                    )
                }
            } catch (e: Exception) {
                hiloPrincipal.post { onError(e.message ?: "Error subiendo la imagen") }
            }
        }.start()
    }
}
