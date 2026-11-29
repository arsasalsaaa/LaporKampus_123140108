package com.laporkampus.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan

// Interface Sumber sebagai kontrak penyedia data di Modul 6
interface Sumber<T> {
    suspend fun semua(): List<T>
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T>
    suspend fun kirim(baru: T): T
}

fun contohLaporan(id: Int) = Laporan(id, "Proyektor mati", "GKU 1 R201", null, StatusLaporan.Baru)

class SumberLaporanPalsu : Sumber<Laporan> {
    override suspend fun semua(): List<Laporan> {
        delay(1000)
        return listOf(
            contohLaporan(1),
            contohLaporan(2).copy(status = StatusLaporan.Diproses("Pak Joko"))
        )
    }

    override suspend fun ambil(id: Int): Laporan {
        delay(1000)
        return contohLaporan(id)
    }

    override fun pantau(id: Int): Flow<Laporan> = flow {
        val awal = contohLaporan(id)
        emit(awal)
        delay(1500)
        emit(awal.copy(status = StatusLaporan.Diproses("Pak Joko")))
        delay(2000)
        emit(awal.copy(status = StatusLaporan.Selesai("Lampu proyektor diganti")))
    }

    override suspend fun kirim(baru: Laporan): Laporan {
        delay(800)
        return baru.copy(id = 99)
    }
}
