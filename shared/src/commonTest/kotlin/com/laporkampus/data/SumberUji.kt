package com.laporkampus.data

import com.laporkampus.model.Laporan // Mengimpor model domain Laporan
import kotlinx.coroutines.flow.Flow // Mengimpor Flow untuk implementasi fungsi pantau
import kotlinx.coroutines.flow.flowOf // Mengimpor pembangun Flow statis flowOf

// Implementasi fake dari interface Sumber<Laporan> untuk pengujian tanpa server asli
class SumberUji : Sumber<Laporan> {
    val terkirim = mutableListOf<Laporan>() // Menyimpan daftar laporan yang berhasil dikirim selama test
    var gagal: Boolean = false // Sakelar untuk mengatur skenario kegagalan jaringan secara sengaja

    // Mengembalikan seluruh laporan yang tersimpan di memori fake secara langsung
    override suspend fun semua(): List<Laporan> = terkirim.toList()

    // Mencari satu laporan berdasarkan ID dari daftar terkirim
    override suspend fun ambil(id: Int): Laporan = terkirim.first { it.id == id }

    // Memancarkan aliran data laporan berdasarkan ID sebagai Flow
    override fun pantau(id: Int): Flow<Laporan> = flowOf(terkirim.first { it.id == id })

    // Mensimulasikan pengiriman laporan baru atau melempar error saat properti gagal bernilai true
    override suspend fun kirim(baru: Laporan): Laporan {
        if (gagal) error("internet kampus mati") // Memicu kegagalan jika sakelar gagal diaktifkan
        val hasil = baru.copy(id = terkirim.size + 1) // Memberi ID berurutan pada laporan baru
        terkirim += hasil // Mencatat laporan ke daftar terkirim untuk diperiksa di assert
        return hasil // Mengembalikan objek Laporan hasil simpan
    }
}