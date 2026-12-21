package com.quran.kiblat.salat.ui.kompas

import android.Manifest
import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import android.location.Location
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import com.quran.kiblat.salat.R
import com.quran.kiblat.salat.hisab.ArahMatahari
import com.quran.kiblat.salat.hisab.Geodesic
import com.quran.kiblat.salat.hisab.bayanganBerikutnya
import com.quran.kiblat.salat.hisab.teksWeton
import com.quran.kiblat.salat.hisab.waktuHisab
import com.quran.kiblat.salat.izin.Izin
import com.quran.kiblat.salat.jadwal.JadwalSalat
import com.quran.kiblat.salat.lokasi.Alamat
import com.quran.kiblat.salat.lokasi.Lokasi
import com.quran.kiblat.salat.ui.DialogPesan
import com.quran.kiblat.salat.ui.TemaQuran
import com.quran.kiblat.salat.umum.Latar
import com.quran.kiblat.salat.umum.Pref
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

private val bahasaIndonesia = Locale.forLanguageTag("id-ID")
private val bahasaKamariah = Locale.forLanguageTag("id-ID-u-ca-islamic-civil")

internal fun teksKamariah(tanggal: LocalDate): String {
    return SimpleDateFormat("d MMMM yyyy 'H (perkiraan)'", bahasaKamariah).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(tanggal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()))
}

