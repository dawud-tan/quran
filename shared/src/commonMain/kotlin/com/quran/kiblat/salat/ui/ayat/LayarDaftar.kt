package com.quran.kiblat.salat.ui.ayat

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.quran.kiblat.salat.ui.TemaQuran
import com.quran.kiblat.salat.ui.angkaArab
import com.quran.kiblat.salat.ui.ingatBacaan

@Composable
fun ingatDaftarSurat(): List<Surat>? = ingatBacaan { SumberQuran.daftarSurat() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarDaftar(
    daftarSurat: List<Surat>?, modeJuz: Boolean, ubahMode: (Boolean) -> Unit, ruangSiap: Boolean,
    gulirSurat: LazyListState, gulirJuz: LazyListState, suratAktif: Int?, juzAktif: Int?,
    pilih: (surat: Int, juz: Int) -> Unit
) {
    Column {
        PrimaryTabRow(selectedTabIndex = if (modeJuz) 1 else 0) {
            Tab(
                selected = !modeJuz,
                onClick = { ubahMode(false) },
                text = { Text("Surat") })
            Tab(
                selected = modeJuz,
                onClick = { ubahMode(true) },
                text = { Text("Juz") })
        }
        if (!modeJuz && daftarSurat?.isEmpty() == true) {
            Text("Daftar surat tidak dapat dibaca.", Modifier.padding(TemaQuran.jarak))
        } else if (ruangSiap) LazyColumn(
            state = if (modeJuz) gulirJuz else gulirSurat,
            modifier = Modifier.selectableGroup()
        ) {
            if (modeJuz) items(SumberQuran.JUMLAH_JUZ) { urutan ->
                val nomor = urutan + 1
                BarisDaftar(
                    "Juz ${angkaArab(nomor)}",
                    juzAktif == nomor
                ) {
                    pilih(0, nomor)
                }
            } else items(daftarSurat.orEmpty(), key = { it.id }) { (nomor, latin, arab) ->
                BarisDaftar(
                    "$latin (${arab.trim()})",
                    suratAktif == nomor
                ) {
                    pilih(nomor, 0)
                }
            }
        }
    }
}

@Composable
private fun BarisDaftar(nama: String, terpilih: Boolean, pilih: () -> Unit) {
    ListItem(selected = terpilih, onClick = pilih) { Text(nama) }
}
