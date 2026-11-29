package com.laporkampus.db

import android.content.Context // Mengimpor Context Android untuk mengakses direktori database internal aplikasi
import app.cash.sqldelight.db.SqlDriver // Mengimpor antarmuka SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver // Mengimpor driver SQLite bawaan Android

// Implementasi actual DriverFactory khusus untuk platform Android
actual class DriverFactory(
    private val context: Context // Menerima Context aplikasi untuk menentukan lokasi file database .db
) {
    // Membuat driver SQLite Android dengan skema LaporKampusDatabase dan nama file "laporkampus.db"
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = LaporKampusDatabase.Schema, // Skema tabel yang dibangkitkan dari Laporan.sq
            context = context, // Konteks aplikasi Android
            name = "laporkampus.db" // Nama berkas SQLite yang disimpan di penyimpanan internal perangkat
        )
    }
}