package com.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DaftarScreen(
    uiState: DaftarUiState,
    onCobaLagi: () -> Unit,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SapaanPelapor(nama = "Arsa Salsabila")

        when (uiState) {
            // 1. Keadaan Memuat
            is DaftarUiState.Memuat -> {
                CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
            }

            // 2. Keadaan Gagal (Mode Pesawat) -> Hanya tampilkan pesan error & tombol Coba Lagi
            is DaftarUiState.Gagal -> {
                Text(
                    text = uiState.pesan,
                    color = Color.Red,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                Button(onClick = onCobaLagi) {
                    Text("Coba Lagi")
                }
            }

            // 3. Keadaan Kosong
            is DaftarUiState.Kosong -> {
                Text("Belum ada laporan kampus.", modifier = Modifier.padding(top = 16.dp))
                Button(onClick = bukaForm, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Tambah Laporan Baru")
                }
            }

            // 4. Keadaan Ada Data -> Tampilkan tombol Tambah & daftar LazyColumn
            is DaftarUiState.Ada -> {
                Button(
                    onClick = bukaForm,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Text("+ Tambah Laporan Baru")
                }
                DaftarLaporan(
                    semua = uiState.daftar,
                    onPilih = { laporan -> bukaDetail(laporan.id) }
                )
            }
        }
    }
}