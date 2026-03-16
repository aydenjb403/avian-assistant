plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    kotlin("kapt")
}
configurations.all {
    resolutionStrategy {
        force("com.google.guava:guava:31.1-android")
    }
}
android {
    namespace = "barbera.msoe.avianassistant"
    compileSdk = 35

    defaultConfig {
        applicationId = "barbera.msoe.avianassistant"
        minSdk = 30
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildFeatures {
        compose = true
    }



    kotlinOptions {
        jvmTarget = "1.8"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.material3.android)
    implementation(libs.androidx.compiler)
    implementation(libs.androidx.ui.test.android)
    implementation(libs.androidx.room.common.jvm)
    implementation(libs.androidx.room.runtime.android)
    implementation(libs.protolite.well.known.types)
    implementation(libs.androidx.runtime.livedata)
    // Compose BOM
    val composeBom = platform("androidx.compose:compose-bom:2023.10.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    // Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Compose UI
    implementation("androidx.compose.ui:ui")

    implementation("androidx.compose.ui:ui-tooling-preview")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // CameraX
    implementation("androidx.camera:camera-core:1.3.1")
    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")
    implementation("androidx.camera:camera-video:1.3.1")

    // Debug tooling
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    implementation("androidx.camera:camera-core:1.3.1") {
        exclude(group = "com.google.guava", module = "listenablefuture")
    }
    implementation("androidx.camera:camera-camera2:1.3.1") {
        exclude(group = "com.google.guava", module = "listenablefuture")
    }
    implementation("io.coil-kt:coil-compose:2.4.0")
    // PyTorch Mobile Core
    implementation("org.pytorch:pytorch_android:1.13.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    // PyTorch Mobile Vision helpers (for image transforms)
    implementation("org.pytorch:pytorch_android_torchvision:1.13.0")


    implementation("androidx.room:room-runtime:2.7.1")
    kapt("androidx.room:room-compiler:2.7.1") //

    // Optional - for Room with Kotlin coroutines
    implementation("androidx.room:room-ktx:2.7.1")
    implementation(libs.kotlinx.metadata.jvm)
    implementation("androidx.compose.material:material-icons-extended")
}
