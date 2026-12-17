// Archivo de build raíz: solo declara los plugins (se aplican en app/build.gradle.kts).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    // Antes faltaba esta línea: app/ usaba el plugin de Compose sin declararlo aquí.
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.google.services) apply false
}
