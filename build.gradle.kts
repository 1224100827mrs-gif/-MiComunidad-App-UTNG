plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
    id("kotlin-parcelize")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.kapt")
}

android {
    namespace = "mx.edu.utng.mrs.mycomunidad"
    compileSdk = 34

    defaultConfig {
        applicationId = "mx.edu.utng.mrs.mycomunidad"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {


        // FCM
        implementation("com.google.firebase:firebase-messaging:23.4.0")
        implementation ("com.google.firebase:firebase-analytics:21.5.0")

        // Coroutines
        implementation ("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

        // WorkManager (para notificaciones en segundo plano)
        implementation ("androidx.work:work-runtime-ktx:2.9.0")

    implementation("androidx.compose.material3:material3-window-size-class:1.1.2")
// Otras dependencias de Compose

    implementation("androidx.compose.ui:ui-tooling-preview:1.5.4")

    implementation("androidx.compose.material:material-icons-extended:1.5.4")
// Activity Compose
    implementation("androidx.activity:activity-compose:1.8.0")
// Navigation
    implementation("androidx.navigation:navigation-compose:2.7.4")
// Lifecycle
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    // Core Android
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Compose BOM
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // ✅ CORREGIDO: Material version consistente
    implementation("androidx.compose.material:material:1.6.0")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")




    implementation("io.github.vanpra.compose-material-dialogs:core:0.8.1-rc")

    // 📅 SELECTOR DE FECHAS
    implementation ("io.github.vanpra.compose-material-dialogs:datetime:0.8.1-rc")

    // 📋 PARA EXPORTACIÓN (opcional)
    implementation ("androidx.core:core-ktx:1.12.0")

    // 🔢 MÁS ICONOS
    implementation ("androidx.compose.material:material-icons-extended:1.5.4")

    // ✅ CORREGIDO: Hit Navigation versión compatible
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")

    // ✅ CORREGIDO: Lifecycle para collectAsStateWithLifecycle
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")

    // Material Design
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.compose.ui:ui-text")
    implementation("androidx.compose.ui:ui:1.5.4")
    implementation("androidx.compose.ui:ui-unit:1.5.4")
    implementation("androidx.compose.ui:ui-graphics:1.5.4")

    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:32.7.2"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")

    implementation("androidx.compose.material3:material3:1.1.2")
    implementation("androidx.compose.ui:ui:1.5.4")
    implementation("androidx.compose.ui:ui-tooling:1.5.4")
    // Maps y Location
    implementation("com.google.maps.android:maps-compose:4.3.0")
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // Cámara y Fotos
    implementation("io.coil-kt:coil-compose:2.5.0")
    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")

    // ✅ CORREGIDO: Dependencias Hilt actualizadas
    implementation("com.google.dagger:hilt-android:2.48.1")
    kapt("com.google.dagger:hilt-compiler:2.48.1")

    // ✅ AGREGADO: Para evitar conflictos con Hilt
    implementation("androidx.hilt:hilt-work:1.1.0")
    kapt("androidx.hilt:hilt-compiler:1.1.0")

    // GSON
    implementation("com.google.code.gson:gson:2.10.1")

    // ✅ CORREGIDO: Coroutines version estable
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")

    // Seguridad
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // ✅ CORREGIDO: Accompanist actualizado
    implementation("com.google.accompanist:accompanist-permissions:0.32.0")

    // WorkManager (si usas notificaciones programadas)
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.02.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")



}

// CONFIGURACIÓN KAPT MEJORADA
kapt {
    correctErrorTypes = true
    javacOptions {
        option("-Xmaxerrs", 1000)
        option("-Adagger.hilt.android.internal.disableAndroidSuperclassValidation=true")
    }
}