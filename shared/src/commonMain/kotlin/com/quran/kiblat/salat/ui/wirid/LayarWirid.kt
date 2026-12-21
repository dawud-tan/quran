package com.quran.kiblat.salat.ui.wirid

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import com.quran.kiblat.salat.ui.TemaQuran
import com.quran.kiblat.salat.ui.angkaArab
import com.quran.kiblat.salat.ui.ayat.Ayat
import com.quran.kiblat.salat.ui.ayat.SumberQuran
import com.quran.kiblat.salat.ui.ayat.teksAset
import com.quran.kiblat.salat.ui.ingatBacaan
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val tujuanShalawat = mapOf(
    "shalawat-munjiyat" to "Shalawat Munjiyat",
    "shalawat-nariyah" to "Shalawat Nariyah"
)

@Composable
fun DaftarShalawat(pilih: (String) -> Unit) {
    Column(Modifier.testTag("daftar-shalawat").verticalScroll(rememberScrollState())) {
        tujuanShalawat.forEach { [tujuan, nama] ->
            ListItem(onClick = { pilih(tujuan) }) { Text(nama) }
        }
    }
}

@Serializable
data class TambahanYasin(
    val setelah: Int,
    val ulangan: String = "",
    val doa: String = "",
    val kali: Int = 1
)

suspend fun bacaYasinFadlilah(): List<Pair<Ayat, List<TambahanYasin>>> {
    val ayat = SumberQuran.ayatSurat(36, "Yā Sīn")
    val tambahan = Json.decodeFromString<List<TambahanYasin>>(teksAset("yasin_fadlilah.json"))
        .groupBy { it.setelah }
    return ayat.map { baris -> baris to tambahan[baris.ayatke].orEmpty() }
}

private suspend fun bacaTeksWirid(nama: String): List<String> =
    Json.decodeFromString(teksAset(nama))

@Composable
fun LayarBacaanWirid(namaAset: String) {
    LayarWirid(kunci = namaAset, baca = { bacaTeksWirid(namaAset) }) { bacaan ->
        items(bacaan) { arab ->
            TeksArabWirid(arab, Modifier.padding(vertical = TemaQuran.jarakKecil))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarTahlilYasin(ruangSiap: Boolean) {
    var yasin by rememberSaveable { mutableStateOf(false) }
    var lengkap by rememberSaveable { mutableStateOf(false) }
    val gulirTahlil = rememberLazyListState()
    val gulirYasin = rememberLazyListState()
    val tab = if (yasin) 1 else 0
    val warnaPenanda = if (isSystemInDarkTheme()) TemaQuran.hijauMalam else TemaQuran.hijauGelap
    Column(Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = tab,
            contentColor = MaterialTheme.colorScheme.onSurface,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    Modifier.tabIndicatorOffset(tab, matchContentSize = true),
                    width = Dp.Unspecified,
                    color = warnaPenanda
                )
            }
        ) {
            Tab(selected = !yasin, onClick = { yasin = false }, text = { Text("Tahlil") })
            Tab(selected = yasin, onClick = { yasin = true }, text = { Text("Yasin Fadlilah") })
        }
        if (yasin) {
            if (ruangSiap) LayarYasinFadlilah(gulirYasin)
        } else {
            SingleChoiceSegmentedButtonRow(
                Modifier.fillMaxWidth().padding(horizontal = TemaQuran.jarak)
            ) {
                listOf("Ringkas", "Lengkap").forEachIndexed { urutan, label ->
                    val pilihanLengkap = urutan == 1
                    SegmentedButton(
                        selected = lengkap == pilihanLengkap,
                        onClick = { lengkap = pilihanLengkap },
                        shape = SegmentedButtonDefaults.itemShape(urutan, 2),
                        label = { Text(label) }
                    )
                }
            }
            if (ruangSiap) LayarTahlil(gulirTahlil, lengkap) { lengkap = !lengkap }
        }
    }
}

