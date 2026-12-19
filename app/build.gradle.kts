plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.mp3tag.mobile"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mp3tag.mobile"
        minSdk = 31          // Android 12
        targetSdk = 36
        versionCode = 28
        versionName = "0.8.1"
        base.archivesName.set("mp3tag-mobile-v$versionName")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Per-ABI APKs: the FFmpeg .so is large, and a device only ever needs its own ABI.
    // CI ships ARM64 plus a universal build containing both FFmpeg libraries.
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "x86_64")
            isUniversalApk = true
        }
    }

    // Shared debug keystore so local and CI builds are inter-installable
    // (the same signature lets a GitHub-built APK update the sideloaded app).
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // Material 3 Expressive (MaterialExpressiveTheme, MotionScheme, LoadingIndicator...)
    implementation("androidx.compose.material3:material3:1.5.0-alpha01")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")

    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.work:work-runtime-ktx:2.10.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Tagging engine: MP3 (ID3v1/v2.3/v2.4), FLAC, MP4/M4A, Ogg, WAV (RIFF INFO + ID3), DSF (DSD)
    implementation("net.jthink:jaudiotagger:3.0.1")

    testImplementation("junit:junit:4.13.2")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}

// Keep the full native library set in the universal APK. Publish only one
// architecture-specific APK, even when more ABIs are available for testing.
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            if (output.filters.any {
                    it.filterType == com.android.build.api.variant.FilterConfiguration.FilterType.ABI &&
                        it.identifier != "arm64-v8a"
                }) {
                output.enabled.set(false)
            }
        }
    }
}
