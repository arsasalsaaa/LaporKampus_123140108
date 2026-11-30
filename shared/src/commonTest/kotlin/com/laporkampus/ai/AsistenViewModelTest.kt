package com.laporkampus.ai // Package pengujian komponen AI LaporKampus

import com.laporkampus.ui.AsistenViewModel // Mengimpor AsistenViewModel yang diuji
import com.laporkampus.ui.KeadaanAsisten // Mengimpor sealed interface 4 keadaan layar Asisten
import kotlinx.coroutines.Dispatchers // Mengimpor dispatcher coroutine
import kotlinx.coroutines.ExperimentalCoroutinesApi // Mengimpor anotasi API eksperimental pengujian coroutine
import kotlinx.coroutines.test.StandardTestDispatcher // Mengimpor dispatcher uji yang dapat dikontrol waktunya
import kotlinx.coroutines.test.advanceUntilIdle // Mengimpor fungsi untuk menyelesaikan seluruh coroutine tertunda
import kotlinx.coroutines.test.resetMain // Mengimpor fungsi pemulihan Main dispatcher setelah tes
import kotlinx.coroutines.test.runTest // Mengimpor blok pengujian coroutine
import kotlinx.coroutines.test.setMain // Mengimpor fungsi pengganti Main dispatcher selama unit test
import kotlin.test.AfterTest // Mengimpor anotasi pembersihan setelah setiap tes
import kotlin.test.BeforeTest // Mengimpor anotasi persiapan sebelum setiap tes
import kotlin.test.Test // Mengimpor anotasi fungsi pengujian
import kotlin.test.assertEquals // Mengimpor fungsi verifikasi kesamaan nilai
import kotlin.test.assertIs // Mengimpor fungsi verifikasi tipe keadaan

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {

    private val testDispatcher = StandardTestDispatcher() // Dispatcher terkontrol untuk menguji viewModelScope

    @BeforeTest
    fun siapkan() {
        Dispatchers.setMain(testDispatcher) // Mengarahkan Dispatchers.Main ke testDispatcher
    }

    @AfterTest
    fun bersihkan() {
        Dispatchers.resetMain() // Mengembalikan Dispatchers.Main ke kondisi semula
    }

    @Test
    fun mintaSaran_denganAsistenGagal_berubahKeKeadaanGagalTanpaCrash() = runTest {
        val vm = AsistenViewModel(asisten = AsistenGagal(pesanError = "Simulasi gagal jaringan", jedaSimulasiMs = 100L))
        assertIs<KeadaanAsisten.Kosong>(vm.keadaan.value) // Memastikan keadaan awal adalah Kosong

        vm.ubahInput("Lampu koridor gedung C mati") // Mengisi input laporan
        vm.mintaSaran() // Memicu permintaan analisis
        advanceUntilIdle() // Menjalankan coroutine hingga selesai

        val hasil = assertIs<KeadaanAsisten.Gagal>(vm.keadaan.value) // Memastikan keadaan akhir adalah Gagal
        assertEquals("Simulasi gagal jaringan", hasil.pesan) // Memastikan pesan galat diteruskan ke UI
    }

    @Test
    fun mintaSaran_denganAsistenPalsu_berubahKeKeadaanBerhasil() = runTest {
        val vm = AsistenViewModel(asisten = AsistenPalsu(jedaSimulasiMs = 100L))
        vm.ubahInput("AC ruang E201 bocor") // Mengisi input laporan bertema AC
        vm.mintaSaran() // Memicu permintaan analisis
        advanceUntilIdle() // Menjalankan coroutine hingga selesai

        val hasil = assertIs<KeadaanAsisten.Berhasil>(vm.keadaan.value) // Memastikan keadaan akhir adalah Berhasil
        assertEquals("AC_VENTILASI", hasil.saran.kategori) // Memastikan kategori terdeteksi sesuai skema
    }
}