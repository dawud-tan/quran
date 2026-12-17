package com.quran.kiblat.salat.ui

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.core.view.doOnPreDraw
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.quran.kiblat.salat.alarm.PenjadwalAdzan
import com.quran.kiblat.salat.izin.Izin
import com.quran.kiblat.salat.izin.PengaturanIzin
import com.quran.kiblat.salat.jadwal.JadwalSalat
import com.quran.kiblat.salat.jadwal.PengaturanAdzan
import com.quran.kiblat.salat.ui.ayat.LayarAyat
import com.quran.kiblat.salat.ui.ayat.LayarDaftar
import com.quran.kiblat.salat.ui.ayat.PosisiBaca
import com.quran.kiblat.salat.ui.ayat.ingatDaftarSurat
import com.quran.kiblat.salat.ui.kompas.LayarKompas
import com.quran.kiblat.salat.ui.kompas.PeringatanKompas
import com.quran.kiblat.salat.ui.wirid.DaftarShalawat
import com.quran.kiblat.salat.ui.wirid.LayarBacaanWirid
import com.quran.kiblat.salat.ui.wirid.LayarTahlilYasin
import com.quran.kiblat.salat.ui.wirid.tujuanShalawat
import com.quran.kiblat.salat.umum.Pref

private const val RUTE_BACA = "ayat/{surat}/{juz}/{posisi}"
private const val RUTE_SALAT = "salat"
private const val RUTE_TAHLIL_YASIN = "tahlil-yasin"
private const val RUTE_SHALAWAT = "shalawat"
private val tujuanArah = mapOf(
    "kiblat" to "Arah Kiblat",
    "terbit" to "Arah Terbit",
    "tenggelam" to "Arah Tenggelam"
)