@Composable
private fun LayarTahlil(gulir: LazyListState, lengkap: Boolean, ubahEdisi: () -> Unit) {
    LayarWirid(gulir = gulir, baca = { bacaTeksWirid("tahlil.json") }) { bacaan ->
        bacaan.forEachIndexed { urutan, arab ->
            // Edisi Ringkas NU melewati bagian 15 sampai 25.
            if (urutan == 14) item("ubah-edisi") {
                OutlinedButton(
                    onClick = ubahEdisi,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                ) {
                    Text(if (lengkap) "Tampilkan Tahlil Ringkas" else "Tampilkan Tahlil Lengkap")
                }
            }
            if (lengkap || urutan !in 14..24) item(urutan) {
                if (urutan > 0) GarisBacaan()
                TeksArabWirid(arab, Modifier.padding(vertical = TemaQuran.jarakKecil))
            }
        }
    }
}

@Composable
private fun LayarYasinFadlilah(gulir: LazyListState) {
    // #767676 memenuhi kontras 4,5:1 terhadap putih maupun hitam.
    val latar = if (isSystemInDarkTheme()) Color.Black else Color.White
    LayarWirid(Modifier.background(latar), gulir, baca = { bacaYasinFadlilah() }) { bacaan ->
        for ([ayat, tambahan] in bacaan) {
            val nomor = ayat.ayatke
            if (nomor > 0) {
                item(nomor) {
                    GarisBacaan()
                    Row(Modifier.padding(vertical = TemaQuran.jarakKecil)) {
                        TeksArabWirid(ayat.arab, Modifier.weight(1f))
                        Text(
                            angkaArab(nomor), Modifier.padding(start = TemaQuran.jarakKecil),
                            style = TemaQuran.teksArab
                        )
                    }
                }
            }
            tambahan.forEachIndexed { urutan, sisipan ->
                item("sisipan-$nomor-$urutan") {
                    val teks = when {
                        sisipan.doa.isNotEmpty() -> {
                            val bacaanSisipan =
                                listOf(sisipan.ulangan, sisipan.doa).filter { it.isNotEmpty() }
                                    .joinToString(" ")
                            if (sisipan.kali > 1) "$bacaanSisipan ×${angkaArab(sisipan.kali)}" else bacaanSisipan
                        }

                        nomor == 1 -> List(sisipan.kali) { sisipan.ulangan }.joinToString(" ")
                        else -> List(sisipan.kali) { sisipan.ulangan }.joinToString(
                            ". ",
                            postfix = "."
                        )
                    }
                    GarisBacaan()
                    TeksArabWirid(
                        teks, Modifier.padding(vertical = TemaQuran.jarakKecil),
                        Color(0xFF767676), TextAlign.Center
                    )
                }
            }
            if (nomor == 0) {
                item(nomor) {
                    TeksArabWirid(ayat.arab, Modifier.padding(vertical = TemaQuran.jarakKecil))
                }
            }
        }
    }
}

@Composable
private fun GarisBacaan() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun <T> LayarWirid(
    modifier: Modifier = Modifier,
    gulir: LazyListState = rememberLazyListState(),
    kunci: String = "",
    baca: suspend () -> List<T>,
    isi: LazyListScope.(List<T>) -> Unit
) {
    val daftar = ingatBacaan(kunci, baca = baca)
    if (daftar == null) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }
    } else if (daftar.isEmpty()) {
        Text("Teks bacaan tidak dapat dibaca.", Modifier.padding(TemaQuran.jarak))
    } else {
        LazyColumn(
            modifier.fillMaxSize(),
            state = gulir,
            contentPadding = PaddingValues(TemaQuran.jarak)
        ) {
            isi(daftar)
        }
    }
}

@Composable
private fun TeksArabWirid(
    arab: String,
    modifier: Modifier = Modifier,
    warna: Color = Color.Unspecified,
    perataan: TextAlign = TextAlign.Right
) {
    Text(
        arab, modifier.fillMaxWidth(), color = warna,
        style = TemaQuran.teksArab.copy(textDirection = TextDirection.Rtl), textAlign = perataan
    )
}