package com.laporkampus.data

import app.cash.sqldelight.coroutines.asFlow // Mengubah Query SQLDelight menjadi Flow reaktif
import app.cash.sqldelight.coroutines.mapToList // Memetakan baris query menjadi List<T> secara otomatis saat tabel berubah
import com.laporkampus.db.LaporKampusDatabase // Mengimpor kelas database hasil generate SQLDelight
import com.laporkampus.db.Laporan as LaporanDb // Alias untuk model tabel SQLDelight agar tidak bentrok dengan model domain
import com.laporkampus.model.Laporan // Mengimpor model domain Laporan yang dipakai oleh UI
import com.laporkampus.model.StatusLaporan // Mengimpor sealed class StatusLaporan
import kotlinx.coroutines.Dispatchers // Mengimpor Dispatchers untuk mengatur thread eksekusi I/O
import kotlinx.coroutines.IO // Mengimpor Dispatchers.IO khusus Kotlin Multiplatform
import kotlinx.coroutines.flow.Flow // Mengimpor aliran data asinkron Flow
import kotlinx.coroutines.flow.map // Mengimpor operator transformasi map pada Flow
import kotlinx.coroutines.withContext // Mengimpor withContext untuk memindahkan operasi database ke thread IO

// Kelas SumberLaporanOffline menerapkan pola offline-first (SQLite lokal sebagai sumber utama tampilan)
class SumberLaporanOffline(
    private val db: LaporKampusDatabase, // Instance database SQLDelight lokal
    private val jaringan: SumberLaporanJaringan // Sumber data jaringan (REST API) untuk sinkronisasi ke server
) {
    private val queries = db.laporanQueries // Mengambil kumpulan query dari tabel Laporan

    // 1. pantauSemua(): memantau isi tabel Laporan secara real-time sebagai Flow<List<Laporan>>
    fun pantauSemua(): Flow<List<Laporan>> =
        queries.semua() // Menjalankan query 'semua' (SELECT * FROM Laporan ORDER BY id DESC)
            .asFlow() // Mengubah query menjadi Flow yang aktif memantau perubahan tabel
            .mapToList(Dispatchers.IO) // Mengonversi kursor database menjadi List<LaporanDb> di thread IO
            .map { daftarDb -> // Mengubah setiap baris tabel SQLite menjadi objek domain Laporan
                daftarDb.map { it.keDomain() }
            }

    // 2. segarkan(): mengambil data terbaru dari server lalu menyimpannya ke SQLite lokal dalam satu transaksi
    suspend fun segarkan() = withContext(Dispatchers.IO) { // Menjalankan sinkronisasi di thread IO
        val dataTerbaru = jaringan.semua() // Mengambil daftar laporan terbaru dari API jaringan
        db.transaction { // Membungkus hapus & simpan dalam 1 transaksi atomik agar UI tidak berkedip kosong
            queries.hapusSemua() // Menghapus cache laporan lama di SQLite lokal
            dataTerbaru.forEach { laporan -> // Menyimpan setiap laporan baru dari server ke SQLite lokal
                queries.simpan(
                    id = laporan.id.toLong(), // Konversi Int domain ke Long SQLite
                    judul = laporan.judul, // Menyimpan judul laporan
                    lokasi = laporan.lokasi, // Menyimpan lokasi laporan
                    fotoUrl = laporan.fotoUrl, // Menyimpan URL foto (nullable)
                    status = laporan.status.keTeks() // Mengubah StatusLaporan menjadi String untuk disimpan di SQLite
                )
            }
        }
    }

    // Fungsi tambahan: mengirim laporan baru ke jaringan sekaligus menyimpannya ke SQLite lokal
    suspend fun kirimDanSimpan(laporan: Laporan): Laporan = withContext(Dispatchers.IO) {
        val terkirim = jaringan.kirim(laporan) // Mengirim laporan ke API jaringan
        val idSimpan = if (terkirim.id != 0) terkirim.id.toLong() else (queries.semua().executeAsList().maxOfOrNull { it.id } ?: 0L) + 1L
        queries.simpan(
            id = idSimpan, // Menyimpan laporan baru ke database lokal
            judul = terkirim.judul,
            lokasi = terkirim.lokasi,
            fotoUrl = terkirim.fotoUrl,
            status = terkirim.status.keTeks()
        )
        terkirim // Mengembalikan laporan yang berhasil dikirim
    }
}

// Fungsi ekstensi untuk mengubah baris tabel SQLite (LaporanDb) menjadi model domain (Laporan)
private fun LaporanDb.keDomain(): Laporan = Laporan(
    id = id.toInt(), // Konversi Long SQLite kembali ke Int domain
    judul = judul,
    lokasi = lokasi,
    fotoUrl = fotoUrl,
    status = status.keStatusLaporan() // Mengubah String status dari SQLite kembali ke StatusLaporan
)

// Fungsi ekstensi untuk mengubah StatusLaporan menjadi String saat disimpan ke SQLite
private fun StatusLaporan.keTeks(): String = when (this) {
    StatusLaporan.Baru -> "BARU"
    is StatusLaporan.Diproses -> "DIPROSES:$petugas"
    is StatusLaporan.Selesai -> "SELESAI:$catatan"
    is StatusLaporan.Ditolak -> "DITOLAK:$alasan"
}

// Fungsi ekstensi untuk mengubah String dari SQLite kembali menjadi objek StatusLaporan
private fun String.keStatusLaporan(): StatusLaporan = when {
    startsWith("DIPROSES:") -> StatusLaporan.Diproses(removePrefix("DIPROSES:"))
    startsWith("SELESAI:") -> StatusLaporan.Selesai(removePrefix("SELESAI:"))
    startsWith("DITOLAK:") -> StatusLaporan.Ditolak(removePrefix("DITOLAK:"))
    else -> StatusLaporan.Baru
}