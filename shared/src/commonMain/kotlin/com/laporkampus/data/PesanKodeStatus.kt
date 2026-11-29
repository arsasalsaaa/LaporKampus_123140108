package com.laporkampus.data

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.serialization.SerializationException

// Fungsi menerjemahkan kode status HTTP menjadi pesan bahasa Indonesia yang mudah dipahami
fun artiStatus(kode: Int): String = when (kode) {
    in 200..299 -> "Berhasil ($kode)" // Kode 2xx menandakan permintaan sukses diproses server
    in 300..399 -> "Dialihkan ke alamat baru ($kode)" // Kode 3xx menandakan redirect / pengalihan URL
    in 400..499 -> "Permintaan ditolak klien ($kode)" // Kode 4xx menandakan kesalahan dari sisi pengguna/request
    in 500..599 -> "Gangguan pada server ($kode)" // Kode 5xx menandakan kesalahan internal di sisi server
    else -> "Kode status tidak dikenal ($kode)" // Menangani kode di luar rentang standar HTTP
}

// Fungsi menerjemahkan Throwable/Exception menjadi pesan kesalahan yang ramah bagi pengguna
fun pesanUntuk(e: Throwable): String = when (e) {
    is HttpRequestTimeoutException -> "Server terlalu lama menjawab. Coba lagi."
    is ClientRequestException -> {
        val kode = e.response.status.value
        if (kode == 404) "Laporan tidak ditemukan."
        else if (kode in 300..399) "Alamat API telah dipindahkan ($kode Redirection)."
        else "Permintaan ditolak server ($kode Client Error)."
    }
    is ServerResponseException -> "Server sedang bermasalah (${e.response.status.value}). Coba lagi nanti."
    is SerializationException -> "Format JSON dari server tidak sesuai DTO."
    else -> "Gagal terhubung ke internet. Periksa koneksi Anda."
}
