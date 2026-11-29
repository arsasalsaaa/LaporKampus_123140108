package com.laporkampus.data

import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import kotlinx.serialization.Serializable

// DTO (Data Transfer Object) untuk membaca JSON dari REST API
@Serializable
data class LaporanDto(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val status: String,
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
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
        else -> StatusLaporan.Baru
    }
)