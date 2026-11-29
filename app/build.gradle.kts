plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp) // genera el código de Room (DAO, Database)
}

android {
    namespace = "com.example.notas"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.notas"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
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
}

dependencies {
    // Android básico
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // ViewModel (MVVM). Sin Hilt todavía: se crean a mano en MainActivity
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    debugImplementation(libs.androidx.ui.tooling)

    // Navegación
    implementation(libs.androidx.navigation.compose)

    // Room: base de datos local (infrastructure/db)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Animaciones Lottie (NoDataScreen)
    implementation(libs.lottie.compose)

    // Retrofit + Gson: para leer las notas de la API publicada en Render (infrastructure/remote)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
}
