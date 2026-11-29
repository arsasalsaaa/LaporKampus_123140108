package com.laporkampus.data // Mendeklarasikan package network untuk utilitas HTTP

// Fungsi menerjemahkan kode status HTTP menjadi pesan bahasa Indonesia yang mudah dipahami
fun artiStatus(kode: Int): String = when (kode) {
    in 200..299 -> "Berhasil ($kode)" // Kode 2xx menandakan permintaan sukses diproses server
    in 300..399 -> "Dialihkan ke alamat baru ($kode)" // Kode 3xx menandakan redirect / pengalihan URL
    in 400..499 -> "Permintaan ditolak klien ($kode)" // Kode 4xx menandakan kesalahan dari sisi pengguna/request
    in 500..599 -> "Gangguan pada server ($kode)" // Kode 5xx menandakan kesalahan internal di sisi server
    else -> "Kode status tidak dikenal ($kode)" // Menangani kode di luar rentang standar HTTP
}