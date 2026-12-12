plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.riellabs.tombolvolume"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.riellabs.tombolvolume"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "1.1.0"
    }

    signingConfigs {
        create("tetap") {
            val jalurKeystore = System.getenv("KEYSTORE_TETAP")
            if (jalurKeystore != null) {
                storeFile = file(jalurKeystore)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = "androiddebugkey"
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            if (System.getenv("KEYSTORE_TETAP") != null) {
                signingConfig = signingConfigs.getByName("tetap")
            }
        }
        release {
            isMinifyEnabled = false
            if (System.getenv("KEYSTORE_TETAP") != null) {
                signingConfig = signingConfigs.getByName("tetap")
            }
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
