// Configura la app, la versión de Android y sus librerías.
plugins {
    alias(libs.plugins.android.application)
}

// Ajustes principales de la aplicación Android.
android {
    namespace = "com.actividad.proyectojuego"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    // Identificación de la app y versiones de Android compatibles.
    defaultConfig {
        applicationId = "com.actividad.proyectojuego"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Opciones para generar las versiones de la app.
    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    // Versión de Java usada al compilar.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Librerías de la app y de las pruebas.
dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}