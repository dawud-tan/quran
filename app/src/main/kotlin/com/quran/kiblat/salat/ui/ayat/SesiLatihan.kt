package com.quran.kiblat.salat.ui.ayat

import ai.quranlab.tajweedformer.SharingSettingsView
import ai.quranlab.tajweedformer.TajweedClient
import ai.quranlab.tajweedformer.TajweedError
import ai.quranlab.tajweedformer.TajweedHeads
import ai.quranlab.tajweedformer.TajweedModel
import ai.quranlab.tajweedformer.TajweedReferenceWord
import ai.quranlab.tajweedformer.TajweedSessionOptions
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.quran.kiblat.salat.BuildConfig
import com.quran.kiblat.salat.izin.Izin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

@Composable
internal fun menuLatihan(surat: Int, juz: Int): (Ayat) -> Unit {
    var pilihan by remember(surat, juz) { mutableStateOf<Ayat?>(null) }
    pilihan?.let { ayat ->
        key(ayat.suratke, ayat.ayatke) {
            DialogLatihan(ayat, BuildConfig.KUNCI_LATIHAN) { pilihan = null }
        }
    }
    return { pilihan = it }
}

private val giliran = Mutex()
private val formatTanggalLahir = DateTimeFormatter.ofPattern("ddMMuuuu")
    .withResolverStyle(ResolverStyle.STRICT)

