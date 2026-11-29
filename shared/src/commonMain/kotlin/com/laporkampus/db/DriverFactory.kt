package com.laporkampus.db // Menyimpan komponen database di package com.laporkampus.db

import app.cash.sqldelight.db.SqlDriver // Mengimpor antarmuka driver SQLite lintas platform dari SQLDelight

// Deklarasi kelas expect yang implementasi konkretnya disediakan oleh masing-masing platform
expect class DriverFactory {
    // Fungsi pabrik untuk membuat instance SqlDriver sesuai sistem operasi perangkat
    fun createDriver(): SqlDriver
}

// Fungsi pembantu di commonMain untuk membangun objek LaporKampusDatabase siap pakai dari DriverFactory
fun buatDatabase(driverFactory: DriverFactory): LaporKampusDatabase {
    val driver = driverFactory.createDriver() // Membuat driver SQLite spesifik platform
    return LaporKampusDatabase(driver) // Membungkus driver ke dalam kelas database hasil generate SQLDelight
}