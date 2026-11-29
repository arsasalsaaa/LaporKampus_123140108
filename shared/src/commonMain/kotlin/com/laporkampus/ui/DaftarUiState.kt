package com.laporkampus.ui

import com.laporkampus.model.Laporan

// Sealed interface penampung 4 keadaan UI Layar Daftar
sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Ada(val daftar: List<Laporan>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
    data object Kosong : DaftarUiState // Keadaan keempat: Data Kosong
}