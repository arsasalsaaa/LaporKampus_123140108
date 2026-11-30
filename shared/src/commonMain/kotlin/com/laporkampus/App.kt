package com.laporkampus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.laporkampus.data.PenyimpananLaporan
import com.laporkampus.db.DriverFactory
import com.laporkampus.nav.RuteAsisten
import com.laporkampus.nav.RuteBeranda
import com.laporkampus.nav.RuteDetail
import com.laporkampus.nav.RuteForm
import com.laporkampus.nav.RuteProfil
import com.laporkampus.ui.DaftarLaporan
import com.laporkampus.ui.DetailViewModel
import com.laporkampus.ui.FormLaporanScreen
import com.laporkampus.ui.LayarDetail
import com.laporkampus.ui.MenuBawahRapi
import com.laporkampus.ui.SapaanPelapor
import com.laporkampus.ui.FormLaporanViewModel
import com.laporkampus.data.LaporanApi // Mengimpor API client Ktor untuk komunikasi jaringan
import com.laporkampus.data.SumberLaporanJaringan // Mengimpor sumber data jaringan yang mengimplementasikan Sumber<Laporan>
import com.laporkampus.data.buatClient // Mengimpor fungsi pembuat HttpClient Ktor
import androidx.compose.runtime.LaunchedEffect // Mengimpor LaunchedEffect untuk menjalankan operasi database saat App dibuka
import androidx.compose.runtime.remember // Mengimpor remember untuk menyimpan instance database agar tidak dibuat berulang kali
import com.laporkampus.db.buatDatabase // Mengimpor fungsi pembantu pembuat instance LaporKampusDatabase
import com.laporkampus.data.SumberLaporanOffline // Mengimpor repositori offline-first SQLDelight
import com.laporkampus.platform.PemberitahuPalsu // Mengimpor kelas PemberitahuPalsu untuk mencatat pesan notifikasi
import com.laporkampus.platform.LayananNotifikasiPalsu // Mengimpor versi palsu layanan notifikasi kelompok
import com.laporkampus.platform.PesanNotifikasi // Mengimpor model data PesanNotifikasi
import com.laporkampus.platform.TombolFoto // Mengimpor komponen TombolFoto lintas platform
import com.laporkampus.ai.PenyusunPrompt // Mengimpor objek PenyusunPrompt untuk menyusun prompt empat bagian
import com.laporkampus.ai.KonfigurasiAi // Mengimpor objek KonfigurasiAi hasil generate dari local.properties
import com.laporkampus.ai.GeminiDto // Mengimpor DTO permintaan dan respons Gemini API
import com.laporkampus.ai.SKEMA_SARAN // Mengimpor konstanta skema JSON terstruktur untuk saran laporan
import com.laporkampus.ai.SaranLaporan // Mengimpor model data SaranLaporan
import kotlinx.serialization.encodeToString // Mengimpor fungsi ekstensi konversi objek ke string JSON
import kotlinx.serialization.json.Json // Mengimpor parser JSON kotlinx.serialization
import com.laporkampus.ai.AsistenPalsu // Mengimpor implementasi AsistenPalsu untuk pengujian awal layar Asisten
import com.laporkampus.ui.AsistenViewModel // Mengimpor ViewModel pengelola 4 keadaan layar Asisten
import com.laporkampus.ui.LayarAsisten // Mengimpor layar Asisten lengkap dengan KartuSaran
import com.laporkampus.ai.AsistenGemini // Mengimpor implementasi AsistenGemini yang terhubung ke REST API Gemini

