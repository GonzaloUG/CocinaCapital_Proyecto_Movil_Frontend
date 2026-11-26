import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlinx.kover")
}

// Datos de la llave de firma (archivo keystore.properties en la raíz del proyecto)
val keystoreProps = Properties().apply {
    val archivo = rootProject.file("keystore.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}

android {
    namespace = "com.duoc.cocinacapital"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.duoc.cocinacapital"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "2.0"
    }

    // Firma del APK de release con la llave .jks (Generar con: ./gradlew assembleRelease)
    signingConfigs {
        create("release") {
            storeFile = rootProject.file(keystoreProps.getProperty("storeFile", "keystore/cocinacapital.jks"))
            storePassword = keystoreProps.getProperty("storePassword")
            keyAlias = keystoreProps.getProperty("keyAlias")
            keyPassword = keystoreProps.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }

    // Pruebas unitarias con JUnit 5 (Kotest corre sobre la plataforma JUnit 5)
    testOptions {
        unitTests {
            isReturnDefaultValues = true
            all { it.useJUnitPlatform() }
        }
    }
}

// Cobertura: se mide la lógica (ViewModels, repositorios, utilidades y modelos).
// La UI de Compose y las clases que solo dependen de Android quedan fuera.
// Reporte: ./gradlew koverHtmlReportDebug   ·   Verificación (mín. 80%): ./gradlew koverVerifyDebug
kover {
    reports {
        filters {
            excludes {
                packages(
                    "com.duoc.cocinacapital.ui",
                    "com.duoc.cocinacapital.navigation",
                    "com.duoc.cocinacapital.di"
                )
                classes(
                    "com.duoc.cocinacapital.MainActivity*",
                    "com.duoc.cocinacapital.CocinaCapitalApp*",
                    "com.duoc.cocinacapital.BuildConfig",
                    "com.duoc.cocinacapital.data.UsuarioDataStore*",
                    "com.duoc.cocinacapital.data.remote.RetrofitClient*",
                    "com.duoc.cocinacapital.data.remote.ApiConfig*",
                    "com.duoc.cocinacapital.util.QrHelper*",
                    "com.duoc.cocinacapital.util.UbicacionHelper*",
                    "com.duoc.cocinacapital.viewmodel.AppViewModelProvider*"
                )
                annotatedBy("androidx.compose.runtime.Composable")
            }
        }
        verify {
            rule {
                minBound(80)
            }
        }
    }
}

dependencies {
    // Compose + Material 3
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Base Android
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")

    // MVVM (ViewModel) y corrutinas
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Navegación
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Persistencia local (solo la sesión)
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // QR: generar el código del cupón (ZXing)
    implementation("com.google.zxing:core:3.5.3")

    // Retrofit: microservicios propios + API externa (TheMealDB)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Imágenes desde URL (fotos de las recetas)
    implementation("io.coil-kt:coil-compose:2.7.0")

    // ---------- Pruebas unitarias ----------
    // Kotest (estilo StringSpec + assertions)
    testImplementation("io.kotest:kotest-runner-junit5-jvm:5.9.1")
    testImplementation("io.kotest:kotest-assertions-core:5.9.1")
    // MockK (simular repositorios y APIs)
    testImplementation("io.mockk:mockk:1.13.12")
    // Corrutinas de prueba (runTest, Dispatchers.setMain)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}