@Composable
fun LayarKompas(jenis: String, pembaruan: Int) {
    val aktivitas = LocalActivity.current as ComponentActivity
    val bahasa = LocalConfiguration.current.locales[0]
    val pref = remember { Pref.dari(aktivitas) }
    val pemilik = LocalLifecycleOwner.current
    val kiblat = jenis == "kiblat"
    var lokasi by remember { mutableStateOf(Lokasi.terakhir(pref)) }
    var utara by remember { mutableFloatStateOf(0f) }
    var medan by remember { mutableFloatStateOf(0f) }
    var peringatan by remember { mutableIntStateOf(-1) }
    var penjelasan by remember { mutableStateOf(false) }
    var spanduk by remember { mutableStateOf(PeringatanKompas.perluSpanduk(pref)) }
    var tanggal by remember { mutableStateOf(LocalDate.now()) }
    var zona by remember { mutableStateOf(ZoneId.systemDefault()) }
    var tanggalPilihan by rememberSaveable { mutableStateOf<Long?>(null) }
    fun perbaruiTanggal() {
        val kini = ZonedDateTime.now()
        tanggal = kini.toLocalDate()
        zona = kini.zone
    }

    var mencariGps by remember { mutableStateOf(false) }
    var pesanGps by remember { mutableStateOf<String?>(null) }
    val pengendali = remember(aktivitas) {
        PengendaliKompas(aktivitas, object : PengendaliKompas.Pendengar {
            override fun lokasi(baru: Location) {
                lokasi = baru; perbaruiTanggal()
            }

            override fun arah(baru: Float) {
                utara = baru
            }

            override fun medan(baru: Float) {
                medan = baru
            }

            override fun akurasi(akurasi: Int) {
                peringatan = akurasi; penjelasan = true
            }
        })
    }
    DisposableEffect(pemilik, pengendali) {
        val pengamat = LifecycleEventObserver { _, kejadian ->
            when (kejadian) {
                Lifecycle.Event.ON_RESUME -> pengendali.mulai()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_DESTROY -> {
                    pengendali.berhenti()
                    mencariGps = false
                }

                else -> Unit
            }
        }
        pemilik.lifecycle.addObserver(pengamat)
        if (pemilik.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) pengendali.mulai()
        onDispose { pemilik.lifecycle.removeObserver(pengamat); pengendali.berhenti() }
    }
    // Tanggal tetap berganti walaupun tidak ada kejadian sensor.
    LaunchedEffect(tanggal, zona) {
        while (true) {
            val sekarang = ZonedDateTime.now()
            val besok = sekarang.toLocalDate().plusDays(1).atStartOfDay(sekarang.zone)
            delay(Duration.between(sekarang, besok).toMillis().coerceAtLeast(1).milliseconds)
            perbaruiTanggal()
        }
    }
    val sekarang = remember(tanggal, zona, pembaruan, lokasi) { ZonedDateTime.now(zona) }
    val matahari = remember(jenis, lokasi, sekarang) {
        if (kiblat) null else ArahMatahari.hitung(
            sekarang.waktuHisab(),
            lokasi.latitude,
            lokasi.longitude,
            lokasi.altitude,
            jenis == "terbit"
        )
    }
    val sasaran = remember(kiblat, lokasi, matahari) {
        if (kiblat) {
            val arah = Geodesic.determineIndonesianQiblaDirection(lokasi.latitude, lokasi.longitude)
            if (arah < 0) arah + 360 else arah
        } else matahari?.azimut ?: Double.NaN
    }
    val kunci =
        String.format(Locale.ROOT, "%s|%.3f|%.3f", tanggal, lokasi.latitude, lokasi.longitude)
    var bayangan by remember { mutableStateOf("menghitung...") }
    DisposableEffect(kunci, zona, kiblat, bahasa) {
        var aktif = true
        if (kiblat && !sasaran.isNaN()) {
            bayangan = "menghitung..."
            val hariIni = tanggal
            Latar.kerjakan({
                bayanganBerikutnya(
                    lokasi.latitude, lokasi.longitude,
                    lokasi.altitude, hariIni, zona, sasaran, 30
                )
            }, { hasil ->
                if (aktif) bayangan = if (hasil.isEmpty()) "tidak ada sebulan ini" else {
                    val saat = hasil[0]
                    val waktu = Instant.ofEpochSecond(saat.detikEpoch).atZone(zona)
                    val hari = if (waktu.toLocalDate() == hariIni) ""
                    else waktu.format(DateTimeFormatter.ofPattern("d MMM ")) + " "
                    val arah = if (saat.searahMatahari) "bayangan membelakangi kiblat"
                    else "bayangan menunjuk kiblat"
                    String.format(
                        bahasa,
                        "%s%s (%s, matahari %.0f°)",
                        hari,
                        waktu.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                        arah,
                        saat.tinggi
                    )
                }
            })
        } else bayangan = "-"
        onDispose { aktif = false }
    }
    val warna = MaterialTheme.colorScheme
    val terbit = jenis == "terbit"
    val waktuMatahari =
        matahari?.let {
            LocalTime.ofSecondOfDay(it.detikSetempat.toLong())
                .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.MEDIUM))
        }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(TemaQuran.jarak),
            verticalArrangement = Arrangement.spacedBy(TemaQuran.jarak)
        ) {
            if (kiblat && spanduk) {
                KartuKompas {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Ketepatan kompas bergantung pada sensor ponsel. Pelajari cara menggunakannya.",
                            Modifier
                                .weight(1f)
                                .clickable {
                                    spanduk = false
                                    PeringatanKompas.tandaiSudahDibaca(pref)
                                    peringatan = -1; penjelasan = true
                                }
                                .heightIn(min = TemaQuran.sasaranSentuh)
                        )
                        TextButton(
                            onClick = { spanduk = false; PeringatanKompas.tandaiSudahDibaca(pref) },
                            colors = ButtonDefaults.textButtonColors(contentColor = warna.onSurface)
                        ) { Text("Tutup") }
                    }
                }
            }
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = lerp(TemaQuran.hijauGelap, Color.Black, 0.42f),
                contentColor = Color.White
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = TemaQuran.jarak),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(TemaQuran.jarakKecil)
                ) {
                    GambarKompas(jenis, utara, sasaran)
                    Text(
                        if (sasaran.isNaN()) "–" else String.format(bahasa, "%.2f°", sasaran),
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text("Azimut dari utara sejati", style = MaterialTheme.typography.labelLarge)
                    if (!kiblat) {
                        HorizontalDivider(
                            Modifier.padding(horizontal = TemaQuran.jarak),
                            color = Color.White.copy(alpha = 0.32f)
                        )
                        RincianKompas(
                            if (terbit) "Waktu Terbit" else "Waktu Tenggelam", waktuMatahari ?: "–",
                            perataan = Alignment.CenterHorizontally
                        )
                        Text(
                            teksWeton(tanggal),
                            Modifier.padding(horizontal = TemaQuran.jarak),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            if (kiblat) {
                KartuKompas("Bayangan kiblat") { Text(bayangan) }
                val tanggalJadwal = tanggalPilihan?.let(LocalDate::ofEpochDay) ?: tanggal
                val jadwal = remember(lokasi, tanggalJadwal, zona, pembaruan) {
                    JadwalSalat.hitung(pref, lokasi, tanggalJadwal.atTime(12, 0).atZone(zona))
                }
                KartuKompas("Jadwal salat") {
                    TanggalJadwal(tanggalJadwal) { langkah ->
                        val pilihan = (tanggalPilihan ?: tanggal.toEpochDay()) + langkah
                        tanggalPilihan = pilihan.takeUnless { it == tanggal.toEpochDay() }
                    }
                    repeat(JadwalSalat.jumlahAdzan()) { urutan ->
                        HorizontalDivider(color = warna.outlineVariant)
                        val aktif = JadwalSalat.adzanAktif(pref, urutan)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(TemaQuran.jarakKecil)
                        ) {
                            Text(
                                JadwalSalat.namaAdzan(urutan), Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                jadwal?.get(JadwalSalat.indeksAdzan(urutan))
                                    ?.format(DateTimeFormatter.ofPattern("HH:mm:ss z")) ?: "–",
                                textAlign = TextAlign.End,
                                style = MaterialTheme.typography.titleMedium,
                                textDecoration = if (aktif) null else TextDecoration.LineThrough
                            )
                        }
                    }
                }
            }
            KartuKompas("Lokasi") {
                if (kiblat) {
                    val cakupan = rememberCoroutineScope()
                    fun cariGps() {
                        cakupan.launch {
                            pemilik.lifecycle.withResumed {
                                pesanGps = null
                                if (Izin.layananLokasiMati(aktivitas)) {
                                    Izin.buka(aktivitas, Izin.setelanLayananLokasi())
                                } else {
                                    mencariGps = true
                                    pengendali.cariGps { berhasil ->
                                        mencariGps = false
                                        if (!berhasil) pesanGps = "Lokasi GPS belum ditemukan."
                                    }
                                }
                            }
                        }
                    }

                    val mintaLokasi =
                        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
                            if (Izin.lokasiTepat(aktivitas)) cariGps()
                            else pesanGps = "Izinkan lokasi tepat lewat Izin Aplikasi."
                        }
                    val alamat = remember(
                        lokasi.latitude,
                        lokasi.longitude
                    ) { mutableStateOf<String?>(null) }
                    LaunchedEffect(alamat) {
                        val koordinat = lokasi
                        Latar.kerjakan({
                            Alamat.untukLokasi(
                                aktivitas.applicationContext,
                                koordinat
                            )
                        }, { alamat.value = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RincianKompas(
                            "Koordinat",
                            Lokasi.teksKoordinat(lokasi),
                            Modifier.weight(1f)
                        )
                        IconButton(enabled = !mencariGps, onClick = {
                            if (Izin.lokasiTepat(aktivitas)) cariGps()
                            else mintaLokasi.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }) {
                            Icon(painterResource(R.drawable.ic_segarkan), "Segarkan lokasi GPS")
                        }
                    }
                    (if (mencariGps) "Mencari lokasi GPS…" else pesanGps)?.let { Text(it) }
                    RincianKompas("Alamat", alamat.value ?: "–")
                } else RincianKompas("Koordinat", Lokasi.teksKoordinat(lokasi))
                HorizontalDivider(color = warna.outlineVariant)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TemaQuran.jarakKecil)
                ) {
                    RincianKompas(
                        "Akurasi GPS (68 𝑝ᵗʰ)",
                        String.format(bahasa, "%.2f meter", lokasi.accuracy),
                        Modifier.weight(1f)
                    )
                    RincianKompas(
                        "Ketinggian",
                        String.format(bahasa, "%.2f mdpl", lokasi.altitude),
                        Modifier.weight(1f)
                    )
                }
            }
            KartuKompas {
                RincianKompas("Medan magnet", String.format(bahasa, "%.2f µT", medan))
            }
        }
    }
    if (penjelasan) DialogPesan(
        if (kiblat) "Ketepatan Arah Kiblat" else "Ketepatan Arah Kompas",
        PeringatanKompas.isi(peringatan, kiblat)
    ) { penjelasan = false }
}

