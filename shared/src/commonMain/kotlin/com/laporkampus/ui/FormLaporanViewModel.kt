package com.laporkampus.ui // Deklarasi package untuk komponen UI

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laporkampus.data.LaporanApi
import com.laporkampus.data.Sumber
import com.laporkampus.data.SumberLaporanJaringan
import com.laporkampus.data.buatClient
import com.laporkampus.data.pesanUntuk
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.laporkampus.data.PenyimpananLaporan // Mengimpor PenyimpananLaporan agar daftar di Beranda ikut ter-update

// Extension function mengubah FormLaporanUiState menjadi objek domain Laporan
fun FormLaporanUiState.keLaporan() = Laporan(0, judul, lokasi, null, StatusLaporan.Baru)

// Kelas ViewModel untuk mengelola logika bisnis dan UI State dari Form Laporan
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> // Menerima abstraksi Sumber data lewat constructor injection
) : ViewModel() { // Menginduk pada ViewModel

    // State internal mutabel yang hanya bisa diubah di dalam ViewModel
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    // State publik read-only yang diamati oleh FormLaporanScreen
    val uiState = _uiState.asStateFlow()

    // Fungsi untuk memperbarui teks judul pada state (dibatasi maksimal 40 karakter)
    fun ubahJudul(teks: String) =
        _uiState.update { it.copy(judul = teks.take(40)) }

    // Fungsi untuk memperbarui teks lokasi pada state
    fun ubahLokasi(teks: String) =
        _uiState.update { it.copy(lokasi = teks) }

    // Fungsi untuk memproses pengiriman data laporan ke sumber data
    fun kirimLaporan() {
        val s = _uiState.value // Mengambil snapshot nilai state saat ini
        if (!s.bisaKirim) return // Menghentikan proses jika validasi bisaKirim bernilai false

        viewModelScope.launch { // Memulai coroutine dalam scope ViewModel
            _uiState.update { it.copy(sedangMengirim = true) } // Mengubah status sedangMengirim menjadi true (indikator loading)
            _uiState.value = try { // Menangkap hasil eksekusi pengiriman data
                sumber.kirim(s.keLaporan()) // Memanggil fungsi kirim pada sumber data (REST API / Lokal)
                PenyimpananLaporan.tambah(s.judul, s.lokasi) // Menambahkan laporan baru ke daftar Beranda secara real-time
                FormLaporanUiState(pesan = "Laporan terkirim") // Reset state form & beri pesan sukses "Laporan terkirim"
            } catch (e: CancellationException) { // Menangkap pembatalan coroutine
                throw e // Melempar ulang CancellationException agar coroutine tidak menggantung
            } catch (e: Exception) { // Menangkap kesalahan jaringan/server lainnya
                // Jika gagal, isi form TIDAK dikosongkan dan menampilkan pesan kesalahan ramah
                s.copy(sedangMengirim = false, pesan = pesanUntuk(e))
            }
        }
    }
}
