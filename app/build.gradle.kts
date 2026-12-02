
plugins {
    id("org.jetbrains.kotlinx.kover") version "0.9.1"
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "cl.duoc.vitairosm"
    compileSdk = 35

    defaultConfig {
        applicationId = "cl.duoc.vitairosm"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Configuracion segura de firma digital
    signingConfigs {
        create("release") {
            storeFile = file("vitairos-release.jks")
            storePassword = System.getenv("VITAIROS_STORE_PASS")
            keyAlias = "vitairos"
            keyPassword = System.getenv("VITAIROS_KEY_PASS")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Pruebas unitarias
    // JUnit + MockK + Coroutines Test
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Room, Navigation y Lifecycle ViewModel
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.material.icons.core)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.navigation.compose)

    // Retrofit + Gson + OkHttp
    // Microservicios Spring Boot y API externa
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
}

// Cobertura de logica de negocio.
// Excluye UI, codigo generado e infraestructura Android.
kover {
    reports {
        filters {
            includes {
                classes(
                    "cl.duoc.vitairos.data.VitairosRepository*",
                    "cl.duoc.vitairos.domain.*",
                    "cl.duoc.vitairos.utils.*",
                    "cl.duoc.vitairos.ui.viewmodels.*"
                )
            }
        }

        verify {
            rule {
                minBound(80)
            }
        }
    }
}
