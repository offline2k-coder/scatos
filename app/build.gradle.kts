plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.scatos.app"
    compileSdk = 35
    buildToolsVersion = "35.0.0"
    defaultConfig {
        applicationId = "com.scatos.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "2026.11.29"
    }
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("SCATOS_KEYSTORE") ?: "/home/jp/keys/scatos-release.jks")
            storePassword = System.getenv("SCATOS_KEYSTORE_PASS")
            keyAlias = System.getenv("SCATOS_KEY_ALIAS") ?: "scatos"
            keyPassword = System.getenv("SCATOS_KEY_PASS")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { }
