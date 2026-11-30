package com.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement // Mengimpor pengaturan jarak antar elemen layout
import androidx.compose.foundation.layout.Column // Mengimpor wadah susunan vertikal
import androidx.compose.foundation.layout.Row // Mengimpor wadah susunan horizontal
import androidx.compose.foundation.layout.Spacer // Mengimpor komponen pengisi jarak kosong
import androidx.compose.foundation.layout.fillMaxSize // Mengimpor modifier ukuran penuh layar
import androidx.compose.foundation.layout.fillMaxWidth // Mengimpor modifier lebar penuh
import androidx.compose.foundation.layout.height // Mengimpor modifier tinggi tetap
import androidx.compose.foundation.layout.padding // Mengimpor modifier jarak tepi (padding)
import androidx.compose.foundation.rememberScrollState // Mengimpor state pengguliran layar
import androidx.compose.foundation.verticalScroll // Mengimpor modifier agar layar dapat digulir vertikal
import androidx.compose.material3.Button // Mengimpor tombol utama Material 3
import androidx.compose.material3.Card // Mengimpor komponen kartu Material 3
import androidx.compose.material3.CardDefaults // Mengimpor konfigurasi warna kartu Material 3
import androidx.compose.material3.CircularProgressIndicator // Mengimpor indikator loading berputar
import androidx.compose.material3.MaterialTheme // Mengimpor tema dan tipografi Material 3
import androidx.compose.material3.OutlinedButton // Mengimpor tombol bergaris tepi Material 3
import androidx.compose.material3.OutlinedTextField // Mengimpor kolom input teks bergaris tepi
import androidx.compose.material3.Text // Mengimpor komponen teks
import androidx.compose.material3.TextButton // Mengimpor tombol teks sederhana
import androidx.compose.runtime.Composable // Mengimpor anotasi fungsi UI Compose
import androidx.compose.runtime.collectAsState // Mengimpor konversi StateFlow menjadi Compose State
import androidx.compose.runtime.getValue // Mengimpor delegasi properti by
import androidx.compose.ui.Alignment // Mengimpor pengaturan perataan elemen
import androidx.compose.ui.Modifier // Mengimpor modifier dekorasi elemen Compose
import androidx.compose.ui.text.font.FontWeight // Mengimpor ketebalan huruf
import androidx.compose.ui.unit.dp // Mengimpor satuan ukuran density-independent pixels
import com.laporkampus.ai.SaranLaporan // Mengimpor model data SaranLaporan

// Komponen KartuSaran untuk menampilkan hasil perapian laporan dari Asisten AI secara terstruktur
@Composable
fun KartuSaran(
    saran: SaranLaporan, // Data saran terstruktur yang akan ditampilkan di dalam kartu
    modifier: Modifier = Modifier // Modifier opsional dari pemanggil
) {
    Card(
        modifier = modifier.fillMaxWidth(), // Membuat kartu melebar penuh mengikuti layar
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer // Warna latar kartu saran yang kontras lembut
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp), // Memberi jarak isi kartu sebesar 16dp
            verticalArrangement = Arrangement.spacedBy(8.dp) // Memberi jarak vertikal 8dp antar baris info
        ) {
            Text(
                text = "Saran Laporan AI", // Label header kecil pada kartu
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = saran.judulRapi, // Menampilkan judul rapi hasil saran AI
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { // Menampilkan kategori dan urgensi sejajar
                Text(
                    text = "Kategori: ${saran.kategori}", // Menampilkan kategori kerusakan
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Urgensi: ${saran.urgensi}", // Menampilkan tingkat urgensi
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = saran.ringkasan, // Menampilkan ringkasan 1 kalimat baku
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Layar utama Asisten Kampus yang menangani keempat keadaan UI (Kosong, Memuat, Berhasil, Gagal)
@Composable
fun LayarAsisten(
    vm: AsistenViewModel, // ViewModel penyedia state dan aksi layar Asisten
    kembali: () -> Unit // Callback untuk kembali ke layar sebelumnya
) {
    val teksInput by vm.teksInput.collectAsState() // Mengamati teks deskripsi yang diketik pengguna
    val keadaan by vm.keadaan.collectAsState() // Mengamati perubahan 4 keadaan layar Asisten

    Column(
        modifier = Modifier
            .fillMaxSize() // Mengisi seluruh area layar
            .verticalScroll(rememberScrollState()) // Memungkinkan layar digulir jika konten panjang
            .padding(16.dp), // Memberi jarak tepi 16dp
        verticalArrangement = Arrangement.spacedBy(12.dp) // Jarak antar elemen vertikal 12dp
    ) {
        TextButton(onClick = kembali) { // Tombol navigasi kembali
            Text("← Kembali")
        }

        Text(
            text = "Asisten Laporan Kampus", // Judul utama halaman Asisten
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = teksInput, // Menampilkan isi teks input saat ini
            onValueChange = vm::ubahInput, // Meneruskan ketikan pengguna ke ViewModel
            modifier = Modifier.fillMaxWidth(), // Kolom input melebar penuh
            label = { Text("Ceritakan kondisi fasilitas yang rusak") }, // Label petunjuk kolom
            minLines = 3 // Tinggi minimal 3 baris agar nyaman mengetik laporan
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { // Baris tombol aksi utama dan reset
            Button(
                onClick = vm::mintaSaran, // Memicu analisis laporan ke AsistenAi
                enabled = keadaan !is KeadaanAsisten.Memuat // Menonaktifkan tombol selama proses loading berlangsung
            ) {
                Text("Minta Saran AI")
            }

            OutlinedButton(onClick = vm::reset) { // Mengembalikan layar ke keadaan Kosong
                Text("Reset")
            }
        }

        Spacer(modifier = Modifier.height(4.dp)) // Jarak pemisah sebelum area hasil keadaan

        // Menampilkan tampilan sesuai salah satu dari 4 keadaan Asisten AI
        when (val state = keadaan) {
            is KeadaanAsisten.Kosong -> { // Keadaan 1: Kosong (belum ada permintaan)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Masukkan keluhan fasilitas kampus di atas, lalu tekan \"Minta Saran AI\" untuk merapikan judul, kategori, dan ringkasan otomatis.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            is KeadaanAsisten.Memuat -> { // Keadaan 2: Memuat (sedang memproses)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator() // Animasi loading berputar
                    Text("Asisten AI sedang menganalisis laporan...") // Keterangan proses
                }
            }

            is KeadaanAsisten.Berhasil -> { // Keadaan 3: Berhasil (menampilkan KartuSaran)
                KartuSaran(saran = state.saran) // Merender KartuSaran berisi data terstruktur
            }

            is KeadaanAsisten.Gagal -> { // Keadaan 4: Gagal (menampilkan pesan galat tanpa crash)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer // Warna latar merah lembut untuk galat
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Gagal Memproses Saran", // Judul peringatan galat
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = state.pesan, // Pesan penyebab kegagalan
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        OutlinedButton(onClick = vm::mintaSaran) { // Tombol coba lagi langsung dari kartu galat
                            Text("Coba Lagi")
                        }
                    }
                }
            }
        }
    }
}