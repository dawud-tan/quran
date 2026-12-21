package com.quran.kiblat.salat.izin

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.content.PackageManagerCompat
import androidx.core.content.UnusedAppRestrictionsConstants
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.quran.kiblat.salat.R
import com.quran.kiblat.salat.alarm.PenjadwalAdzan
import com.quran.kiblat.salat.alarm.ServisLokasiAdzan
import com.quran.kiblat.salat.ui.TeksDialog
import com.quran.kiblat.salat.ui.TemaQuran

/** Dialog izin mempertahankan pengungkapan dan pilihan pengguna pemasangan lama. */
@Composable
fun PengaturanIzin(tutup: () -> Unit) {
    val konteks = LocalContext.current
    var pembaruan by remember { mutableIntStateOf(0) }
    var lanjutKeLatar by rememberSaveable { mutableStateOf(false) }
    var lokasiTadi by rememberSaveable { mutableStateOf(Izin.lokasi(konteks)) }
    var pengungkapan by rememberSaveable { mutableStateOf(false) }
    var pesan by rememberSaveable { mutableStateOf("") }
    var setelan by remember { mutableStateOf<Intent?>(null) }
    var jeda by remember { mutableIntStateOf(UnusedAppRestrictionsConstants.ERROR) }
    val gulir = rememberScrollState()
    fun tawarkan(teks: String, niat: Intent) {
        pesan = teks; setelan = niat
    }

    val mintaLatar =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
            if (boleh) Izin.setelLokasiLatar(konteks, true)
            else tawarkan(
                "Lokasi di latar belakang belum diizinkan. Untuk menyalakannya, buka Izin › Lokasi lalu pilih \"Izinkan sepanjang waktu\".",
                Izin.setelanAplikasi(konteks)
            )
            pembaruan++
        }
    val mintaLokasi =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            val keLatar = lanjutKeLatar
            lanjutKeLatar = false
            if (keLatar && Izin.lokasi(konteks)) {
                if (Izin.izinLokasiLatar(konteks)) Izin.setelLokasiLatar(konteks, true)
                else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                    mintaLatar.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            } else if (!Izin.lokasi(konteks)) tawarkan(
                "Izin lokasi masih ditolak. Izinkan lewat Izin › Lokasi di setelan aplikasi.",
                Izin.setelanAplikasi(konteks)
            )
            pembaruan++
        }
    val mintaNotifikasi =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
            if (!boleh) tawarkan(
                "Notifikasi masih ditolak. Izinkan lewat setelan notifikasi aplikasi.",
                Izin.setelanNotifikasi(konteks)
            )
            pembaruan++
        }
    val bukaJeda =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { pembaruan++ }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { pembaruan++ }
    DisposableEffect(pembaruan) {
        var aktif = true
        val bolehLokasi = Izin.lokasi(konteks)
        if (bolehLokasi && !lokasiTadi) PenjadwalAdzan.segarkanJadwal(konteks, false)
        lokasiTadi = bolehLokasi
        val hasil = PackageManagerCompat.getUnusedAppRestrictionsStatus(konteks)
        hasil.addListener({
            if (aktif) jeda = try {
                hasil.get()
            } catch (_: Exception) {
                UnusedAppRestrictionsConstants.ERROR
            }
        }, ContextCompat.getMainExecutor(konteks))
        onDispose { aktif = false }
    }
    // Pembacaan izin diulang setelah hasil permintaan maupun kembali dari setelan.
    key(pembaruan) {
        AlertDialog(
            onDismissRequest = tutup, title = { Text("Izin Aplikasi") },
            text = {
                Column(
                    Modifier.verticalScroll(gulir),
                    verticalArrangement = Arrangement.spacedBy(TemaQuran.jarak)
                ) {
                    val bolehAlarm = Izin.alarmTepat(konteks)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                        BarisIzin(
                            "Alarm & pengingat",
                            "Wajib agar adzan berbunyi. Tanpa izin ini adzan dan pengingat 10 menit sama sekali tidak dijadwalkan, dan tidak ada gantinya. Kalau memang tidak ingin adzan, matikan semua waktu di Pengaturan Adzan.",
                            if (bolehAlarm) "diizinkan" else "belum diizinkan",
                            bolehAlarm, "Izinkan"
                        ) {
                            Izin.buka(konteks, Izin.setelanAlarmTepat(konteks))
                        }
                    BarisIzin(
                        "Notifikasi",
                        "Menampilkan adzan beserta tombol Matikan. Kalau ditolak, adzan tetap berbunyi, tetapi nada pengingat 10 menit hanya berbunyi 3 menit lalu berhenti sendiri, karena tidak ada tombol untuk mematikannya.",
                        if (Izin.notifikasi(konteks)) "diizinkan" else "mati",
                        Izin.notifikasi(konteks), "Izinkan"
                    ) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                konteks,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        )
                            mintaNotifikasi.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else Izin.buka(konteks, Izin.setelanNotifikasi(konteks))
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                        BarisIzin(
                            "Layar penuh",
                            "Menampilkan layar adzan di atas layar kunci. Kalau ditolak, adzan tetap berbunyi dan muncul sebagai notifikasi biasa, lengkap dengan tombol Matikan.",
                            if (Izin.layarPenuh(konteks)) "diizinkan" else "belum diizinkan",
                            Izin.layarPenuh(konteks), "Izinkan"
                        ) {
                            Izin.buka(konteks, Izin.setelanLayarPenuh(konteks))
                        }
                    val statusLokasi = when {
                        !Izin.lokasi(konteks) -> "belum diizinkan"
                        Izin.layananLokasiMati(konteks) -> "lokasi ponsel mati"
                        !Izin.lokasiTepat(konteks) -> "perkiraan"
                        else -> "tepat"
                    }
                    BarisIzin(
                        "Lokasi saat aplikasi dipakai",
                        "Dipakai untuk jadwal salat dan arah kiblat, dibaca setiap kali aplikasi dibuka. Kalau ditolak, dipakai lokasi tersimpan terakhir — atau titik tengah Indonesia kalau belum pernah ada, yang untuk Jakarta meleset 37–52 menit. Pilih lokasi tepat: lokasi perkiraan tidak membawa ketinggian, padahal di dataran tinggi seperti Bandung ketinggian menggeser terbit dan maghrib 4 menit.\nKoordinat disimpan dan dipakai di ponsel ini untuk mencari desa atau kelurahan dan kecamatan di notifikasi adzan. Sumber data batas wilayah ialah Badan Informasi Geospasial (BIG), edisi Juni 2026.",
                        statusLokasi, statusLokasi == "tepat",
                        if (statusLokasi == "lokasi ponsel mati") "Nyalakan" else if (statusLokasi == "perkiraan") "Pakai lokasi tepat" else "Izinkan"
                    ) {
                        if (Izin.lokasi(konteks) && Izin.layananLokasiMati(konteks))
                            Izin.buka(konteks, Izin.setelanLayananLokasi())
                        else mintaLokasi.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                    if (Izin.lokasiLatarTersedia(konteks)) {
                        Text(
                            "Lokasi di latar belakang",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text("Mati: jadwal adzan memakai lokasi saat aplikasi terakhir dibuka. Dalam jarak sekitar 40 km selisihnya paling banyak 1 menit, tetapi pindah kota tanpa membuka aplikasi menggeser adzan — Jakarta ke Bandung 1–5 menit, ke Surabaya 21–26 menit.\nHidup: saat pengingat 10 menit dan adzan berbunyi, aplikasi memasang alarm berikutnya dari lokasi terakhir, lalu mencoba GPS hingga 60 detik setiap kali jika lokasi tepat diizinkan. Hasil GPS dipakai untuk memperbarui jadwal. Pencarian GPS memakai daya baterai.")
                        Text(if (Izin.lokasiLatarAktif(konteks)) "hidup" else "mati")
                        Row {
                            Text("Perbarui lokasi sebelum adzan", Modifier.weight(1f))
                            Switch(
                                checked = Izin.lokasiLatarAktif(konteks),
                                onCheckedChange = { nilai ->
                                    if (nilai) pengungkapan = true
                                    else {
                                        Izin.setelLokasiLatar(konteks, false)
                                        konteks.stopService(
                                            Intent(
                                                konteks,
                                                ServisLokasiAdzan::class.java
                                            )
                                        )
                                        pembaruan++
                                    }
                                })
                        }
                    }
                    if (jeda in listOf(
                            UnusedAppRestrictionsConstants.DISABLED,
                            UnusedAppRestrictionsConstants.API_30_BACKPORT,
                            UnusedAppRestrictionsConstants.API_30,
                            UnusedAppRestrictionsConstants.API_31
                        )
                    )
                        BarisIzin(
                            "Jeda saat jarang dibuka",
                            "Kalau aplikasi tidak dibuka selama beberapa bulan, Android bisa mencabut semua izinnya dan menghentikan alarm. Adzan yang berbunyi tidak dihitung sebagai membuka aplikasi. Matikan \"Jeda aktivitas aplikasi jika tidak digunakan\" supaya adzan tidak berhenti diam-diam.",
                            if (jeda == UnusedAppRestrictionsConstants.DISABLED) "dimatikan" else "aktif",
                            jeda == UnusedAppRestrictionsConstants.DISABLED, "Buka setelan"
                        ) {
                            bukaJeda.launch(
                                IntentCompat.createManageUnusedAppRestrictionsIntent(
                                    konteks,
                                    konteks.packageName
                                )
                            )
                        }
                    val bebasBaterai = Izin.bebasOptimasiBaterai(konteks)
                    Column {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = TemaQuran.sasaranSentuh)
                                .toggleable(bebasBaterai, role = Role.Switch) {
                                    Izin.buka(konteks, Izin.setelanPengecualianBaterai())
                                }, verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Pengecualian optimasi baterai", Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Switch(checked = bebasBaterai, onCheckedChange = null)
                        }
                        Text("Ketuk sakelar untuk mengubah pengecualian di setelan Android. Coba pengecualian jika adzan sering terlewat meskipun Alarm & pengingat sudah diizinkan. Pengecualian bisa menambah pemakaian baterai.")
                    }
                }
            }, confirmButton = { TextButton(onClick = tutup) { Text("Tutup") } })
    }
    if (pengungkapan) {
        val isi =
            "Aplikasi ${stringResource(R.string.app_name)} mengumpulkan data lokasi untuk menyesuaikan jadwal adzan dengan tempat Anda berada, bahkan saat aplikasi ditutup atau tidak digunakan.\n\nSaat pengingat 10 menit dan adzan mulai berbunyi, aplikasi mencari lokasi baru lewat GPS hingga 60 detik setiap kali jika lokasi tepat diizinkan. Bila pencarian gagal, alarm berikutnya memakai lokasi terakhir. Koordinat disimpan dan dipakai di ponsel ini untuk jadwal salat dan nama tempat di notifikasi. Lokasi tidak dipakai untuk iklan dan tidak dibagikan ke pihak lain.\n\n" +
                    (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) "Jika diminta, pilih \"Izinkan sepanjang waktu\". " else "") +
                    "Fitur ini bisa dimatikan lagi kapan saja di sini."
        AlertDialog(
            onDismissRequest = { pengungkapan = false },
            title = { Text("Lokasi di latar belakang") }, text = { TeksDialog(isi) },
            confirmButton = {
                TextButton(onClick = {
                    pengungkapan = false
                    when {
                        Izin.izinLokasiLatar(konteks) -> {
                            Izin.setelLokasiLatar(konteks, true); pembaruan++
                        }

                        !Izin.lokasi(konteks) -> {
                            lanjutKeLatar = true
                            mintaLokasi.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }

                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> mintaLatar.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    }
                }) { Text("Setuju") }
            },
            dismissButton = { TextButton(onClick = { pengungkapan = false }) { Text("Tidak") } })
    }
    if (pesan.isNotEmpty()) AlertDialog(
        onDismissRequest = { pesan = "" },
        text = { TeksDialog(pesan) },
        confirmButton = {
            TextButton(onClick = {
                Izin.buka(konteks, setelan ?: Izin.setelanAplikasi(konteks)); pesan = ""
            }) { Text("Buka setelan") }
        },
        dismissButton = { TextButton(onClick = { pesan = "" }) { Text("Tutup") } })
}

@Composable
private fun BarisIzin(
    judul: String, keterangan: String, status: String, baik: Boolean?,
    tombol: String, aksi: () -> Unit
) {
    Column {
        Text(judul, style = MaterialTheme.typography.titleSmall)
        Text(keterangan)
        Text(
            status, color = when (baik) {
                true -> MaterialTheme.colorScheme.primary
                false -> MaterialTheme.colorScheme.error
                null -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        if (baik != true) TextButton(onClick = aksi) { Text(tombol) }
    }
}