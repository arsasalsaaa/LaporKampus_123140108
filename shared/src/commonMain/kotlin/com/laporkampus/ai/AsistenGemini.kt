package com.laporkampus.ai

import io.ktor.client.HttpClient // Mengimpor klien HTTP Ktor lintas platform
import io.ktor.client.call.body // Mengimpor fungsi pembacaan isi respons HTTP
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation // Mengimpor plugin konversi JSON otomatis Ktor
import io.ktor.client.request.header // Mengimpor fungsi penambahan header HTTP
import io.ktor.client.request.post // Mengimpor fungsi permintaan HTTP POST
import io.ktor.client.request.setBody // Mengimpor fungsi pengisian body permintaan HTTP
import io.ktor.client.statement.bodyAsText // Mengimpor fungsi pembacaan teks mentah respons saat terjadi galat
import io.ktor.http.ContentType // Mengimpor tipe konten HTTP (application/json)
import io.ktor.http.contentType // Mengimpor fungsi pengaturan header Content-Type
import io.ktor.http.isSuccess // Mengimpor pengecekan status HTTP 2xx
import io.ktor.serialization.kotlinx.json.json // Mengimpor penghubung Ktor dengan kotlinx.serialization
import kotlinx.serialization.json.Json // Mengimpor parser JSON Kotlin

// Implementasi AsistenAi yang terhubung langsung ke REST API Google Gemini dengan Structured Outputs
class AsistenGemini(
    private val apiKey: String = KonfigurasiAi.GEMINI_API_KEY, // Mengambil kunci API dari KonfigurasiAi (local.properties)
    private val client: HttpClient = buatClientGemini() // Menggunakan HttpClient khusus dengan ignoreUnknownKeys = true
) : AsistenAi {

    // Mengirim deskripsi laporan ke Gemini API dan mem-parsing balasan JSON terstruktur menjadi SaranLaporan
    override suspend fun analisisLaporan(deskripsi: String): Result<SaranLaporan> {
        if (apiKey.isBlank()) { // Validasi awal jika GEMINI_API_KEY belum diisi di local.properties
            return Result.failure(IllegalStateException("GEMINI_API_KEY kosong. Isi kunci di local.properties lalu sync Gradle."))
        }

        return try {
            val promptTerstruktur = PenyusunPrompt.susunPrompt(deskripsi) // Menyusun prompt empat bagian v1.0
            val payload = GeminiDto.PermintaanGemini( // Membentuk body JSON permintaan ke Gemini API
                contents = listOf(
                    GeminiDto.Konten(
                        role = "user", // Peran pengirim pesan
                        parts = listOf(GeminiDto.BagianTeks(promptTerstruktur)) // Menyisipkan prompt lengkap
                    )
                ),
                generationConfig = GeminiDto.KonfigurasiGenerasi( // Mengunci format keluaran JSON sesuai SKEMA_SARAN
                    responseMimeType = "application/json",
                    responseSchema = SKEMA_SARAN
                )
            )

            // Alamat endpoint resmi Gemini generateContent sesuai model pada GeminiDto.NAMA_MODEL
            val urlEndpoint = "https://generativelanguage.googleapis.com/v1beta/models/${GeminiDto.NAMA_MODEL}:generateContent"

            val responsHttp = client.post(urlEndpoint) { // Mengirim permintaan POST ke server Google Gemini
                header("x-goog-api-key", apiKey) // Mengirim API key lewat header agar tidak tercetak di log URL
                contentType(ContentType.Application.Json) // Menandai body permintaan berformat JSON
                setBody(payload) // Menyematkan objek PermintaanGemini sebagai body JSON
            }

            if (!responsHttp.status.isSuccess()) { // Mengecek jika server mengembalikan status error (4xx / 5xx)
                val pesanError = responsHttp.bodyAsText() // Membaca detail error dari server Gemini
                return Result.failure(Exception("HTTP ${responsHttp.status.value}: $pesanError"))
            }

            val dataRespons: GeminiDto.ResponsGemini = responsHttp.body() // Mendekode respons JSON utama dari Gemini
            val teksJsonSaran = dataRespons.candidates // Mengambil teks JSON SaranLaporan di dalam kandidat pertama
                .firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?: return Result.failure(Exception("Respons Gemini tidak berisi teks saran."))

            val saranTerstruktur = parserJsonGemini.decodeFromString<SaranLaporan>(teksJsonSaran) // Mengubah JSON menjadi SaranLaporan
            Result.success(saranTerstruktur) // Mengembalikan hasil sukses berisi SaranLaporan asli dari Gemini
        } catch (e: Exception) { // Menangkap galat jaringan, timeout, atau kegagalan parsing JSON
            Result.failure(e) // Membungkus pengecualian ke Result.failure agar UI tidak crash
        }
    }

    companion object {
        // Konfigurasi parser JSON agar mengabaikan field metadata tambahan dari server Gemini (seperti usageMetadata)
        private val parserJsonGemini = Json {
            ignoreUnknownKeys = true // Mencegah error saat server mengirim field ekstra di luar DTO
            encodeDefaults = true // Memastikan nilai default seperti role = "user" ikut dikirim ke JSON
        }

        // Membuat instance HttpClient Ktor yang sudah terpasang plugin ContentNegotiation JSON
        fun buatClientGemini(): HttpClient = HttpClient {
            install(ContentNegotiation) {
                json(parserJsonGemini) // Mendaftarkan parserJsonGemini ke Ktor
            }
        }
    }
}