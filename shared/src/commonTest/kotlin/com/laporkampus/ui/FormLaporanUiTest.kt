package com.laporkampus.ui // Deklarasi package pengujian antarmuka pengguna di commonTest

import androidx.compose.ui.test.ExperimentalTestApi // Mengimpor anotasi API UI testing eksperimental
import androidx.compose.ui.test.assertIsEnabled // Mengimpor assertion bahwa tombol dalam keadaan aktif
import androidx.compose.ui.test.assertIsNotEnabled // Mengimpor assertion bahwa tombol dalam keadaan nonaktif
import androidx.compose.ui.test.onNodeWithText // Mengimpor pencari komponen UI berdasarkan teks/label
import androidx.compose.ui.test.performTextInput // Mengimpor aksi simulasi pengetikan teks oleh pengguna
import androidx.compose.ui.test.runComposeUiTest // Mengimpor runner pengujian UI Compose Multiplatform
import com.laporkampus.data.SumberUji // Mengimpor sumber data fake SumberUji
import kotlinx.coroutines.Dispatchers // Mengimpor pengatur dispatcher coroutine
import kotlinx.coroutines.ExperimentalCoroutinesApi // Mengimpor anotasi API coroutine eksperimental
import kotlinx.coroutines.test.UnconfinedTestDispatcher // Mengimpor dispatcher test agar recomposition dan viewModelScope langsung berjalan
import kotlinx.coroutines.test.resetMain // Mengimpor pemulih Main dispatcher setelah test selesai
import kotlinx.coroutines.test.setMain // Mengimpor pengganti Main dispatcher selama pengujian JVM
import kotlin.test.AfterTest // Mengimpor anotasi pembersihan pasca-test
import kotlin.test.BeforeTest // Mengimpor anotasi persiapan pra-test
import kotlin.test.Test // Mengimpor anotasi fungsi test

// Kelas UI test untuk memverifikasi perilaku interaktif FormLaporanScreen
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class FormLaporanUiTest {

    @BeforeTest
    fun mulai() {
        // Mengganti Dispatchers.Main agar viewModelScope di blok init FormLaporanViewModel tidak crash di JVM
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun selesai() {
        // Mengembalikan Dispatchers.Main ke kondisi semula setelah pengujian selesai
        Dispatchers.resetMain()
    }

    @Test
    fun kirimAktifSetelahFormDiisi() = runComposeUiTest {
        // Arrange: merender FormLaporanScreen dengan ViewModel yang memakai SumberUji tanpa jaringan
        setContent {
            FormLaporanScreen(
                selesai = {}, // Callback kosong karena fokus pengujian hanya pada status tombol Kirim
                vm = FormLaporanViewModel(SumberUji()) // Menyuntikkan ViewModel berisi sumber data tiruan
            )
        }

        // Assert awal: memastikan tombol Kirim Laporan nonaktif saat kolom judul dan lokasi masih kosong
        onNodeWithText("Kirim Laporan").assertIsNotEnabled()

        // Act: mensimulasikan pengguna mengetik pada kolom Judul Laporan dan kolom Lokasi
        onNodeWithText("Judul Laporan").performTextInput("AC mati")
        onNodeWithText("Lokasi").performTextInput("GKU 1 R201")

        // Assert akhir: memastikan tombol Kirim Laporan berubah menjadi aktif setelah kedua kolom terisi
        onNodeWithText("Kirim Laporan").assertIsEnabled()
    }
}