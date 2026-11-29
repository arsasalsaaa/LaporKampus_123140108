package com.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laporkampus.data.PenyimpananLaporan // Mengimpor PenyimpananLaporan agar daftar di Beranda ikut ter-update
import com.laporkampus.data.Sumber
import com.laporkampus.data.pesanUntuk
import com.laporkampus.db.DrafQueries // Mengimpor query tabel Draf hasil generate SQLDelight
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers // Mengimpor Dispatchers untuk operasi database di thread IO
import kotlinx.coroutines.IO // Mengimpor Dispatchers.IO Kotlin Multiplatform
import kotlinx.coroutines.Job // Mengimpor Job untuk menunda penyimpanan otomatis (debounce) saat mengetik
import kotlinx.coroutines.delay // Mengimpor delay untuk jeda debounce penyimpanan draf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext // Mengimpor withContext untuk memindahkan eksekusi query ke IO

// Extension function mengubah FormLaporanUiState menjadi objek domain Laporan
fun FormLaporanUiState.keLaporan() = Laporan(0, judul, lokasi, null, StatusLaporan.Baru)

// Kelas ViewModel untuk mengelola logika bisnis, UI State, dan penyimpanan draf otomatis Form Laporan
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan>, // Menerima abstraksi Sumber data lewat constructor injection
    private val drafQueries: DrafQueries? = null // Opsional DrafQueries untuk fitur auto-save draf ke SQLite
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormLaporanUiState()) // State internal mutabel form
    val uiState = _uiState.asStateFlow() // State publik read-only yang diamati FormLaporanScreen

    private var simpanDrafJob: Job? = null // Menyimpan job coroutine auto-save agar bisa dibatalkan saat user masih mengetik

    init {
        // Memuat draf tersimpan dari SQLite saat layar form pertama kali dibuka
        viewModelScope.launch {
            val drafTersimpan = withContext(Dispatchers.IO) {
                drafQueries?.ambilDraf()?.executeAsOneOrNull() // Mengambil baris draf jika ada di SQLite
            }
            if (drafTersimpan != null && (drafTersimpan.judul.isNotBlank() || drafTersimpan.lokasi.isNotBlank())) {
                _uiState.update {
                    it.copy(
                        judul = drafTersimpan.judul, // Mengisi kembali kolom judul dari draf SQLite
                        lokasi = drafTersimpan.lokasi // Mengisi kembali kolom lokasi dari draf SQLite
                    )
                }
            }
        }
    }

    // Fungsi internal untuk menyimpan ketikan form terbaru ke SQLite secara otomatis (dengan jeda 300 ms)
    private fun jadwalkanSimpanDraf() {
        val queries = drafQueries ?: return // Lewati jika drafQueries tidak disuntikkan
        simpanDrafJob?.cancel() // Batalkan jadwal simpan sebelumnya jika pengguna masih mengetik cepat
        simpanDrafJob = viewModelScope.launch(Dispatchers.IO) {
            delay(300) // Tunggu 300 ms setelah ketikan berhenti sebelum menulis ke database
            val stateSaatIni = _uiState.value // Ambil teks judul & lokasi terkini
            queries.simpanDraf(
                judul = stateSaatIni.judul, // Simpan teks judul ke tabel Draf
                lokasi = stateSaatIni.lokasi // Simpan teks lokasi ke tabel Draf
            )
        }
    }

    // Memperbarui teks judul pada state (maksimal 40 karakter) lalu memicu auto-save draf
    fun ubahJudul(teks: String) {
        _uiState.update { it.copy(judul = teks.take(40)) }
        jadwalkanSimpanDraf() // Simpan perubahan judul ke SQLite secara otomatis
    }

    // Memperbarui teks lokasi pada state lalu memicu auto-save draf
    fun ubahLokasi(teks: String) {
        _uiState.update { it.copy(lokasi = teks) }
        jadwalkanSimpanDraf() // Simpan perubahan lokasi ke SQLite secara otomatis
    }

    // Memproses pengiriman data laporan ke sumber data dan menghapus draf jika berhasil
    fun kirimLaporan() {
        val s = _uiState.value // Mengambil snapshot nilai state saat ini
        if (!s.bisaKirim) return // Menghentikan proses jika validasi bisaKirim bernilai false

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true) } // Mengaktifkan indikator loading
            _uiState.value = try {
                sumber.kirim(s.keLaporan()) // Mengirim laporan ke server API
                PenyimpananLaporan.tambah(s.judul, s.lokasi) // Menambahkan laporan baru ke daftar Beranda
                simpanDrafJob?.cancel() // Hentikan proses auto-save yang tertunda
                withContext(Dispatchers.IO) {
                    drafQueries?.hapusDraf() // Menghapus draf dari SQLite karena laporan sudah terkirim
                }
                FormLaporanUiState(pesan = "Laporan terkirim") // Reset form & tampilkan pesan sukses
            } catch (e: CancellationException) {
                throw e // Melempar ulang CancellationException
            } catch (e: Exception) {
                s.copy(sedangMengirim = false, pesan = pesanUntuk(e)) // Tampilkan pesan error tanpa menghapus isi form
            }
        }
    }
}