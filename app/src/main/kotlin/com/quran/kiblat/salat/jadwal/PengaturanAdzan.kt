package com.quran.kiblat.salat.jadwal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.quran.kiblat.salat.alarm.PenjadwalAdzan
import com.quran.kiblat.salat.lokasi.Lokasi
import com.quran.kiblat.salat.ui.TemaQuran
import com.quran.kiblat.salat.umum.Pref
import kotlin.math.roundToInt

@Composable
fun PengaturanAdzan(tutup: () -> Unit) {
    val konteks = LocalContext.current
    val pref = remember { Pref.dari(konteks) }
    var aktif by rememberSaveable {
        mutableStateOf(BooleanArray(JadwalSalat.jumlahAdzan()) {
            JadwalSalat.adzanAktif(
                pref,
                it
            )
        })
    }
    var ihtiyati by rememberSaveable { mutableFloatStateOf(JadwalSalat.ihtiyati(pref).toFloat()) }
    var bayangan by rememberSaveable { mutableIntStateOf(JadwalSalat.bayanganAshar(pref)) }
    val penggeser = rememberSliderState(
        ihtiyati, steps = JadwalSalat.ihtiyatiMaks() - 1,
        trackRange = 0f..JadwalSalat.ihtiyatiMaks().toFloat()
    )
    penggeser.value = ihtiyati
    AlertDialog(
        onDismissRequest = tutup, title = { Text("Pengaturan Adzan") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Adzan yang dibunyikan", style = MaterialTheme.typography.titleSmall)
                aktif.forEachIndexed { urutan, pilihan ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = TemaQuran.sasaranSentuh)
                            .toggleable(pilihan, role = Role.Checkbox) { nilai ->
                                aktif = aktif.copyOf().also { it[urutan] = nilai }
                            }, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = pilihan, onCheckedChange = null)
                        Text(JadwalSalat.namaAdzan(urutan).replaceFirstChar { it.uppercase() })
                    }
                }
                HorizontalDivider()
                Text("Ihtiyati: ${ihtiyati.roundToInt()} menit")
                Text(
                    "Tambahan waktu pengaman, dipakai untuk kelima waktu salat. Terbit dan terbenam tidak diberi tambahan.",
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(state = penggeser, onValueChange = { ihtiyati = it })
                HorizontalDivider()
                Text("Cara hitung Ashar")
                Text(
                    "Panjang bayangan sebagai tanda masuknya Ashar.",
                    style = MaterialTheme.typography.bodySmall
                )
                listOf("Syafi'i, Maliki, Hanbali — bayangan 1×", "Hanafi — bayangan 2×")
                    .forEachIndexed { urutan, judul ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = TemaQuran.sasaranSentuh)
                                .selectable(
                                    bayangan == urutan + 1,
                                    role = Role.RadioButton, onClick = { bayangan = urutan + 1 }),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = bayangan == urutan + 1, onClick = null)
                            Text(judul)
                        }
                    }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                JadwalSalat.simpanSetelan(pref, aktif, ihtiyati.roundToInt(), bayangan)
                PenjadwalAdzan.cekJadwal(konteks, Lokasi.terakhir(pref))
                tutup()
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = tutup) { Text("Batal") } })
}

@Preview
@Composable
private fun PratinjauPengaturanAdzan() {
    TemaQuran { PengaturanAdzan {} }
}