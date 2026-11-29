package com.laporkampus.db

import app.cash.sqldelight.db.SqlDriver // Mengimpor antarmuka SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver // Mengimpor driver SQLite berbasis JDBC untuk Desktop/JVM
import java.io.File // Mengimpor kelas File Java untuk mengecek keberadaan berkas database

// Implementasi actual DriverFactory khusus untuk platform Desktop / JVM
actual class DriverFactory {
    // Membuat driver SQLite berbasis file lokal pada komputer Desktop
    actual fun createDriver(): SqlDriver {
        val dbFile = File(System.getProperty("user.home"), "laporkampus.db") // Menyimpan file db di folder home user
        val driver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}") // Membuka koneksi JDBC ke file SQLite
        if (!dbFile.exists()) { // Mengecek apakah berkas database baru pertama kali dibuat
            LaporKampusDatabase.Schema.create(driver) // Membuat tabel-tabel sesuai skema SQLDelight
        }
        return driver // Mengembalikan driver SQLite yang sudah siap digunakan
    }
}