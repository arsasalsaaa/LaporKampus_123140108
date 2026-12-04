package com.laporkampus.ui // Deklarasi package pengujian ViewModel di commonTest

import com.laporkampus.data.SumberUji // Mengimpor sumber data fake SumberUji
import kotlinx.coroutines.Dispatchers // Mengimpor pengatur dispatcher coroutine
import kotlinx.coroutines.ExperimentalCoroutinesApi // Mengimpor anotasi API coroutine eksperimental untuk pengujian
import kotlinx.coroutines.test.StandardTestDispatcher // Mengimpor dispatcher virtual untuk mengendalikan antrean coroutine
import kotlinx.coroutines.test.advanceUntilIdle // Mengimpor fungsi pengeksekusi seluruh coroutine tertunda hingga selesai
import kotlinx.coroutines.test.resetMain // Mengimpor pemulih Dispatchers.Main setelah test selesai
import kotlinx.coroutines.test.runTest // Mengimpor runner coroutine test dengan waktu virtual
import kotlinx.coroutines.test.setMain // Mengimpor pengganti Dispatchers.Main selama pengujian JVM
import kotlin.test.AfterTest // Mengimpor anotasi pembersihan pasca-test
import kotlin.test.BeforeTest // Mengimpor anotasi persiapan pra-test
import kotlin.test.Test // Mengimpor anotasi penanda fungsi unit test
import kotlin.test.assertEquals // Mengimpor assertion kesamaan dua nilai
import kotlin.test.assertNotNull // Mengimpor assertion bahwa nilai tidak null

// Kelas pengujian perilaku FormLaporanViewModel pada skenario pengiriman berhasil dan gagal
@OptIn(ExperimentalCoroutinesApi::class)
class FormLaporanViewModelTest {
    private val sumber = SumberUji() // Menyiapkan sumber data fake sebagai pengganti API jaringan

    @BeforeTest
    fun mulai() {
        // Mengganti Dispatchers.Main dengan StandardTestDispatcher karena JVM test tidak memiliki UI thread Android
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun selesai() {
        // Mengembalikan Dispatchers.Main ke kondisi semula setelah setiap test selesai
        Dispatchers.resetMain()
    }

    @Test
    fun kirimBerhasilMengosongkanForm() = runTest {
        // Arrange: menyiapkan ViewModel dengan SumberUji dan mengisi judul serta lokasi valid
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1 R201")

        // Act: memanggil kirimLaporan() lalu menjalankan semua coroutine di viewModelScope hingga selesai
        vm.kirimLaporan()
        advanceUntilIdle()

        // Assert: memastikan 1 laporan masuk ke SumberUji dan kolom judul kembali dikosongkan
        assertEquals(1, sumber.terkirim.size)
        assertEquals("", vm.uiState.value.judul)
    }

    @Test
    fun kirimGagalTidakMenghapusIsian() = runTest {
        // Arrange: mengatur SumberUji agar gagal lalu mengisi kolom form
        sumber.gagal = true
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1 R201")

        // Act: memicu pengiriman laporan dan menunggu coroutine selesai menangani error
        vm.kirimLaporan()
        advanceUntilIdle()

        // Assert: memastikan ketikan pengguna tidak hilang dan pesan error muncul di uiState
        assertEquals("AC mati", vm.uiState.value.judul)
        assertNotNull(vm.uiState.value.pesan)
    }
}