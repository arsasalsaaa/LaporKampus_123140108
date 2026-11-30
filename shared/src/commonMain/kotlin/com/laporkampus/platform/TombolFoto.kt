package com.laporkampus.platform // Package tempat menyimpan komponen lintas platform

import androidx.compose.runtime.Composable // Mengimpor anotasi Composable untuk fungsi UI

// Kontrak fungsi Composable tombol ambil foto bukti yang diimplementasikan per platform
@Composable
expect fun TombolFoto(
    onFotoDiambil: (String) -> Unit // Callback mengirim status/keterangan foto yang berhasil diambil ke UI pemanggil
)