package com.laporkampus.data

import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

val contohLaporanAwal = listOf(
    Laporan(1, "Proyektor Mati & Buram", "GKU 1 R201", null, StatusLaporan.Baru),
    Laporan(2, "AC Bocor dan Menetes", "Lab Komputer 2", null, StatusLaporan.Diproses("Pak Joko")),
    Laporan(3, "Lampu Ruangan Padam", "GKU 2 R103", null, StatusLaporan.Baru),
    Laporan(4, "Pintu Kamar Mandi Rusak", "Gedung Dekanat Lt. 1", null, StatusLaporan.Diproses("Pak Budi")),
    Laporan(5, "Wi-Fi Kampus Tidak Terhubung", "Perpustakaan Lt. 2", null, StatusLaporan.Selesai("Router di-restart"))
)

// Singleton penyimpan daftar laporan bersama
object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(contohLaporanAwal)
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    fun setDaftarAwal(dataBaru: List<Laporan>) {
        if (dataBaru.isNotEmpty()) {
            _daftar.value = dataBaru
        }
    }

    fun tambah(judul: String, lokasi: String) {
        val idBaru = (_daftar.value.maxOfOrNull { it.id } ?: 0) + 1
        val laporanBaru = Laporan(
            id = idBaru,
            judul = judul,
            lokasi = lokasi,
            fotoUrl = null,
            status = StatusLaporan.Baru
        )
        _daftar.update { lama -> listOf(laporanBaru) + lama }
    }

    fun ubahStatus(id: Int, statusBaru: StatusLaporan) {
        _daftar.update { lama ->
            lama.map { laporan ->
                if (laporan.id == id) laporan.copy(status = statusBaru) else laporan
            }
        }
    }
}