@Composable
private fun DialogLatihan(ayat: Ayat, kunci: String, tutup: () -> Unit) {
    val aktivitas = LocalActivity.current ?: return
    val pemilik = LocalLifecycleOwner.current
    val perintah = remember { kotlinx.coroutines.channels.Channel<Unit>(1) }
    var tanggalLahir by remember { mutableStateOf("") }
    var tanggalSalah by remember { mutableStateOf(false) }
    var dewasa by remember { mutableStateOf<Boolean?>(null) }
    var diterima by remember { mutableStateOf(false) }
    var siap by remember { mutableStateOf(false) }
    var selesai by remember { mutableStateOf<CompletableDeferred<Unit>?>(null) }
    var klien by remember { mutableStateOf<TajweedClient?>(null) }
    var tampilDonasi by remember { mutableStateOf(false) }
    val didukung = remember {
        android.os.Build.SUPPORTED_ABIS.any {
            it in listOf(
                "arm64-v8a",
                "armeabi-v7a",
                "x86_64"
            )
        } &&
                aktivitas.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
    }
    val bolehMenyiapkan = dewasa == true && didukung && kunci.isNotBlank()
    var pesan by remember {
        mutableStateOf(
            when {
                !didukung -> "Perangkat ini belum mendukung latihan dengan mikrofon."
                kunci.isBlank() -> "Kunci latihan belum diatur untuk versi aplikasi ini."
                else -> ""
            }
        )
    }
    var rentang by remember { mutableStateOf(emptyList<IntRange>()) }
    var hasil by remember { mutableStateOf(emptyList<String>()) }
    var menungguIzin by remember { mutableStateOf(false) }
    val lingkup = rememberCoroutineScope()
    fun keluar() {
        lingkup.cancel()
        perintah.close()
        tutup()
    }
    DisposableEffect(pemilik) {
        val pengamat = LifecycleEventObserver { _, peristiwa ->
            if (peristiwa == Lifecycle.Event.ON_STOP) keluar()
        }
        pemilik.lifecycle.addObserver(pengamat)
        onDispose { pemilik.lifecycle.removeObserver(pengamat) }
    }

    fun periksaUsia() {
        val lahir = try {
            LocalDate.parse(tanggalLahir, formatTanggalLahir)
        } catch (_: DateTimeParseException) {
            tanggalSalah = true
            return
        }
        val hariIni = LocalDate.now()
        if (lahir.year < 1 || lahir.isAfter(hariIni)) {
            tanggalSalah = true
            return
        }
        dewasa = Period.between(lahir, hariIni).years >= 18
        tanggalLahir = ""
    }

    fun siapkan() {
        if (!bolehMenyiapkan || diterima) return
        diterima = true
        pesan = "Menyiapkan model…"
        lingkup.launch(Dispatchers.IO) {
            try {
                giliran.withLock {
                    TajweedClient(aktivitas, kunci).use { sdk ->
                        klien = sdk
                        sdk.prefetch { ada, total ->
                            if (isActive) pesan =
                                "Mengunduh model: ${ada shr 20} dari ${total shr 20} MiB"
                        }
                        sdk.model().use { model ->
                            val acuan = requireNotNull(model.reference)
                            acuan.fetch()
                            val rujukan = acuan.words(ayat.suratke, ayat.ayatke)
                            val kata = rujukan.map { it.units.toList() }
                            val batas = model.tokens.wordBar
                            val unit = acuan.units(ayat.suratke, ayat.ayatke).toList()
                            val kanonis = kata.flatMapIndexed { i, bunyi ->
                                if (i == 0) bunyi else listOf(batas) + bunyi
                            }
                            val lokasi = rentangKata(ayat, kata.size)
                            if (lokasi.isEmpty() || unit != kanonis) {
                                pesan = "Batas kata acuan berbeda. Ayat ini belum dapat dinilai."
                                return@withLock
                            }
                            pesan = "Siap. Tekan Mulai, lalu baca ayat dengan riwayat Hafs."
                            siap = true
                            for (perintahMulai in perintah) {
                                ensureActive()
                                hasil = emptyList()
                                val konteks = model.defaultContext
                                val sesi = model.listen(
                                    TajweedSessionOptions(
                                        context = konteks,
                                        heads = listOf(
                                            "log_probs",
                                            "inter1_log_probs",
                                            "timing_log_probs"
                                        )
                                    )
                                )
                                try {
                                    ensureActive()
                                    val tombol = CompletableDeferred<Unit>()
                                    selesai = tombol
                                    pesan = "Mendengarkan…"
                                    val kepala = coroutineScope {
                                        val pembaca = async {
                                            sesi.chunks.collect { bagian ->
                                                val d = bagian.decoded
                                                val tetap = d.tokens.take(d.settled)
                                                    .takeWhile { it.lastMs <= bagian.endMs }
                                                val n = kemajuanBacaan(
                                                    kata,
                                                    tetap.map { it.id },
                                                    tetap.size,
                                                    batas
                                                )
                                                rentang = lokasi.take(n)
                                                pesan =
                                                    "Mendengarkan. $n dari ${kata.size} kata terikuti."
                                            }
                                        }
                                        kotlinx.coroutines.selects.select<Unit> {
                                            tombol.onAwait {}
                                            pembaca.onAwait {}
                                        }
                                        selesai = null
                                        sesi.finish().also { pembaca.await() }
                                    }
                                    hasil = umpanBalik(
                                        model,
                                        konteks,
                                        kepala,
                                        rujukan,
                                        kata,
                                        ayat,
                                        lokasi
                                    )
                                    rentang = emptyList()
                                    pesan = "Hasil latihan Hafs. Penilaian otomatis dapat keliru."
                                } finally {
                                    sesi.cancel()
                                }
                                siap = true
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TajweedError) {
                pesan = when (e.code) {
                    "needs_connection" -> "Sambungkan internet untuk menyiapkan model atau memperbarui akses."
                    "runtime_unsupported" -> "Perangkat ini belum mendukung latihan."
                    "server_rejected" -> when (val alasan = e.errorCause?.errorCode) {
                        "model_attestation_required" ->
                            "Quran Lab memerlukan aplikasi dari Google Play pada perangkat fisik untuk menyiapkan latihan."
                        null -> "Quran Lab menolak akses model (server_rejected)."
                        else -> "Quran Lab menolak akses model ($alasan)."
                    }
                    else -> "Latihan terhenti (${e.code}). Coba lagi."
                }
            } catch (_: Exception) {
                pesan = "Acuan atau mikrofon belum tersedia. Coba lagi."
            } finally {
                selesai = null
                klien = null
                tampilDonasi = false
                siap = false
                diterima = false
                rentang = emptyList()
            }
        }
    }

    fun mulai() {
        if (siap && pemilik.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            siap = false
            perintah.trySend(Unit)
        }
    }

    val izin =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
            menungguIzin = false
            if (boleh) mulai() else pesan =
                "Mikrofon belum diizinkan. Anda dapat mengizinkannya di setelan aplikasi."
        }
    AlertDialog(
        onDismissRequest = ::keluar,
        title = { Text("Latihan Bacaan · ${ayat.judul} ${ayat.ayatke}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                TeksArabAyat(ayat.arab, rentang)
                when {
                    dewasa == null -> {
                        Text("Tanggal lahir diperiksa di ponsel untuk menentukan akses latihan.")
                        OutlinedTextField(
                            value = tanggalLahir,
                            onValueChange = { masukan ->
                                tanggalLahir = masukan.filter { it in '0'..'9' }.take(8)
                                tanggalSalah = false
                            },
                            label = { Text("Tanggal lahir (DDMMTTTT)") },
                            supportingText = {
                                if (tanggalSalah) Text("Masukkan tanggal lahir yang sah.")
                            },
                            isError = tanggalSalah,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { periksaUsia() })
                        )
                    }

                    dewasa == false -> Text(
                        "Latihan Bacaan tersedia untuk peserta berusia 18 tahun ke atas. Anda dapat kembali membaca."
                    )

                    else -> {
                        Text("Mikrofon digunakan saat latihan. Suara dianalisis di perangkat. Penyiapan mengunduh model dan acuan, serta memverifikasi aplikasi, perangkat, dan akses model. Akses dapat memerlukan koneksi ulang.")
                        Text("Sejak penyiapan, Quran Lab menerima statistik wajib, termasuk durasi dan hitungan ayat, informasi perangkat, serta laporan kinerja dan gangguan. Laporan dapat terkirim saat internet tersambung lagi. Anda dapat kembali membaca untuk melewati penyiapan.")
                        Text("Donasi bersifat opsional. Jika Anda memilih berbagi, rekaman latihan dan informasi teknis dikirim ke Quran Lab untuk meningkatkan model bacaan. Unggahan dapat berlanjut setelah internet tersambung lagi.")
                        Text(pesan)
                        hasil.forEach { Text(it) }
                        klien?.let { sdk ->
                            if (tampilDonasi) {
                                key(sdk) {
                                    AndroidView(factory = { SharingSettingsView(aktivitas, sdk) })
                                }
                            } else {
                                TextButton(onClick = { tampilDonasi = true }) {
                                    Text("Pengaturan donasi")
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = ::keluar) { Text("Kembali membaca") } },
        confirmButton = {
            if (dewasa == null) {
                TextButton(enabled = tanggalLahir.length == 8, onClick = ::periksaUsia) {
                    Text("Lanjut")
                }
            } else if (dewasa == true) {
                when {
                    selesai != null -> TextButton(onClick = {
                        selesai?.complete(Unit)
                        selesai = null
                    }) { Text("Selesai") }

                    !diterima -> TextButton(
                        enabled = bolehMenyiapkan,
                        onClick = ::siapkan
                    ) { Text("Setuju dan siapkan") }

                    else -> TextButton(enabled = siap && !menungguIzin, onClick = {
                        if (Izin.mikrofon(aktivitas)) mulai()
                        else {
                            menungguIzin = true
                            izin.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }) { Text("Mulai") }
                }
            }
        })
}

private suspend fun umpanBalik(
    model: TajweedModel, konteks: String, kepala: TajweedHeads,
    rujukan: List<TajweedReferenceWord>, kata: List<List<Int>>,
    ayat: Ayat, lokasi: List<IntRange>
): List<String> {
    val kal = model.calibration
    val dengar = kataTerdengar(kata, kepala.decoded().words.map { k -> k.tokens.map { it.id } })
    fun nilaiKata(vararg jalur: String) = kal?.value("contexts", konteks, "word", *jalur)
    val ambangKata = (nilaiKata("presets", "strict", "tau") as? Number)?.toDouble()
    val dasarKata = (nilaiKata("floor") as? Number)?.toDouble()
    val ketat = if (nilaiKata("status") == "validated" && ambangKata != null && dasarKata != null)
        maxOf(ambangKata, dasarKata) else null
    val pekerjaan = currentCoroutineContext()
    val nilai = nilaiBacaan(
        kata,
        dengar,
        kepala["log_probs"]?.takeIf { it.classes == 38 }?.values,
        kepala["inter1_log_probs"]?.takeIf { it.classes == 38 }?.values,
        ketat,
        { pekerjaan.ensureActive() }) { kelas ->
        kal?.let {
            val bobot = kal.fusionWeight(konteks, kelas)
            val ambang = kal.threshold(konteks, kelas, "strict")
                .takeIf { kal.status(konteks, kelas) == "validated" }
            if (bobot == null) null else AmbangBacaan(bobot, ambang)
        }
    }
    pekerjaan.ensureActive()
    val mad = if (kata == dengar) periksaMad(rujukan, kal, konteks, kepala) else emptySet()
    pekerjaan.ensureActive()
    return nilai.mapIndexed { i, h ->
        val bentukSah = rujukan[i].forms.any { it.units.toList() == dengar.getOrNull(i) }
        val aman =
            if (h == HasilKata.ULANG && bentukSah && kata[i] != dengar.getOrNull(i)) HasilKata.RAGU else h
        val umpan = if (i in mad) "Panjang mad mungkin berbeda, coba ulangi" else aman.pesan
        "${i + 1}. ${ayat.arab.substring(lokasi[i])} — $umpan"
    }
}