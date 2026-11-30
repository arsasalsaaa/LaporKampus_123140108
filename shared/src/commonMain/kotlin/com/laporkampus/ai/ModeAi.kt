package com.laporkampus.ai // Package khusus untuk komponen kecerdasan buatan (AI) pada LaporKampus

import kotlinx.serialization.SerialName // Mengimpor anotasi pemetaan nama field JSON ke properti Kotlin
import kotlinx.serialization.Serializable // Mengimpor anotasi agar kelas dapat diserialisasi/deserialisasi oleh kotlinx.serialization

// 1. Kelas Skema untuk mendefinisikan struktur JSON Schema (responseSchema) yang dikirim ke Gemini API
@Serializable
data class Skema(
    val type: String, // Tipe data JSON Schema, misalnya "OBJECT", "STRING", "ARRAY"
    val description: String? = null, // Penjelasan opsional mengenai fungsi field bagi model AI
    @SerialName("enum")
    val pilihan: List<String>? = null, // Daftar nilai tetap yang diperbolehkan jika field bertipe enum
    val properties: Map<String, Skema>? = null, // Peta nama properti dan sub-skema jika type bernilai "OBJECT"
    val required: List<String>? = null // Daftar nama properti yang wajib selalu ada di dalam keluaran JSON
)

// 2. Konstanta SKEMA_SARAN yang mengunci bentuk keluaran saran laporan agar 100% sesuai SaranLaporan
val SKEMA_SARAN: Skema = Skema(
    type = "OBJECT", // Keluaran utama dari Gemini wajib berupa satu objek JSON
    description = "Hasil analisis dan saran perapian laporan fasilitas kampus", // Deskripsi objek keluaran
    properties = mapOf(
        "judulRapi" to Skema(
            type = "STRING", // Field judulRapi bertipe teks
            description = "Judul laporan yang sudah dirapikan maksimal 6 kata dalam bahasa Indonesia baku" // Aturan isi field
        ),
        "kategori" to Skema(
            type = "STRING", // Field kategori bertipe teks
            description = "Kategori kerusakan fasilitas kampus", // Deskripsi field kategori
            pilihan = listOf( // Mengunci pilihan kategori agar tidak keluar dari daftar resmi aplikasi
                "LISTRIK",
                "AIR_SANITASI",
                "AC_VENTILASI",
                "KEBERSIHAN",
                "PERABOT_BANGUNAN",
                "LAINNYA"
            )
        ),
        "urgensi" to Skema(
            type = "STRING", // Field urgensi bertipe teks
            description = "Tingkat urgensi penanganan laporan", // Deskripsi field urgensi
            pilihan = listOf("RENDAH", "SEDANG", "TINGGI") // Mengunci 3 pilihan tingkat urgensi
        ),
        "ringkasan" to Skema(
            type = "STRING", // Field ringkasan bertipe teks
            description = "Ringkasan laporan dalam 1 kalimat bahasa Indonesia baku tanpa tambahan fakta baru" // Aturan ringkasan
        )
    ),
    required = listOf("judulRapi", "kategori", "urgensi", "ringkasan") // Mewajibkan keempat field selalu muncul
)

// 3. Data class SaranLaporan sebagai model domain aplikasi hasil parsing JSON dari Gemini
@Serializable
data class SaranLaporan(
    val judulRapi: String, // Judul laporan rapi hasil saran AI
    val kategori: String, // Kategori kerusakan hasil klasifikasi AI
    val urgensi: String, // Tingkat urgensi penanganan hasil analisis AI
    val ringkasan: String // Ringkasan singkat laporan hasil perapian AI
)

// 4. Kumpulan DTO (Data Transfer Object) untuk format Request & Response resmi REST API Gemini
object GeminiDto {
    const val NAMA_MODEL = "gemini-2.5-flash" // Nama model resmi Gemini dari dokumentasi ai.google.dev yang mendukung Structured Outputs

    // Payload utama permintaan HTTP POST ke endpoint generateContent Gemini
    @Serializable
    data class PermintaanGemini(
        val contents: List<Konten>, // Daftar isi pesan/prompt yang dikirim ke model
        val generationConfig: KonfigurasiGenerasi // Pengaturan format keluaran JSON dan skema respons
    )

    // Pembungkus satu blok konten percakapan (user/model)
    @Serializable
    data class Konten(
        val role: String = "user", // Peran pengirim pesan, default "user"
        val parts: List<BagianTeks> // Daftar potongan teks di dalam satu pesan
    )

    // Potongan teks tunggal di dalam Konten
    @Serializable
    data class BagianTeks(
        val text: String // Isi teks prompt atau teks balasan JSON dari Gemini
    )

    // Konfigurasi generasi keluaran terstruktur (Structured Outputs) pada Gemini API
    @Serializable
    data class KonfigurasiGenerasi(
        val responseMimeType: String = "application/json", // Memaksa API mengembalikan respons bertipe JSON murni
        val responseSchema: Skema = SKEMA_SARAN, // Skema JSON yang wajib dipatuhi oleh respons model
        val temperature: Double = 0.2 // Suhu rendah agar keluaran lebih konsisten dan deterministik
    )

    // Struktur utama balasan HTTP JSON dari server Gemini API
    @Serializable
    data class ResponsGemini(
        val candidates: List<KandidatRespons> = emptyList() // Daftar kandidat jawaban yang dihasilkan oleh model
    )

    // Satu kandidat jawaban di dalam ResponsGemini
    @Serializable
    data class KandidatRespons(
        val content: Konten? = null // Konten jawaban yang berisi parts[0].text berupa string JSON SaranLaporan
    )
}