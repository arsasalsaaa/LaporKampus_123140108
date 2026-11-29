package com.laporkampus.data

import io.ktor.client.HttpClient // Mengimpor kelas utama klien HTTP Ktor
import io.ktor.client.call.body // Mengimpor ekstensi .body() untuk mengubah respons JSON ke DTO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation // Plugin konversi JSON otomatis
import io.ktor.client.request.get // Fungsi untuk mengirim HTTP GET
import io.ktor.client.request.post // Fungsi untuk mengirim HTTP POST
import io.ktor.client.request.setBody // Fungsi untuk mengisi body request POST
import io.ktor.http.ContentType // Tipe konten HTTP (misal application/json)
import io.ktor.http.contentType // Fungsi untuk mengatur header Content-Type
import io.ktor.serialization.kotlinx.json.json // Konfigurasi serialisasi kotlinx.serialization
import kotlinx.serialization.json.Json // Pengaturan parser JSON

// Fungsi pabrik untuk membuat instance HttpClient beserta konfigurasi JSON-nya
fun buatClient(abaikanFieldAsing: Boolean = true): HttpClient = HttpClient {
    install(ContentNegotiation) { // Memasang plugin parsing JSON otomatis pada HttpClient
        json(Json { // Mengonfigurasi parser JSON
            ignoreUnknownKeys = abaikanFieldAsing // Mengabaikan field JSON dari server yang tidak ada di DTO
            isLenient = true // Mengizinkan format JSON yang sedikit fleksibel
        })
    }
}

// Kelas pembungkus operasi REST API untuk entitas Laporan
class LaporanApi(
    private val client: HttpClient = buatClient(), // Menggunakan HttpClient bawaan dari buatClient()
    private val baseUrl: String = "https://jsonplaceholder.typicode.com" // Alamat dasar server API
) {
    // Mengambil seluruh daftar laporan dari server (GET /posts)
    suspend fun semua(): List<LaporanDto> =
        client.get("$baseUrl/posts").body()

    // Mengambil satu laporan berdasarkan ID dari server (GET /posts/{id})
    suspend fun ambil(id: Int): LaporanDto =
        client.get("$baseUrl/posts/$id").body()

    // Mengirim laporan baru ke server (POST /posts)
    suspend fun kirim(baru: LaporanBaruDto): LaporanDto =
        client.post("$baseUrl/posts") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()
}
