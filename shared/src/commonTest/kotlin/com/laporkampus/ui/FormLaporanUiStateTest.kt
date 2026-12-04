package com.laporkampus.ui // Deklarasi package pengujian UI State di commonTest

import kotlin.test.Test // Mengimpor anotasi penanda fungsi unit test
import kotlin.test.assertFalse // Mengimpor assertion untuk memastikan nilai bernilai false
import kotlin.test.assertTrue // Mengimpor assertion untuk memastikan nilai bernilai true

// Kelas pengujian aturan validasi pada FormLaporanUiState
class FormLaporanUiStateTest {

    @Test
    fun formKosongTidakBisaDikirim() {
        // Arrange: menyiapkan state form bawaan yang judul dan lokasinya masih kosong
        val state = FormLaporanUiState()
        // Act: membaca hasil perhitungan properti bisaKirim
        val hasil = state.bisaKirim
        // Assert: memastikan form kosong ditolak untuk dikirim
        assertFalse(hasil)
    }

    @Test
    fun judulHanyaSpasiTidakBisaDikirim() {
        // Arrange: mengisi judul hanya dengan tiga spasi sementara lokasi sudah terisi valid
        val state = FormLaporanUiState(judul = "   ", lokasi = "GKU 1 R201")
        // Act: mengevaluasi properti bisaKirim pada state tersebut
        val hasil = state.bisaKirim
        // Assert: memastikan judul yang hanya berisi spasi dianggap tidak valid (false)
        assertFalse(hasil)
    }

    @Test
    fun judulDanLokasiTerisiBisaDikirim() {
        // Arrange: mengisi judul dan lokasi laporan dengan teks yang valid
        val state = FormLaporanUiState(judul = "AC mati", lokasi = "GKU 1 R201")
        // Act: membaca status kesiapan pengiriman form
        val hasil = state.bisaKirim
        // Assert: memastikan tombol kirim diizinkan aktif (true)
        assertTrue(hasil)
    }

    @Test
    fun sedangMengirimTidakBisaDikirimLagi() {
        // Arrange: menyiapkan form terisi lengkap yang statusnya sedang dalam proses pengiriman
        val state = FormLaporanUiState(
            judul = "AC mati",
            lokasi = "GKU 1 R201",
            sedangMengirim = true
        )
        // Act: mengevaluasi apakah pengiriman ganda dicegah oleh bisaKirim
        val hasil = state.bisaKirim
        // Assert: memastikan form tidak dapat dikirim ulang selama sedangMengirim bernilai true
        assertFalse(hasil)
    }
}