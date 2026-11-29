import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform) // Mengaktifkan plugin Kotlin Multiplatform
    alias(libs.plugins.androidMultiplatformLibrary) // Mengaktifkan library Android untuk KMP
    alias(libs.plugins.composeMultiplatform) // Mengaktifkan Compose Multiplatform
    alias(libs.plugins.composeCompiler) // Mengaktifkan compiler Compose
    kotlin("plugin.serialization") // Mengaktifkan plugin kotlinx.serialization
    alias(libs.plugins.sqldelight) // Mengaktifkan plugin SQLDelight untuk generate kode database
}

kotlin {
    jvmToolchain(11) // Menetapkan target Java 11 secara seragam untuk semua platform

    listOf(
        iosArm64(), // Target perangkat fisik iOS
        iosSimulatorArm64() // Target simulator iOS
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared" // Nama framework iOS yang dihasilkan
            isStatic = true // Mengompilasi framework secara statis
        }
    }

    jvm() // Mengaktifkan target Desktop / JVM

    androidLibrary {
        namespace = "com.laporkampus.shared" // Package namespace modul Android
        compileSdk = libs.versions.android.compileSdk.get().toInt() // Versi SDK kompilasi Android
        minSdk = libs.versions.android.minSdk.get().toInt() // Versi minimal SDK Android

        androidResources {
            enable = true // Mengaktifkan dukungan resource Android di modul shared
        }
        withHostTest {
            isIncludeAndroidResources = true // Menyertakan resource Android saat unit test
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test" // Nama pohon source set untuk instrumented test
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" // Runner pengujian perangkat Android
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview) // Preview UI Compose di Android
            implementation(libs.compose.uiTooling) // Tooling debug UI Compose
            implementation(libs.ktor.client.okhttp) // Engine HTTP OkHttp untuk Android
            implementation(libs.sqldelight.android.driver) // Driver SQLite khusus Android
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin) // Engine HTTP Darwin untuk iOS
            implementation(libs.sqldelight.native.driver) // Driver Native SQLite untuk iOS
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp) // Engine HTTP OkHttp untuk Desktop/JVM
            implementation(libs.sqldelight.sqlite.driver) // Driver SQLite untuk Desktop/JVM
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime) // Runtime dasar Compose
            implementation(libs.compose.foundation) // Komponen layout dasar Compose
            implementation(libs.compose.material3) // Komponen UI Material 3
            implementation(libs.compose.ui) // Inti UI Compose
            implementation(libs.compose.components.resources) // Pengelola aset/resource KMP
            implementation(libs.compose.uiToolingPreview) // Anotasi preview lintas platform
            implementation(libs.androidx.lifecycle.viewmodelCompose) // ViewModel untuk Compose Multiplatform
            implementation(libs.androidx.lifecycle.runtimeCompose) // Lifecycle-aware state collection
            implementation("org.jetbrains.compose.material:material-icons-core:1.7.3") // Ikon standar Material
            implementation("org.jetbrains.androidx.navigation:navigation-compose:2.8.0-alpha10") // Navigasi antar layar
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3") // Parser JSON Kotlin
            implementation(libs.ktor.client.core) // Inti Ktor HTTP Client
            implementation(libs.ktor.client.content.negotiation) // Negosiasi konten JSON otomatis
            implementation(libs.ktor.serialization.kotlinx.json) // Penghubung Ktor dengan kotlinx.serialization
            implementation(libs.sqldelight.runtime) // Runtime SQLDelight untuk commonMain
            implementation(libs.sqldelight.coroutines) // Ekstensi Flow untuk memantau query SQLDelight
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test) // Pustaka pengujian unit bersama
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling) // Tooling runtime Android
}

// Konfigurasi pembangkitan kelas database SQLDelight (wajib di luar blok kotlin)
sqldelight {
    databases {
        create("LaporKampusDatabase") { // Nama kelas database Kotlin yang dibangkitkan
            packageName.set("com.laporkampus.db") // Package tempat kelas database dihasilkan
        }
    }
}