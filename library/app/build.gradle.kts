plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "ua.pkng.library"
    compileSdk = 34

    defaultConfig {
        applicationId = "ua.pkng.library"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        // адреса бекенду: 10.0.2.2 — це localhost комп'ютера, на якому запущено емулятор
        buildConfigField("String", "API_URL", "\"http://10.0.2.2:5000/api\"")
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
}
