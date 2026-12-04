package com.laporkampus.platform // Wajib sama persis dengan package di TombolFoto.kt

import androidx.compose.material3.OutlinedButton // Mengimpor tombol bergaris tepi Material 3
import androidx.compose.material3.Text // Mengimpor komponen teks Compose
import androidx.compose.runtime.Composable // Mengimpor anotasi Composable

@Composable // Wajib ada karena expect fun TombolFoto juga memakai @Composable
actual fun TombolFoto(
    onFotoDiambil: (String) -> Unit // Nama dan tipe parameter wajib sama persis
) {
    OutlinedButton(
        onClick = { onFotoDiambil("Foto simulasi dari Desktop") } // Mengirim keterangan foto simulasi
    ) {
        Text("Pilih Foto Bukti (Desktop)") // Label tombol di versi Desktop
    }
}