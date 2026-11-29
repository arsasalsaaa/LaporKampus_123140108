package com.laporkampus.data

import com.laporkampus.model.Laporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

// Implementasi Sumber menggunakan Ktor REST API murni dari jaringan
class SumberLaporanJaringan(private val api: LaporanApi) : Sumber<Laporan> {

    override suspend fun semua(): List<Laporan> {
        // Panggilan Ktor API murni. Jika offline / Mode Pesawat, Ktor PASTI melempar Exception!
        return api.semua().take(5).map { it.keLaporan() }
    }

    override suspend fun ambil(id: Int): Laporan {
        return api.ambil(id).keLaporan()
    }

    override fun pantau(id: Int): Flow<Laporan> = flow { 
        emit(ambil(id)) 
    }

    override suspend fun kirim(baru: Laporan): Laporan {
        return api.kirim(LaporanBaruDto(baru.judul, baru.lokasi)).keLaporan()
    }
}
