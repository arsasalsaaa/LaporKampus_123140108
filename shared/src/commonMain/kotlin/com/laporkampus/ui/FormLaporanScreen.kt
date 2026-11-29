package com.laporkampus.ui // Deklarasi package untuk komponen UI

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Composable Layar Form Laporan yang terhubung dengan FormLaporanViewModel
@Composable
fun FormLaporanScreen(
    vm: FormLaporanViewModel,
    selesai: () -> Unit = {}
) {
    val state by vm.uiState.collectAsState() // Mengamati perubahan UI State dari ViewModel

    // Side-effect: Layar hanya menutup/kembali jika pesan bernilai "Laporan terkirim"
    LaunchedEffect(state.pesan) {
        if (state.pesan == "Laporan terkirim") {
            selesai() // Mengeksekusi navigasi kembali ke layar sebelumnya
        }
    }

    Column( // Layout utama kolom vertikal
        modifier = Modifier.padding(16.dp), // Memberikan padding 16dp di sekeliling kolom
        verticalArrangement = Arrangement.spacedBy(12.dp) // Memberikan jarak 12dp antar elemen
    ) {
        // Kolom input teks untuk Judul Laporan
        KolomTeks("Judul Laporan", state.judul, vm::ubahJudul)
        
        // Menampilkan pesan galat merah jika judul diisi tapi kurang dari 3 karakter
        if (state.judul.isNotEmpty() && state.judul.trim().length < 3) {
            Text("Judul minimal 3 karakter", color = Color.Red)
        }

        // Kolom input teks untuk Lokasi Laporan
        KolomTeks("Lokasi", state.lokasi, vm::ubahLokasi)

        // Tombol Kirim Laporan
        Button(
            onClick = { vm.kirimLaporan() }, // Memanggil fungsi kirimLaporan pada ViewModel
            enabled = state.bisaKirim        // Tombol aktif mengikuti status validasi bisaKirim
        ) {
            // Teks tombol berubah menjadi "Mengirim..." saat sedang proses kirim
            Text(if (state.sedangMengirim) "Mengirim..." else "Kirim Laporan")
        }

        // Tampilkan pesan error di bawah tombol jika terjadi kesalahan (misal mode pesawat/offline)
        if (state.pesan != null && state.pesan != "Laporan terkirim") {
            Text(state.pesan!!, color = Color.Red)
        }
    }
}
