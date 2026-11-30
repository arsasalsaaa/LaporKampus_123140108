package com.laporkampus.platform // Package tempat menyimpan kontrak dan versi palsu fitur platform

// Model data sederhana untuk merepresentasikan paket notifikasi lintas platform
data class PesanNotifikasi(
    val id: Int,         // Identitas unik notifikasi
    val judul: String,   // Judul notifikasi yang tampil di bilah status/tray
    val isi: String      // Isi ringkas pesan notifikasi
)

// Interface kontrak fitur Notifikasi untuk proyek kelompok (implementasi nyata di Android & Desktop/JVM)
interface LayananNotifikasi {
    fun izinAktif(): Boolean // Mengecek apakah izin notifikasi sudah diberikan oleh sistem/pengguna
    fun tampilkan(notifikasi: PesanNotifikasi) // Menampilkan notifikasi ke perangkat pengguna
    fun batalkan(id: Int) // Menghapus/membatalkan notifikasi berdasarkan id-nya
}

// Versi palsu (Fake) untuk pengujian logika dan unit test tanpa membutuhkan sistem operasi asli
class LayananNotifikasiPalsu(
    var simulasiIzinDiberikan: Boolean = true // Properti pengatur simulasi status izin (default: diizinkan)
) : LayananNotifikasi {

    val riwayatTampil = mutableListOf<PesanNotifikasi>() // Menyimpan seluruh notifikasi yang berhasil ditampilkan
    val riwayatDibatalkan = mutableListOf<Int>() // Menyimpan daftar ID notifikasi yang dibatalkan

    override fun izinAktif(): Boolean { // Mengembalikan status izin simulasi
        return simulasiIzinDiberikan // Mengembalikan nilai true/false sesuai skenario pengujian
    }

    override fun tampilkan(notifikasi: PesanNotifikasi) { // Menyimulasikan pengiriman notifikasi
        if (!izinAktif()) { // Mengecek apakah izin notifikasi sedang ditolak
            println("LayananNotifikasiPalsu -> Gagal tampil (izin ditolak): ${notifikasi.judul}") // Mencatat kegagalan ke konsol
            return // Menghentikan proses jika izin tidak aktif
        }
        riwayatTampil.add(notifikasi) // Menyimpan objek notifikasi ke daftar riwayatTampil
        println("LayananNotifikasiPalsu -> Tampil [${notifikasi.id}] ${notifikasi.judul}: ${notifikasi.isi}") // Mencetak log verifikasi
    }

    override fun batalkan(id: Int) { // Menyimulasikan pembatalan notifikasi
        riwayatDibatalkan.add(id) // Mencatat ID yang dibatalkan ke list riwayatDibatalkan
        riwayatTampil.removeAll { it.id == id } // Menghapus notifikasi dengan ID tersebut dari daftar aktif
        println("LayananNotifikasiPalsu -> Notifikasi ID $id dibatalkan") // Mencetak log pembatalan
    }
}