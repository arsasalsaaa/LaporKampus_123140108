package com.laporkampus.di // Deklarasi package modul Dependency Injection Koin

import com.laporkampus.ai.AsistenAi // Mengimpor kontrak interface AsistenAi
import com.laporkampus.ai.AsistenGemini // Mengimpor implementasi AsistenGemini
import com.laporkampus.data.LaporanApi // Mengimpor API client Ktor untuk komunikasi jaringan
import com.laporkampus.data.Sumber // Mengimpor kontrak interface sumber data generik
import com.laporkampus.data.SumberLaporanJaringan // Mengimpor implementasi Sumber<Laporan> berbasis jaringan
import com.laporkampus.data.buatClient // Mengimpor fungsi pembuat HttpClient Ktor
import com.laporkampus.db.DrafQueries // Mengimpor query SQLDelight untuk fitur auto-save draf
import com.laporkampus.model.Laporan // Mengimpor model domain Laporan
import com.laporkampus.ui.AsistenViewModel // Mengimpor ViewModel fitur Asisten AI
import com.laporkampus.ui.FormLaporanViewModel // Mengimpor ViewModel fitur Form Laporan
import org.koin.core.module.dsl.viewModel // Mengimpor DSL pendaftaran ViewModel pada Koin
import org.koin.dsl.module // Mengimpor fungsi pembangun modul Koin
import com.laporkampus.ui.DetailViewModel

// Modul Koin untuk lapisan data dan layanan eksternal (dibuat satu kali sebagai singleton)
val dataModule = module {
    single<Sumber<Laporan>> { SumberLaporanJaringan(LaporanApi(buatClient())) } // Mendaftarkan SumberLaporanJaringan sebagai satu instance Sumber<Laporan>
    single<AsistenAi> { AsistenGemini() } // Mendaftarkan AsistenGemini sebagai satu instance AsistenAi
}

// Modul Koin untuk lapisan antarmuka (ViewModel disuntikkan otomatis melalui Koin)

val uiModule = module {
    viewModel { (drafQueries: DrafQueries?) ->
        FormLaporanViewModel(sumber = get(), drafQueries = drafQueries)
    }
    viewModel { AsistenViewModel(get()) }
    viewModel { (id: Int) -> DetailViewModel(id) } // <-- TAMBAHKAN BARIS INI
}