import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties // Mengimpor kelas Properties Java untuk membaca file local.properties

plugins {
    alias(libs.plugins.kotlinMultiplatform) // Mengaktifkan plugin Kotlin Multiplatform
    alias(libs.plugins.androidMultiplatformLibrary) // Mengaktifkan library Android untuk KMP
    alias(libs.plugins.composeMultiplatform) // Mengaktifkan Compose Multiplatform
    alias(libs.plugins.composeCompiler) // Mengaktifkan compiler Compose
    kotlin("plugin.serialization") // Mengaktifkan plugin kotlinx.serialization
    alias(libs.plugins.sqldelight) // Mengaktifkan plugin SQLDelight untuk generate kode database
}

// Membaca isi file local.properties dari folder root proyek LaporKampus
val localProperties = Properties().apply {
    val fileLocal = rootProject.file("local.properties") // Menunjuk ke berkas local.properties di root proyek
    if (fileLocal.exists()) { // Mengecek apakah berkas local.properties tersedia di komputer lokal
        fileLocal.inputStream().use { load(it) } // Memuat seluruh pasangan kunci=nilai dari local.properties
    }
}

// Mengambil nilai GEMINI_API_KEY dari local.properties (kosong jika belum diisi)
val kunciGeminiApi = localProperties.getProperty("GEMINI_API_KEY", "")

// Menentukan folder output di dalam build/ untuk file Kotlin hasil generate otomatis
val folderGenerateAi = layout.buildDirectory.dir("generated/konfigurasiAi/kotlin")

// Mendaftarkan task Gradle untuk membuat objek KonfigurasiAi yang kompatibel dengan Configuration Cache
val generateKonfigurasiAi by tasks.registering {
    val outputDir = folderGenerateAi // Menyimpan referensi folder tujuan ke variabel lokal task
    val apiKeyLokal: String = kunciGeminiApi // Menyalin nilai String API key ke variabel lokal agar tidak menangkap objek skrip Gradle

    inputs.property("kunciGeminiApi", apiKeyLokal) // Menjadikan nilai API key lokal sebagai input task
    outputs.dir(outputDir) // Menandai folder output yang dihasilkan oleh task ini

    doLast {
        val paketDir = outputDir.get().asFile.resolve("com/laporkampus/ai") // Menentukan sub-folder package com.laporkampus.ai
        paketDir.mkdirs() // Membuat direktori package jika belum ada
        val fileTarget = paketDir.resolve("KonfigurasiAi.kt") // Menentukan nama file Kotlin yang dibangkitkan di folder build
        fileTarget.writeText( // Menulis kode sumber objek KonfigurasiAi hanya menggunakan variabel lokal String
            """
            package com.laporkampus.ai // Package AI LaporKampus

            // Objek konfigurasi hasil generate otomatis dari local.properties
            object KonfigurasiAi {
                const val GEMINI_API_KEY: String = "$apiKeyLokal" // Kunci API Gemini yang dibaca saat proses build
            }
            """.trimIndent()
        )
    }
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
            implementation(compose.desktop.currentOs) // Engine rendering desktop JVM agar UI test berjalan tanpa emulator
        }
        commonMain {
            kotlin.srcDir(generateKonfigurasiAi) // Menghubungkan folder hasil generate KonfigurasiAi ke sourceSet commonMain
            dependencies {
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
                // ... dependensi commonMain lama tetap dipertahankan ...
                implementation(libs.koin.core) // Pustaka inti Dependency Injection Koin
                implementation(libs.koin.compose) // Pustaka KoinApplication untuk Compose Multiplatform
                implementation(libs.koin.compose.viewmodel) // Pustaka koinViewModel() untuk menyuntikkan ViewModel ke layar
            }
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test) // Pustaka pengujian unit bersama
            implementation(libs.kotlin.test) // Pustaka pengujian unit bersama
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0") // Pustaka pengujian coroutine (runTest, StandardTestDispatcher)
            implementation(libs.kotlin.test) // Pustaka assertion dan anotasi @Test lintas platform
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0") // Pustaka runTest dan StandardTestDispatcher untuk menguji coroutine
            implementation(libs.koin.test) // Pustaka KoinTest untuk memverifikasi rakitan modul Koin
            implementation(libs.compose.ui.test) // Pustaka runComposeUiTest untuk pengujian antarmuka pengguna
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