@Composable
private fun TanggalJadwal(tanggal: LocalDate, geserHari: (Long) -> Unit) {
    val weton = remember(tanggal) {
        teksWeton(tanggal)
    }
    val masehi = remember(tanggal) {
        tanggal.format(DateTimeFormatter.ofPattern("d MMMM uuuu", bahasaIndonesia))
    }
    val kamariah = remember(tanggal) { teksKamariah(tanggal) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TombolHari("‹", "Hari sebelumnya") { geserHari(-1) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    masehi,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    weton,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    kamariah,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TombolHari("›", "Hari berikutnya") { geserHari(1) }
        }
    }
}

@Composable
private fun TombolHari(panah: String, keterangan: String, ketuk: () -> Unit) {
    IconButton(
        onClick = ketuk,
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = keterangan }
    ) {
        Text(panah, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun GambarKompas(jenis: String, utara: Float, sasaran: Double) {
    Box(Modifier
        .fillMaxWidth()
        .height(TemaQuran.jarum), contentAlignment = Alignment.Center) {
        Image(
            painterResource(if (jenis == "kiblat") R.drawable.arah else R.drawable.arah2),
            "Mata angin",
            Modifier
                .size(TemaQuran.jarum)
                .clip(CircleShape)
                .graphicsLayer { rotationZ = -utara })
        if (!sasaran.isNaN()) Image(
            painterResource(
                when (jenis) {
                    "kiblat" -> R.drawable.kiblat
                    "terbit" -> R.drawable.sunrise
                    else -> R.drawable.sunset
                }
            ),
            "Jarum arah",
            Modifier
                .size(TemaQuran.jarum)
                .graphicsLayer { rotationZ = sasaran.toFloat() - utara })
    }
}

@Composable
private fun KartuKompas(judul: String? = null, isi: @Composable ColumnScope.() -> Unit) {
    val warna = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = lerp(warna.surface.copy(alpha = 1f), warna.onSurface, 0.06f),
        contentColor = warna.onSurface
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(TemaQuran.jarak),
            verticalArrangement = Arrangement.spacedBy(TemaQuran.jarakKecil)
        ) {
            if (judul != null) Text(
                judul,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge
            )
            isi()
        }
    }
}

@Composable
private fun RincianKompas(
    judul: String,
    isi: String,
    modifier: Modifier = Modifier,
    perataan: Alignment.Horizontal = Alignment.Start
) {
    Column(modifier, horizontalAlignment = perataan) {
        Text(judul, style = MaterialTheme.typography.labelMedium)
        Text(isi, style = MaterialTheme.typography.titleMedium)
    }
}

@Preview
@Composable
private fun PratinjauKompas() {
    TemaQuran { GambarKompas("kiblat", 0f, 295.0) }
}