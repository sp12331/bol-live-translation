plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.bol.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.bol.app"
        minSdk = 26          // Android 8.0
        targetSdk = 35
        versionCode = 3
        versionName = "0.3-step3-translation"
    }

    // Shared TEST-ONLY signing key, so each new test APK installs as an update over the last one.
    // Never use this key for a Play Store release.
    signingConfigs {
        getByName("debug") {
            storeFile = rootProject.file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // On-device translation (Hindi <-> Telugu). Models download once, then work offline.
    implementation("com.google.mlkit:translate:17.0.3")
}
