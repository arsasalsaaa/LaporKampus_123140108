package com.laporkampus.ui // Deklarasi package pengujian ViewModel Asisten AI di commonTest

import com.laporkampus.ai.AsistenAi // Mengimpor kontrak interface AsistenAi
import com.laporkampus.ai.AsistenPalsu // Mengimpor implementasi palsu AsistenPalsu
import com.laporkampus.ai.SaranLaporan // Mengimpor model data SaranLaporan
import com.laporkampus.data.SumberUji // Mengimpor sumber data fake untuk test ke-10
import kotlinx.coroutines.Dispatchers // Mengimpor pengatur dispatcher coroutine
import kotlinx.coroutines.ExperimentalCoroutinesApi // Mengimpor anotasi API coroutine eksperimental
import kotlinx.coroutines.test.StandardTestDispatcher // Mengimpor test dispatcher untuk viewModelScope
import kotlinx.coroutines.test.advanceUntilIdle // Mengimpor pemaju antrean coroutine hingga selesai
import kotlinx.coroutines.test.resetMain // Mengimpor pemulih Main dispatcher
import kotlinx.coroutines.test.runTest // Mengimpor runner coroutine test
import kotlinx.coroutines.test.setMain // Mengimpor pengganti Main dispatcher
import kotlin.test.AfterTest // Mengimpor anotasi pembersihan pasca-test
import kotlin.test.BeforeTest // Mengimpor anotasi inisialisasi pra-test
import kotlin.test.Test // Mengimpor anotasi unit test
import kotlin.test.assertEquals // Mengimpor assertion kesamaan nilai
import kotlin.test.assertIs // Mengimpor assertion pengecekan tipe sealed interface

// Implementasi fake AsistenAi yang sengaja mengembalikan Result.failure untuk menguji jalur gagal
class AsistenGagal : AsistenAi {
    override suspend fun analisisLaporan(deskripsi: String): Result<SaranLaporan> =
        Result.failure(IllegalStateException("kuota habis")) // Mengembalikan kegagalan tanpa crash
}

// Kelas pengujian siklus keadaan pada AsistenViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {

    @BeforeTest
    fun mulai() {
        // Mengganti Dispatchers.Main dengan StandardTestDispatcher selama pengujian
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun selesai() {
        // Mereset Dispatchers.Main setelah setiap test selesai dijalankan
        Dispatchers.resetMain()
    }

    @Test
    fun awalnyaKosong() {
        // Arrange: membuat instance AsistenViewModel menggunakan AsistenPalsu
        val vm = AsistenViewModel(AsistenPalsu())
        // Act & Assert: memastikan keadaan awal layar berada pada KeadaanAsisten.Kosong
        assertEquals(KeadaanAsisten.Kosong, vm.keadaan.value)
    }

    @Test
    fun asistenBerhasilMenampilkanSaran() = runTest {
        // Arrange: menyiapkan ViewModel dengan AsistenPalsu dan mengisi deskripsi laporan
        val vm = AsistenViewModel(AsistenPalsu())
        vm.ubahInput("AC di GKU 1 R201 netes ke meja")

        // Act: meminta saran AI dan menjalankan coroutine hingga selesai
        vm.mintaSaran()
        advanceUntilIdle()

        // Assert: memastikan keadaan berubah menjadi KeadaanAsisten.Berhasil yang memuat SaranLaporan
        assertIs<KeadaanAsisten.Berhasil>(vm.keadaan.value)
    }

    @Test
    fun asistenGagalMenampilkanPesan() = runTest {
        // Arrange: menyuntikkan fake AsistenGagal ke dalam AsistenViewModel
        val vm = AsistenViewModel(AsistenGagal())
        vm.ubahInput("AC di GKU 1 R201 netes ke meja")

        // Act: memicu permintaan saran AI dan menunggu coroutine selesai menangani kegagalan
        vm.mintaSaran()
        advanceUntilIdle()

        // Assert: memastikan keadaan berubah menjadi KeadaanAsisten.Gagal tanpa melempar exception ke UI
        assertIs<KeadaanAsisten.Gagal>(vm.keadaan.value)
    }

    @Test
    fun judulLebihDari40KarakterDipotongOtomatis() {
        // Arrange: menyiapkan FormLaporanViewModel untuk melengkapi unit test ke-10
        val vm = FormLaporanViewModel(SumberUji())
        val teksPanjang = "A".repeat(55) // Membuat string sepanjang 55 karakter

        // Act: memasukkan teks panjang ke kolom judul
        vm.ubahJudul(teksPanjang)

        // Assert: memastikan panjang judul otomatis dipotong menjadi maksimal 40 karakter
        assertEquals(40, vm.uiState.value.judul.length)
    }
}