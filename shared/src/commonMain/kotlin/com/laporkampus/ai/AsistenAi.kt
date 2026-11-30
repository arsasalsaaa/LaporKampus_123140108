package com.laporkampus.ai

import kotlinx.coroutines.delay // Mengimpor fungsi delay untuk mensimulasikan jeda jaringan pada AsistenPalsu

// Kontrak antarmuka layanan Asisten AI agar implementasi palsu, gagal, dan Gemini asli bisa saling ditukar
interface AsistenAi {
    // Menganalisis deskripsi mentah laporan dan mengembalikan Result berisi SaranLaporan
    suspend fun analisisLaporan(deskripsi: String): Result<SaranLaporan>
}

// Implementasi tiruan (fake) untuk menguji alur UI dan keempat keadaan layar Asisten tanpa memakai kuota API
class AsistenPalsu(
    private val jedaSimulasiMs: Long = 1200L // Lama jeda simulasi loading dalam milidetik (1,2 detik)
) : AsistenAi {

    // Mengembalikan saran laporan tiruan yang realistis setelah jeda singkat
    override suspend fun analisisLaporan(deskripsi: String): Result<SaranLaporan> {
        delay(jedaSimulasiMs) // Menunda eksekusi agar keadaan Memuat (loading) terlihat di layar

        val teksKecil = deskripsi.lowercase() // Mengubah input menjadi huruf kecil untuk pencocokan kata kunci sederhana
        val kategoriTerdeteksi = when { // Menentukan kategori simulasi berdasarkan kata kunci pada input
            "ac" in teksKecil || "panas" in teksKecil -> "AC_VENTILASI" // Jika menyebut AC/panas
            "lampu" in teksKecil || "listrik" in teksKecil -> "LISTRIK" // Jika menyebut lampu/listrik
            "air" in teksKecil || "kran" in teksKecil || "toilet" in teksKecil -> "AIR_SANITASI" // Jika menyebut air/toilet
            else -> "PERABOT_BANGUNAN" // Kategori default simulasi
        }

        // Membungkus objek SaranLaporan ke dalam Result.success sebagai balasan sukses simulasi
        return Result.success(
            SaranLaporan(
                judulRapi = "Perbaikan Fasilitas (${deskripsi.trim().take(24)})", // Merapikan judul maksimal ringkas
                kategori = kategoriTerdeteksi, // Mengisi kategori hasil deteksi simulasi
                urgensi = "SEDANG", // Menetapkan tingkat urgensi simulasi
                ringkasan = "Dilaporkan kerusakan fasilitas kampus berupa ${deskripsi.trim()} yang perlu segera ditindaklanjuti." // Ringkasan baku
            )
        )
    }
}

// Implementasi tiruan yang selalu mengembalikan kegagalan untuk menguji keadaan Gagal tanpa mematikan internet
class AsistenGagal(
    private val pesanError: String = "Koneksi ke layanan Gemini terputus (Simulasi AsistenGagal).", // Pesan galat simulasi
    private val jedaSimulasiMs: Long = 600L // Jeda singkat agar transisi Memuat -> Gagal terlihat
) : AsistenAi {

    // Selalu mengembalikan Result.failure setelah jeda singkat
    override suspend fun analisisLaporan(deskripsi: String): Result<SaranLaporan> {
        delay(jedaSimulasiMs) // Mensimulasikan waktu tunggu jaringan sebelum gagal
        return Result.failure(IllegalStateException(pesanError)) // Mengembalikan kegagalan terkendali tanpa crash
    }
}