object TampilanUtama {
    @JvmStatic
    fun pasang(aktivitas: ComponentActivity, awal: Boolean) {
        aktivitas.setContent { TemaQuran { LayarUtama(awal) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LayarUtama(awal: Boolean) {
    val konteks = LocalContext.current
    val warnaToolbar = JendelaQuran.warnaToolbar(
        LocalActivity.current as ComponentActivity,
        MaterialTheme.colorScheme.primary
    )
    val teksToolbar =
        if (warnaToolbar == MaterialTheme.colorScheme.primary) MaterialTheme.colorScheme.onPrimary else Color.Black
    val pref = remember { Pref.dari(konteks) }
    val daftarSurat = ingatDaftarSurat()
    val tujuanAwal = rememberSaveable {
        val argumen = PosisiBaca.argumenAwal(pref)
        "ayat/${argumen.getInt(PosisiBaca.ARG_SURAT)}/${argumen.getInt(PosisiBaca.ARG_JUZ)}/${
            argumen.getInt(
                PosisiBaca.ARG_POSISI
            )
        }"
    }
    // Ukur daftar setelah inset bilah sistem diterapkan agar posisi dekat ujung tidak bergeser.
    val tampilan = LocalView.current
    var ruangSiap by remember { mutableStateOf(false) }
    DisposableEffect(tampilan) {
        val pendengar = tampilan.doOnPreDraw { ruangSiap = true }
        onDispose { pendengar.removeListener() }
    }
    val navigasi = rememberNavController()
    val entri by navigasi.currentBackStackEntryAsState()
    val rute = entri?.destination?.route
    var modeJuz by rememberSaveable {
        mutableStateOf(
            PosisiBaca.argumenAwal(pref).getInt(PosisiBaca.ARG_JUZ) > 0
        )
    }
    val gulirSurat = rememberLazyListState()
    val gulirJuz = rememberLazyListState()
    var menu by remember { mutableStateOf(false) }
    var dialog by rememberSaveable { mutableStateOf("") }
    var pembaruan by remember { mutableIntStateOf(0) }
    val diSalat = rute == RUTE_SALAT || rute in tujuanArah
    val diWirid = rute == RUTE_TAHLIL_YASIN
    val diShalawat = rute == RUTE_SHALAWAT || rute in tujuanShalawat
    val judul = tujuanArah[rute] ?: tujuanShalawat[rute] ?: when (rute) {
        "daftar" -> "Daftar bacaan"
        RUTE_SALAT -> "Salat & Arah"
        RUTE_TAHLIL_YASIN -> "Tahlil & Yasin"
        RUTE_SHALAWAT -> "Shalawat"
        else -> {
            val argumen = entri?.arguments
            val juz = argumen?.getInt("juz") ?: 0
            if (juz > 0) "Juz ke ${angkaArab(juz)}"
            else "Surat " + (daftarSurat?.firstOrNull {
                it.id == (argumen?.getInt("surat") ?: 1)
            }?.nama ?: "Al-Fatihah")
        }
    }

    fun buka(tujuan: String) {
        navigasi.navigate(tujuan) {
            launchSingleTop = true
            popUpTo(RUTE_BACA)
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { pembaruan++ }
    val ingatkanAlarm = remember(pembaruan) {
        !Izin.alarmTepat(konteks) && JadwalSalat.adaAdzanAktif(pref)
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(judul, Modifier.semantics { heading() }) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = warnaToolbar, titleContentColor = teksToolbar,
                    navigationIconContentColor = teksToolbar, actionIconContentColor = teksToolbar
                ),
                navigationIcon = {
                    if (rute != null && rute != RUTE_BACA) {
                        TextButton(
                            onClick = { navigasi.popBackStack() },
                            modifier = Modifier.semantics { contentDescription = "Kembali" }) {
                            Text("‹", color = teksToolbar)
                        }
                    }
                },
                actions = {
                    Box {
                        TextButton(
                            onClick = { menu = true },
                            modifier = Modifier.semantics {
                                contentDescription = "Menu aplikasi"
                            }) { Text("⋮", color = teksToolbar) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Izin Aplikasi") }, onClick = {
                                menu = false
                                dialog = "izin"
                            })
                        }
                    }
                })
        },
        bottomBar = {
            Column {
                if (ingatkanAlarm) {
                    Snackbar(action = {
                        TextButton(onClick = {
                            dialog = "izin"
                        }) { Text("Atur") }
                    }) {
                        Text("Adzan perlu izin alarm.")
                    }
                }
                NavigationBar {
                    val warnaNavigasi = NavigationBarItemDefaults.colors(
                        selectedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                    NavigationBarItem(
                        selected = rute == RUTE_BACA,
                        onClick = {
                            if (rute != RUTE_BACA) navigasi.popBackStack(
                                RUTE_BACA,
                                false
                            )
                        },
                        colors = warnaNavigasi,
                        icon = {},
                        label = {
                            Text(
                                "Baca",
                                Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        })
                    NavigationBarItem(
                        selected = rute == "daftar",
                        onClick = { if (rute != "daftar") buka("daftar") },
                        colors = warnaNavigasi,
                        icon = {},
                        label = {
                            Text(
                                "Daftar",
                                Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        })
                    NavigationBarItem(
                        selected = diSalat,
                        onClick = {
                            if (diSalat) navigasi.popBackStack(RUTE_SALAT, false)
                            else buka(RUTE_SALAT)
                        },
                        colors = warnaNavigasi,
                        icon = {},
                        label = {
                            Text(
                                "Salat & Arah",
                                Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        })
                    NavigationBarItem(
                        selected = diWirid,
                        onClick = { if (!diWirid) buka(RUTE_TAHLIL_YASIN) },
                        colors = warnaNavigasi,
                        icon = {},
                        label = {
                            Text(
                                "Tahlil & Yasin",
                                Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        })
                    NavigationBarItem(
                        selected = diShalawat,
                        onClick = {
                            if (diShalawat) navigasi.popBackStack(RUTE_SHALAWAT, false)
                            else buka(RUTE_SHALAWAT)
                        },
                        colors = warnaNavigasi,
                        icon = {},
                        label = {
                            Text(
                                "Shalawat",
                                Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        })
                }
            }
        }
    ) { ruang ->
        NavHost(
            navigasi, startDestination = tujuanAwal,
            modifier = Modifier
                .padding(ruang)
                .consumeWindowInsets(ruang)
        ) {
            composable(
                RUTE_BACA, arguments = listOf(
                    navArgument("surat") { type = NavType.IntType },
                    navArgument("juz") { type = NavType.IntType },
                    navArgument("posisi") { type = NavType.IntType }
                )) { halaman ->
                val surat = halaman.arguments!!.getInt("surat")
                val juz = halaman.arguments!!.getInt("juz")
                if (ruangSiap && daftarSurat != null) {
                    val nama = daftarSurat.firstOrNull { it.id == surat }?.nama ?: "Al-Fatihah"
                    LayarAyat(surat, juz, halaman.arguments!!.getInt("posisi"), nama)
                }
            }
            composable("daftar") { halaman ->
                val bacaan = remember(halaman) { navigasi.getBackStackEntry(RUTE_BACA).arguments }
                fun pilihBacaan(tujuan: String) {
                    if (navigasi.currentBackStackEntry == halaman) navigasi.navigate(tujuan) {
                        popUpTo(RUTE_BACA) { inclusive = true }
                    }
                }
                LayarDaftar(
                    daftarSurat, modeJuz, { modeJuz = it }, ruangSiap, gulirSurat, gulirJuz,
                    bacaan?.getInt("surat"), bacaan?.getInt("juz")
                ) { surat, juz -> pilihBacaan("ayat/$surat/$juz/0") }
            }
            composable(RUTE_SALAT) { halaman ->
                LazyColumn(Modifier.fillMaxSize()) {
                    tujuanArah.forEach { (tujuan, nama) ->
                        item(tujuan) {
                            ListItem(onClick = {
                                if (navigasi.currentBackStackEntry == halaman) navigasi.navigate(
                                    tujuan
                                ) {
                                    launchSingleTop = true
                                }
                            }) { Text(nama) }
                        }
                    }
                    item { ListItem(onClick = { dialog = "adzan" }) { Text("Pengaturan Adzan") } }
                    item { ListItem(onClick = { dialog = "kompas" }) { Text("Ketepatan Kompas") } }
                }
            }
            composable(RUTE_TAHLIL_YASIN) { LayarTahlilYasin(ruangSiap) }
            composable(RUTE_SHALAWAT) { halaman ->
                DaftarShalawat { tujuan ->
                    if (navigasi.currentBackStackEntry == halaman) navigasi.navigate(tujuan) {
                        launchSingleTop = true
                    }
                }
            }
            tujuanShalawat.keys.forEach { tujuan ->
                composable(tujuan) { if (ruangSiap) LayarBacaanWirid("$tujuan.json") }
            }
            tujuanArah.keys.forEach { tujuan ->
                composable(tujuan) { LayarKompas(tujuan, pembaruan) }
            }
        }
    }
    when (dialog) {
        "adzan" -> PengaturanAdzan { dialog = ""; pembaruan++ }
        "izin" -> PengaturanIzin { dialog = ""; pembaruan++ }
        "kompas" -> DialogPesan("Ketepatan Arah Kiblat", PeringatanKompas.isi(-1, true)) {
            dialog = ""
        }
    }
    IzinAwal(awal) { dialog = "izin" }
}

@Composable
private fun IzinAwal(awal: Boolean, bukaIzin: () -> Unit) {
    val konteks = LocalContext.current
    val izin = remember { Izin.izinAwal(konteks) }
    val alarm = remember { Izin.alarmTepat(konteks) }
    var tampil by rememberSaveable {
        mutableStateOf(awal && Izin.perluTanyaAwal(konteks) && (izin.isNotEmpty() || !alarm))
    }
    val peluncur =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            PenjadwalAdzan.segarkanJadwal(konteks, false)
            if (!Izin.alarmTepat(konteks) || !Izin.layarPenuh(konteks)) bukaIzin()
        }
    LaunchedEffect(Unit) {
        if (awal && !tampil) {
            Izin.tandaiSudahTanya(konteks)
            PenjadwalAdzan.segarkanJadwal(konteks, false)
        }
    }
    if (tampil) {
        val isi = buildString {
            append("Supaya adzan berbunyi tepat waktu dan sesuai tempat Anda, aplikasi ini memerlukan:\n")
            if (Manifest.permission.POST_NOTIFICATIONS in izin)
                append("\n• Notifikasi — menampilkan adzan beserta tombol Matikan.")
            if (Manifest.permission.ACCESS_FINE_LOCATION in izin)
                append("\n• Lokasi saat aplikasi dipakai — menghitung jadwal salat dan arah kiblat. Pilih lokasi tepat: lokasi perkiraan tidak membawa ketinggian. Koordinat disimpan dan dipakai di ponsel ini, termasuk untuk mencari nama desa atau kelurahan di notifikasi adzan.")
            if (!alarm) append("\n• Alarm & pengingat — membunyikan adzan tepat pada waktunya. Izin ini diberikan lewat layar setelan, dari daftar sesudah ini.")
            append("\n\nLokasi di latar belakang tidak diminta. Semua izin bisa dilihat dan diubah kapan saja lewat menu Izin Aplikasi.")
        }
        AlertDialog(
            onDismissRequest = {}, title = { Text("Izin untuk Adzan") },
            text = { TeksDialog(isi) },
            confirmButton = {
                TextButton(onClick = {
                    tampil = false
                    Izin.tandaiSudahTanya(konteks)
                    if (izin.isNotEmpty()) peluncur.launch(izin) else {
                        PenjadwalAdzan.segarkanJadwal(konteks, false)
                        bukaIzin()
                    }
                }) { Text("Lanjut") }
            },
            dismissButton = {
                TextButton(onClick = {
                    tampil = false
                    Izin.tandaiSudahTanya(konteks)
                    PenjadwalAdzan.segarkanJadwal(konteks, false)
                }) { Text("Nanti") }
            })
    }
}