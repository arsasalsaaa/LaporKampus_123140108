package com.laporkampus.platform // Package khusus kontrak dan implementasi palsu fitur platform di commonMain

// Interface kontrak pemberitahuan (notifikasi) yang netral terhadap platform
interface Pemberitahu {
    fun kirim(judul: String, pesan: String) // Kontrak fungsi untuk mengirim pesan pemberitahuan
}

// Implementasi palsu (Fake) untuk pengujian UI dan unit test tanpa bergantung pada OS
class PemberitahuPalsu : Pemberitahu {
    val terkirim = mutableListOf<String>() // Menyimpan riwayat seluruh pesan yang dikirim ke dalam list di memori

    override fun kirim(judul: String, pesan: String) { // Mengimplementasikan fungsi kirim dari interface Pemberitahu
        val catatanPesan = "$judul: $pesan" // Menggabungkan judul dan isi pesan menjadi satu string terformat
        terkirim.add(catatanPesan) // Menambahkan string pesan ke dalam mutableListOf<String>()
        println("PemberitahuPalsu -> $catatanPesan (Total tersimpan: ${terkirim.size})") // Mencetak isi list ke konsol/Logcat
    }
}