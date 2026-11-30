package com.laporkampus.platform // Package yang harus sama persis dengan deklarasi expect di commonMain

import android.Manifest // Mengimpor konstanta daftar izin sistem Android (Manifest.permission.CAMERA)
import android.content.pm.PackageManager // Mengimpor konstanta status hasil pengecekan izin
import androidx.activity.compose.rememberLauncherForActivityResult // Mengimpor launcher hasil Activity untuk Compose
import androidx.activity.result.contract.ActivityResultContracts // Mengimpor kontrak izin runtime & kamera TakePicturePreview
import androidx.compose.foundation.layout.Column // Mengimpor layout vertikal Column
import androidx.compose.foundation.layout.Spacer // Mengimpor komponen jarak kosong
import androidx.compose.foundation.layout.height // Mengimpor modifier tinggi komponen
import androidx.compose.material3.Button // Mengimpor tombol utama Material 3
import androidx.compose.material3.Text // Mengimpor komponen teks Material 3
import androidx.compose.runtime.Composable // Mengimpor anotasi Composable
import androidx.compose.runtime.getValue // Mengimpor delegasi baca state Compose
import androidx.compose.runtime.mutableStateOf // Mengimpor pembuat state reaktif
import androidx.compose.runtime.remember // Mengimpor penyimpan state antar rekomposisi
import androidx.compose.runtime.setValue // Mengimpor delegasi tulis state Compose
import androidx.compose.ui.Modifier // Mengimpor objek Modifier Compose
import androidx.compose.ui.platform.LocalContext // Mengimpor Context Android aktif di dalam Composable
import androidx.compose.ui.unit.dp // Mengimpor satuan ukuran dp
import androidx.core.content.ContextCompat // Mengimpor utilitas pengecekan izin AndroidX

// Implementasi actual TombolFoto khusus platform Android dengan izin runtime kamera
@Composable
actual fun TombolFoto(
    onFotoDiambil: (String) -> Unit // Callback untuk mengirim keterangan foto ke layar form
) {
    val context = LocalContext.current // Mengambil Context Android dari lingkungan Compose saat ini
    var statusPesan by remember { mutableStateOf("Belum ada foto bukti") } // Menyimpan teks status izin atau hasil foto

    // Menyiapkan launcher untuk membuka kamera sistem dan menerima pratinjau gambar (Bitmap)
    val launcherKamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview() // Kontrak kamera bawaan yang mengembalikan Bitmap
    ) { bitmap ->
        if (bitmap != null) { // Mengecek apakah pengguna benar-benar memotret (tidak menekan batal)
            val info = "Foto bukti berhasil diambil (${bitmap.width}x${bitmap.height} px)" // Menyusun info resolusi foto
            statusPesan = info // Memperbarui teks status di bawah tombol
            onFotoDiambil(info) // Mengirimkan keterangan foto ke callback pemanggil
        } else {
            statusPesan = "Pengambilan foto dibatalkan" // Menampilkan pesan jika kamera ditutup tanpa memotret
        }
    }

    // Menyiapkan launcher untuk memunculkan dialog izin CAMERA saat tombol ditekan
    val launcherIzin = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission() // Kontrak permintaan satu izin runtime Android
    ) { diizinkan ->
        if (diizinkan) { // Jika pengguna memilih "Izinkan" pada dialog sistem
            launcherKamera.launch(null) // Langsung membuka kamera perangkat
        } else {
            statusPesan = "Izin kamera ditolak. Aktifkan izin kamera untuk melampirkan foto." // Pesan jika izin ditolak
        }
    }

    Column { // Menyusun tombol kamera dan teks status secara vertikal
        Button(
            onClick = {
                // Mengecek apakah izin CAMERA sudah pernah diberikan sebelumnya
                val sudahDiizinkan = ContextCompat.checkSelfPermission(
                    context, // Context aplikasi Android
                    Manifest.permission.CAMERA // Nama izin kamera yang dicek
                ) == PackageManager.PERMISSION_GRANTED // Bernilai true jika izin sudah aktif

                if (sudahDiizinkan) {
                    launcherKamera.launch(null) // Jika sudah diizinkan, langsung buka kamera tanpa dialog izin lagi
                } else {
                    launcherIzin.launch(Manifest.permission.CAMERA) // Jika belum diizinkan, munculkan dialog izin CAMERA
                }
            }
        ) {
            Text("Ambil Foto Bukti") // Teks label pada tombol kamera
        }

        Spacer(modifier = Modifier.height(4.dp)) // Memberi jarak vertikal 4dp antara tombol dan teks status
        Text(text = statusPesan) // Menampilkan status terkini izin atau hasil pengambilan foto
    }
}