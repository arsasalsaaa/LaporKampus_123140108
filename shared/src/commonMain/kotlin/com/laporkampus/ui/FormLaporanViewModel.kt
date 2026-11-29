package com.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laporkampus.data.PenyimpananLaporan
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

fun FormLaporanUiState.keLaporan() = Laporan(0, judul, lokasi, null, StatusLaporan.Baru)

// ViewModel Form Laporan yang langsung menyimpan laporan baru ke PenyimpananLaporan
class FormLaporanViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState = _uiState.asStateFlow()

    fun ubahJudul(teks: String) =
        _uiState.update { it.copy(judul = teks.take(40)) }

    fun ubahLokasi(teks: String) =
        _uiState.update { it.copy(lokasi = teks) }

    fun kirimLaporan() {
        val s = _uiState.value
        if (!s.bisaKirim) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true) }
            // Simpan laporan baru ke PenyimpananLaporan
            PenyimpananLaporan.tambah(s.judul, s.lokasi)
            _uiState.value = FormLaporanUiState(pesan = "Laporan terkirim")
        }
    }
}
