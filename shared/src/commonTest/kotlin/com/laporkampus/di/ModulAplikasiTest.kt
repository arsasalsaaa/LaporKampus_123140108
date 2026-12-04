package com.laporkampus.di // Deklarasi package pengujian modul DI Koin di commonTest

import com.laporkampus.ai.AsistenAi // Mengimpor kontrak interface AsistenAi
import com.laporkampus.ai.AsistenPalsu // Mengimpor implementasi palsu AsistenPalsu tanpa koneksi internet
import com.laporkampus.data.Sumber // Mengimpor kontrak interface sumber data generik
import com.laporkampus.data.SumberUji // Mengimpor sumber data fake SumberUji tanpa jaringan
import com.laporkampus.db.DrafQueries // Mengimpor tipe parameter opsional DrafQueries
import com.laporkampus.model.Laporan // Mengimpor model domain Laporan
import com.laporkampus.ui.AsistenViewModel // Mengimpor ViewModel fitur Asisten AI
import com.laporkampus.ui.DetailViewModel // Mengimpor ViewModel fitur Detail Laporan
import com.laporkampus.ui.FormLaporanViewModel // Mengimpor ViewModel fitur Form Laporan
import com.laporkampus.ui.KeadaanAsisten // Mengimpor sealed interface KeadaanAsisten
import kotlinx.coroutines.Dispatchers // Mengimpor pengatur dispatcher coroutine
import kotlinx.coroutines.ExperimentalCoroutinesApi // Mengimpor anotasi API coroutine eksperimental
import kotlinx.coroutines.test.StandardTestDispatcher // Mengimpor dispatcher virtual untuk pengujian coroutine
import kotlinx.coroutines.test.advanceUntilIdle // Mengimpor pemaju antrean coroutine hingga selesai
import kotlinx.coroutines.test.resetMain // Mengimpor pemulih Dispatchers.Main setelah test
import kotlinx.coroutines.test.runTest // Mengimpor runner coroutine test
import kotlinx.coroutines.test.setMain // Mengpor pengganti Dispatchers.Main selama test JVM
import org.koin.core.context.startKoin // Mengimpor fungsi memulai wadah Koin di pengujian
import org.koin.core.context.stopKoin // Mengimpor fungsi menghentikan wadah Koin setelah pengujian
import org.koin.core.parameter.parametersOf // Mengimpor pembungkus parameter tambahan Koin
import org.koin.dsl.module // Mengimpor pembangun modul Koin
import org.koin.test.KoinTest // Mengimpor interface KoinTest untuk menggunakan get()
import org.koin.test.get // Mengimpor fungsi pengambilan instance dari Koin di dalam KoinTest
import kotlin.test.AfterTest // Mengimpor anotasi pembersihan pasca-test
import kotlin.test.BeforeTest // Mengimpor anotasi persiapan pra-test
import kotlin.test.Test // Mengimpor anotasi fungsi unit test
import kotlin.test.assertEquals // Mengimpor assertion kesamaan nilai
import kotlin.test.assertIs // Mengimpor assertion pengecekan tipe
import kotlin.test.assertTrue // Mengimpor assertion kondisi bernilai true
// ... import tetap sama, ganti import kotlin.test.assertTrue menjadi:
import kotlin.test.assertNotNull // Mengimpor assertion objek tidak null

// Kelas pengujian untuk membuktikan Koin menyuntikkan modul uji tanpa memanggil internet
@OptIn(ExperimentalCoroutinesApi::class)
class ModulAplikasiTest : KoinTest {
    private val sumberUji = SumberUji() // Instance fake yang akan disuntikkan ke wadah Koin pengujian

    // Modul Koin tiruan yang menggantikan lapisan jaringan dan Gemini API dengan versi uji lokal
    private val dataUjiModule = module {
        single<Sumber<Laporan>> { sumberUji } // Mengganti SumberLaporanJaringan dengan SumberUji tanpa internet
        single<AsistenAi> { AsistenPalsu() } // Mengganti AsistenGemini dengan AsistenPalsu tanpa kuota API
    }

    @BeforeTest
    fun mulai() {
        Dispatchers.setMain(StandardTestDispatcher()) // Mengatur Main dispatcher virtual untuk viewModelScope
        stopKoin() // Memastikan tidak ada sesi Koin lama yang tertinggal sebelum memulai sesi baru
        startKoin {
            modules(dataUjiModule, uiModule) // Memuat modul data tiruan bersama uiModule asli
        }
    }

    @AfterTest
    fun selesai() {
        stopKoin() // Membersihkan wadah Koin setelah test selesai agar tidak bocor ke test berikutnya
        Dispatchers.resetMain() // Mengembalikan Dispatchers.Main ke kondisi semula
    }

    @Test
    fun koinMenyuntikkanSumberUjiTanpaMemanggilInternet() = runTest {
        // Arrange: mengambil FormLaporanViewModel langsung dari wadah Koin dengan drafQueries = null
        val vm: FormLaporanViewModel = get { parametersOf(null as DrafQueries?) }
        vm.ubahJudul("Kipas kelas rusak")
        vm.ubahLokasi("GKU 2 R102")

        // Act: mengirim laporan lewat ViewModel hasil rakitan Koin
        vm.kirimLaporan()
        advanceUntilIdle()

        // Assert: memastikan data masuk ke SumberUji lokal (bukan server internet) dan form kembali kosong
        assertEquals(1, sumberUji.terkirim.size)
        assertEquals("Kipas kelas rusak", sumberUji.terkirim.first().judul)
        assertEquals("", vm.uiState.value.judul)
    }

    @Test
    fun koinMenyuntikkanAsistenPalsuDanDetailViewModel() = runTest {
        // Arrange: mengambil AsistenViewModel dan DetailViewModel dari wadah Koin
        val asistenVm: AsistenViewModel = get()
        val detailVm: DetailViewModel = get { parametersOf(1) }

        // Act: meminta saran AI menggunakan AsistenPalsu yang disuntikkan Koin
        asistenVm.ubahInput("Proyektor ruang GKU 1 mati total")
        asistenVm.mintaSaran()
        advanceUntilIdle()

        // Assert: memastikan saran berhasil dimuat secara lokal dan DetailViewModel berhasil dirakit Koin
        assertIs<KeadaanAsisten.Berhasil>(asistenVm.keadaan.value)
        assertNotNull(detailVm)
    }
}