@Composable
fun App(
    driverFactory: DriverFactory? = null // Parameter penyedia driver SQLite sesuai platform
) = MaterialTheme {
    val nav = rememberNavController() // Pengendali navigasi antar layar
    // Mengecek apakah kunci API Gemini dari local.properties sudah berhasil dimuat tanpa mencetak isi kuncinya ke log
    LaunchedEffect(Unit) {
        val statusKunci = if (KonfigurasiAi.GEMINI_API_KEY.isNotBlank()) "TERMUAT (${KonfigurasiAi.GEMINI_API_KEY.length} karakter)" else "KOSONG"
        println("KonfigurasiAi -> Status GEMINI_API_KEY: $statusKunci") // Mencetak status pemuatan kunci ke Logcat
    }
    val contohPermintaan = GeminiDto.PermintaanGemini(
        contents = listOf(
            GeminiDto.Konten(
                parts = listOf(GeminiDto.BagianTeks("AC ruang E201 bocor")) // Contoh teks input
            )
        ),
        generationConfig = GeminiDto.KonfigurasiGenerasi(responseSchema = SKEMA_SARAN) // Menyematkan skema terstruktur
    )
    val jsonPermintaan = Json.encodeToString(contohPermintaan) // Mengubah objek request menjadi string JSON
    println("ModelAi -> JSON Request valid (${jsonPermintaan.length} karakter)") // Mencetak bukti keberhasilan ke Logcat
    println("ModelAi -> Model aktif: ${GeminiDto.NAMA_MODEL}, JSON Request valid (${jsonPermintaan.length} karakter)") // Memverifikasi nama model dan JSON request di Logcat
    val pemberitahu = remember { PemberitahuPalsu() } // Membuat satu instance PemberitahuPalsu selama aplikasi aktif
    val layananNotifikasi = remember { LayananNotifikasiPalsu() } // Instance LayananNotifikasiPalsu untuk fitur kelompok
    // Membangun instance database SQLDelight sekali selama App aktif
    val database = remember(driverFactory) {
        driverFactory?.let { buatDatabase(it) } // Membuat LaporKampusDatabase dari DriverFactory
    }

    // Membangun repositori offline-first dari instance database yang sama
    val sumberOffline = remember(database) {
        database?.let {
            SumberLaporanOffline(
                db = it, // Menggunakan instance LaporKampusDatabase
                jaringan = SumberLaporanJaringan(LaporanApi(buatClient())) // Menyambungkan API jaringan
            )
        }
    }

    // Mengamati tabel SQLite lokal secara real-time & menyegarkan dari server saat aplikasi dibuka
    LaunchedEffect(sumberOffline) {
        val repo = sumberOffline ?: return@LaunchedEffect // Keluar jika driverFactory belum tersedia

        // Menyegarkan cache lokal dari jaringan (jika offline/error jaringan, catch mencegah crash)
        try {
            repo.segarkan()
        } catch (e: Exception) {
            println("Mode offline aktif, menampilkan cache lokal: ${e.message}")
        }

        // Memantau aliran data SQLite lokal dan meneruskannya ke state layar Beranda
        repo.pantauSemua().collect { daftarDariSqlite ->
            if (daftarDariSqlite.isNotEmpty()) {
                PenyimpananLaporan.setDaftarAwal(daftarDariSqlite) // Memperbarui daftar Beranda dari SQLite lokal
            }
        }
    }

    Scaffold(
        bottomBar = { MenuBawahRapi(nav) } // Menu navigasi bawah
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = RuteBeranda,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Rute 1: Beranda (Daftar Laporan Kampus Real-Time dari PenyimpananLaporan)
            composable<RuteBeranda> {
                val daftarLaporan by PenyimpananLaporan.daftar.collectAsState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SapaanPelapor(nama = "Arsa Salsabila")

                    Button(
                        onClick = { nav.navigate(RuteForm) },
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text("Tambah Laporan Baru")
                    }

                    // Tampilkan daftar laporan kampus (Otomatis ter-update saat laporan baru ditambah)
                    DaftarLaporan(
                        semua = daftarLaporan,
                        onPilih = { laporan ->
                            nav.navigate(RuteDetail(laporan.id))
                        }
                    )
                }
            }

            // Rute 2: Asisten AI (Mengganti satu baris dari AsistenPalsu() menjadi AsistenGemini())
            composable<RuteAsisten> {
                val vm = viewModel { AsistenViewModel(asisten = AsistenGemini()) } // Satu baris yang diganti dari AsistenPalsu() ke AsistenGemini()
                LayarAsisten(
                    vm = vm, // Meneruskan ViewModel ke layar Asisten
                    kembali = { nav.popBackStack() } // Aksi tombol kembali ke layar sebelumnya
                )
            }

            // Rute 3: Profil
            composable<RuteProfil> {
                Column(modifier = Modifier.padding(16.dp)) { // Wadah kolom utama layar Profil
                    TextButton(onClick = { nav.popBackStack() }) { // Tombol untuk kembali ke layar sebelumnya
                        Text("← Kembali")
                    }
                    Text("Profil Pelapor", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Nama: Arsa Salsabila")
                    Text("NIM: 123140108")
                    Text("Role: Mahasiswa")
                }
            }

            // Rute 4: Detail Laporan (Membaca data laporan dari PenyimpananLaporan)
            composable<RuteDetail> { entry ->
                val rute: RuteDetail = entry.toRoute()
                val vm = viewModel(key = "detail_${rute.id}") { DetailViewModel(rute.id) }
                val state by vm.uiState.collectAsState()

                LayarDetail(
                    state = state,
                    kembali = { nav.popBackStack() },
                    onUbahStatus = vm::ubahStatus
                )
            }

            // Rute 5: Form Tambah Laporan Baru
            composable<RuteForm> {
                val vm = viewModel {
                    FormLaporanViewModel(
                        sumber = SumberLaporanJaringan(LaporanApi(buatClient())), // Sumber jaringan untuk kirim laporan
                        drafQueries = database?.drafQueries // Menyuntikkan DrafQueries untuk auto-save form ke SQLite
                    )
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    TextButton(
                        onClick = { nav.popBackStack() },
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                    ) {
                        Text("← Kembali")
                    }
                    // Menampilkan tombol ambil foto bukti di layar Form Laporan
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        TombolFoto(
                            onFotoDiambil = { infoFoto -> // Menerima keterangan foto saat berhasil dipotret
                                println("TombolFoto -> $infoFoto") // Mencetak info foto ke Logcat
                            }
                        )
                    }
                    FormLaporanScreen(
                        vm = vm,
                        selesai = {
                            val promptTersusun = PenyusunPrompt.susunPrompt( // Menyusun prompt empat bagian dari judul laporan
                                deskripsiMentah = vm.uiState.value.judul // Mengambil teks judul laporan yang diketik pengguna
                            )
                            println("PenyusunPrompt ->\n$promptTersusun") // Mencetak hasil prompt ke Logcat untuk verifikasi

                            pemberitahu.kirim(
                                judul = "Laporan Terkirim",
                                pesan = "Laporan baru berhasil ditambahkan ke daftar"
                            )
                            layananNotifikasi.tampilkan(
                                PesanNotifikasi(
                                    id = layananNotifikasi.riwayatTampil.size + 1,
                                    judul = "Status Laporan Kampus",
                                    isi = "Laporan berhasil dicatat oleh sistem"
                                )
                            )
                            nav.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

//@Composable
//fun App() = MaterialTheme {
//    // Controller sebagai pengemudi navigasi
//    val nav = rememberNavController()
//
//    Scaffold { innerPadding ->
//        // NavHost menggantikan pernyataan when manual sebagai peta alamat rute navigasi 5 rute
//        NavHost(
//            navController = nav,
//            startDestination = RuteBeranda, // Destinasi awal layar
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(innerPadding)
//        ) {
//            // Rute 1: Layar Beranda (Sapaan + Tombol Navigasi + Daftar Laporan)
//            composable<RuteBeranda> {
//                val daftar by PenyimpananLaporan.daftar.collectAsState()
//
//                Column(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(horizontal = 16.dp),
//                    horizontalAlignment = Alignment.CenterHorizontally
//                ) {
//                    SapaanPelapor(nama = "Arsa Salsabila")
//
//                    // Baris tombol navigasi ke RuteForm, RuteAsisten, dan RuteProfil
//                    Row(
//                        modifier = Modifier.padding(vertical = 8.dp),
//                        horizontalArrangement = Arrangement.spacedBy(8.dp)
//                    ) {
//                        Button(onClick = { nav.navigate(RuteForm) }) {
//                            Text("Form Lapor")
//                        }
//                        Button(onClick = { nav.navigate(RuteAsisten) }) {
//                            Text("Asisten AI")
//                        }
//                        Button(onClick = { nav.navigate(RuteProfil) }) {
//                            Text("Profil")
//                        }
//                    }
//
//                    DaftarLaporan(
//                        semua = daftar,
//                        onPilih = { laporan ->
//                            nav.navigate(RuteDetail(laporan.id)) // Navigasi ke RuteDetail membawa ID
//                        }
//                    )
//                }
//            }
//
//            // Rute 2: Layar Detail Laporan
//            composable<RuteDetail> { entry ->
//                val rute: RuteDetail = entry.toRoute() // Mengambil parameter argument ID dari rute
//                val vm = viewModel(key = "detail_${rute.id}") { DetailViewModel(rute.id) }
//                val state by vm.uiState.collectAsState()
//
//                LayarDetail(
//                    state = state,
//                    kembali = { nav.popBackStack() } // Kembali ke layar sebelumnya
//                )
//            }
//
//            // Rute 3: Layar Form Laporan
//            composable<RuteForm> {
//                FormLaporanScreen(
//                    selesai = { nav.popBackStack() } // Pop back stack setelah laporan terkirim
//                )
//            }
//
//            // Rute 4: Layar Asisten AI Gemini
//            composable<RuteAsisten> {
//                Column(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(16.dp),
//                    verticalArrangement = Arrangement.spacedBy(12.dp)
//                ) {
//                    TextButton(onClick = { nav.popBackStack() }) {
//                        Text("← Kembali")
//                    }
//                    Text("Asisten AI Gemini", fontSize = 22.sp, fontWeight = FontWeight.Bold)
//                    Text("Layar Asisten AI untuk membantu pelaporan kampus.")
//                }
//            }
//
//            // Rute 5: Layar Profil Pelapor
//            composable<RuteProfil> {
//                Column(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(16.dp),
//                    verticalArrangement = Arrangement.spacedBy(12.dp)
//                ) {
//                    TextButton(onClick = { nav.popBackStack() }) {
//                        Text("← Kembali")
//                    }
//                    Text("Profil Pelapor", fontSize = 22.sp, fontWeight = FontWeight.Bold)
//                    Text("Nama: Arsa Salsabila")
//                    Text("NIM: 123140108")
//                    Text("Role: Mahasiswa")
//                }
//            }
//        }
//    }
//}

//@Composable
//fun App() = MaterialTheme {
//    var tampil by remember { mutableStateOf(false) }
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .safeDrawingPadding(),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Text("Halo, Arsa Salsabila")
//        Text("NIM: 123140108")
//        Button(onClick = { tampil = !tampil }) {
//            Text("Cek platform")
//        }
//        AnimatedVisibility(tampil) { Text(sapaan()) }
//    }
//}

//@Composable
//fun App() = MaterialTheme { // Pembungkus utama tema aplikasi Material 3
//    Column( // Kolom utama penyusun layar aplikasi
//        modifier = Modifier
//            .fillMaxSize() // Memenuhi seluruh tinggi dan lebar layar
//            .safeDrawingPadding() // Mencegah UI tertutup oleh status bar dan lubang kamera
//            .padding(horizontal = 16.dp), // Memberikan padding kiri-kanan sebesar 16dp
//        horizontalAlignment = Alignment.CenterHorizontally // Meratakan seluruh anak ke tengah horizontal
//    ) {
//        // 1. Menampilkan sapaan pelapor (Soal Bagian 1.1)
//        SapaanPelapor(nama = "Arsa Salsabila")
//
//        // 2. Menampilkan 3 varian tombol aksi (Soal Bagian 1.3)
//        TombolAksi()
//
//        // 3. Menampilkan baris lokasi dengan weight 2f dan 1f (Soal Bagian 2.2)
//        BarisLokasi(
//            lokasi = "Gedung Kuliah Umum (GKU) 1 R201",
//            waktu = "10 menit lalu"
//        )
//        // FormLaporanBiasa()
//        // FormLaporanState() // Form laporan pakai remember & mutableStateOf
//        // Ini real
//        FormLaporan()
//        // 4. Menampilkan daftar laporan panjang menggunakan LazyColumn (Soal Bagian 3.2 & 3.3)
//        DaftarLaporan(
//            semua = contohLaporanList, // Mengirimkan sampel daftar laporan
//            onPilih = { laporan -> // Lambda callback saat kartu laporan diklik
//                println("Laporan terpilih: ${laporan.judul}")
//            }
//        )
//    }
//}

// Versi 1:
// MenuBawah yang memanggil nav.navigate(rute) secara langsung tanpa pengaturan popUpTo maupun launchSingleTop, setiap kali tab di menu bawah ditekan, tujuan baru terus ditumpuk ke bagian atas back
// stack meskipun halaman tersebut sudah pernah dibuka sebelumnya. Akibatnya, saat dilakukan 4 kali perpindahan tab (Asisten - Profil - Beranda - Asisten), dibutuhkan 5 kali menekan tombol Kembali
// sistem untuk membongkar seluruh riwayat tumpukan tab satu per satu hingga akhirnya keluar dari aplikasi.
// Versi 2:
// Setelah mengganti nav.navigate(rute) polos menjadi fungsi ekstensi nav.pindahTab(rute) yang menerapkan popUpTo ke destinasi awal (RuteBeranda), launchSingleTop = true, dan restoreState = true,
// perilaku tumpukan back stack menjadi jauh lebih rapi. Dengan urutan perpindahan tab yang sama persis sebanyak 4 kali (Asisten $\rightarrow$ Profil $\rightarrow$ Beranda $\rightarrow$ Asisten),
// jumlah tekanan tombol Kembali sistem untuk keluar dari aplikasi berkurang dari 5 kali (pada navigate polos) menjadi hanya 2 kali (dari tab Asisten langsung kembali ke Beranda, lalu keluar aplikasi),
// karena setiap perpindahan tab membersihkan tumpukan tab perantara dan mencegah duplikasi layar yang sama di back stack.