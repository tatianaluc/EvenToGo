plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "es.ies.cm.dam2.pmdm.eventogo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "es.ies.cm.dam2.pmdm.eventogo"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    // Room: la librería y el procesador que genera el código de la bd al compilar (el proyecto es Java)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    // Retrofit (llamadas a la API) + Gson (pasa el JSON a objetos Java) + Glide (carga imágenes desde una URL)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.glide)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}