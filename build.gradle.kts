// Archivo de nivel raíz: solo declara los plugins
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    // Kover: mide la cobertura de las pruebas unitarias
    id("org.jetbrains.kotlinx.kover") version "0.8.3" apply false
}
