package com.laporkampus.db

import app.cash.sqldelight.db.SqlDriver // Mengimpor antarmuka SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver // Mengimpor driver SQLite native untuk iOS

// Implementasi actual DriverFactory khusus untuk platform iOS
actual class DriverFactory {
    // Membuat driver SQLite native iOS dengan nama file "laporkampus.db"
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(
            schema = LaporKampusDatabase.Schema, // Skema tabel yang dibangkitkan dari Laporan.sq
            name = "laporkampus.db" // Nama berkas SQLite di sandbox aplikasi iOS
        )
    }
}