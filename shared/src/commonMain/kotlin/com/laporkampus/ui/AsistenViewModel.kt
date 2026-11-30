package com.laporkampus.ui

import androidx.lifecycle.ViewModel // Mengimpor kelas dasar ViewModel Jetpack/Compose Multiplatform
import androidx.lifecycle.viewModelScope // Mengimpor coroutine scope yang terikat siklus hidup ViewModel
import com.laporkampus.ai.AsistenAi // Mengimpor antarmuka kontrak AsistenAi
import com.laporkampus.ai.AsistenPalsu // Mengimpor implementasi default AsistenPalsu
import com.laporkampus.ai.SaranLaporan // Mengimpor model data SaranLaporan
import kotlinx.coroutines.flow.MutableStateFlow // Mengimpor state flow yang dapat diubah nilainya
import kotlinx.coroutines.flow.StateFlow // Mengimpor state flow baca-saja untuk diamati oleh UI
import kotlinx.coroutines.flow.asStateFlow // Mengimpor fungsi konversi ke StateFlow baca-saja
import kotlinx.coroutines.launch // Mengimpor fungsi peluncur coroutine

// Representasi lengkap empat keadaan (state) pada layar Asisten AI
sealed interface KeadaanAsisten {
    data object Kosong : KeadaanAsisten // Keadaan 1: Awal sebelum pengguna mengirim deskripsi laporan
    data object Memuat : KeadaanAsisten // Keadaan 2: Sedang memproses permintaan analisis ke Asisten AI
    data class Berhasil(val saran: SaranLaporan) : KeadaanAsisten // Keadaan 3: Berhasil menerima SaranLaporan
    data class Gagal(val pesan: String) : KeadaanAsisten // Keadaan 4: Terjadi kegagalan beserta pesan galatnya
}

// ViewModel pengelola state input dan empat keadaan layar Asisten AI
class AsistenViewModel(
    private val asisten: AsistenAi = AsistenPalsu() // Menyuntikkan implementasi AsistenAi (default AsistenPalsu)
) : ViewModel() {

    private val _teksInput = MutableStateFlow("") // Menyimpan teks deskripsi mentah yang diketik pengguna
    val teksInput: StateFlow<String> = _teksInput.asStateFlow() // Mengekspos teks input ke UI secara reaktif

    private val _keadaan = MutableStateFlow<KeadaanAsisten>(KeadaanAsisten.Kosong) // Keadaan awal dimulai dari Kosong
    val keadaan: StateFlow<KeadaanAsisten> = _keadaan.asStateFlow() // Mengekspos keadaan UI ke LayarAsisten

    // Memperbarui teks input setiap kali pengguna mengetik di kolom deskripsi
    fun ubahInput(teksBaru: String) {
        _teksInput.value = teksBaru // Menyimpan perubahan teks terbaru ke state
    }

    // Mengirim deskripsi ke AsistenAi dan mengubah state melalui siklus Memuat -> Berhasil / Gagal
    fun mintaSaran() {
        val deskripsi = _teksInput.value.trim() // Membersihkan spasi di awal/akhir teks
        if (deskripsi.isBlank()) { // Validasi jika pengguna menekan tombol saat kolom masih kosong
            _keadaan.value = KeadaanAsisten.Gagal("Deskripsi laporan tidak boleh kosong.") // Menampilkan keadaan Gagal
            return // Menghentikan proses sebelum memanggil layanan AI
        }

        viewModelScope.launch { // Menjalankan pemanggilan suspend function di coroutine ViewModel
            _keadaan.value = KeadaanAsisten.Memuat // Mengubah layar ke keadaan 2: Memuat (loading)
            val hasil = asisten.analisisLaporan(deskripsi) // Memanggil layanan AsistenAi (palsu/gagal/Gemini)
            hasil.fold( // Memetakan Result menjadi keadaan Berhasil atau Gagal
                onSuccess = { saran ->
                    _keadaan.value = KeadaanAsisten.Berhasil(saran) // Mengubah layar ke keadaan 3: Berhasil
                },
                onFailure = { galat ->
                    _keadaan.value = KeadaanAsisten.Gagal( // Mengubah layar ke keadaan 4: Gagal tanpa crash
                        galat.message ?: "Terjadi kesalahan saat meminta saran AI."
                    )
                }
            )
        }
    }

    // Mengembalikan input dan layar kembali ke keadaan awal (Kosong)
    fun reset() {
        _teksInput.value = "" // Mengosongkan kolom input
        _keadaan.value = KeadaanAsisten.Kosong // Mengembalikan state layar ke keadaan 1: Kosong
    }
}