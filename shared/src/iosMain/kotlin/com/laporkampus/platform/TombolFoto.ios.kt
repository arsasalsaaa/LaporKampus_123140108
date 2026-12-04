package com.laporkampus.platform // Deklarasi package platform pada source set iosMain

import androidx.compose.material3.OutlinedButton // Mengimpor tombol bergaris tepi Material 3
import androidx.compose.material3.Text // Mengimpor komponen teks Compose
import androidx.compose.runtime.Composable // Mengimpor anotasi Composable

@Composable // Wajib memakai @Composable agar cocok dengan deklarasi expect
actual fun TombolFoto(
    onFotoDiambil: (String) -> Unit // Callback keterangan foto simulasi untuk iOS
) {
    OutlinedButton(
        onClick = { onFotoDiambil("Foto simulasi dari iOS") } // Mengirim teks simulasi saat tombol ditekan
    ) {
        Text("Pilih Foto Bukti (iOS)") // Label tombol pada antarmuka iOS
    }
}