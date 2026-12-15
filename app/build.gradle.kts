plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.monoclock.screensaver"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.monoclock.screensaver"
        minSdk = 26
        targetSdk = 35
        versionCode = 10
        versionName = "3.3.1"
    }

    signingConfigs {
        create("release") {
            val ks = file("monoclock-release.jks")
            if (ks.exists()) {
                storeFile = ks
                storePassword = System.getenv("MONOCLOCK_STORE_PASS") ?: "monoclock2026"
                keyAlias = "monoclock"
                keyPassword = System.getenv("MONOCLOCK_KEY_PASS") ?: "monoclock2026"
            }
        }
    }

    buildTypes {
        release {
            val ks = file("monoclock-release.jks")
            if (ks.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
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

    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.animation:animation")
}
