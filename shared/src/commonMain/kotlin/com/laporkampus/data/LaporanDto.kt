package com.laporkampus.data

import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// DTO (Data Transfer Object) untuk membaca JSON dari REST API dengan mapping & default fallback
@Serializable
data class LaporanDto(
    val id: Int = 1,
    @SerialName("title") val judul: String = "Laporan Fasilitas Kampus", // Pemetaan field 'title' dari JSONPlaceholder
    @SerialName("body") val lokasi: String = "Gedung Kuliah Umum R201",    // Pemetaan field 'body' dari JSONPlaceholder
    val status: String = "Baru",
    val petugas: String? = null,
    val catatan: String? = null
)

// DTO untuk mengirim data laporan baru ke REST API
@Serializable
data class LaporanBaruDto(
    val judul: String,
    val lokasi: String
)

// Extension function memetakan DTO dari server menjadi Model Domain Laporan milik aplikasi
fun LaporanDto.keLaporan(): Laporan = Laporan(
    id = id,
    judul = judul.take(40), // Mengambil 40 karakter pertama untuk judul
    lokasi = if (lokasi.length > 30) "GKU 1 Kampus Utama" else lokasi, // Menyesuaikan nama lokasi
    fotoUrl = null,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
        else -> StatusLaporan.Baru
    }
)
