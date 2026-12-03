package com.quran.kiblat.salat.ui.ayat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.window.DialogProperties
import com.quran.kiblat.salat.ui.TeksDialog
import com.quran.kiblat.salat.ui.TemaQuran
import com.quran.kiblat.salat.ui.angkaArab
import com.quran.kiblat.salat.ui.ingatBacaan

@Composable
fun LayarAyat(surat: Int, juz: Int, posisi: Int, judul: String, tandai: (Int, Ayat) -> Unit) {
    var terjemahan by rememberSaveable { mutableIntStateOf(-1) }
    val gulir = rememberLazyListState(initialFirstVisibleItemIndex = posisi.coerceAtLeast(0))
    val ayat = ingatBacaan(surat, juz, judul) {
        if (juz > 0) SumberQuran.ayatJuz(juz)
        else SumberQuran.ayatSurat(if (surat > 0) surat else 1, judul)
    }
    if (ayat == null) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }
    } else if (ayat.isEmpty()) {
        Text("Teks surat tidak dapat dibaca.", Modifier.padding(TemaQuran.jarak))
    } else {
        LazyColumn(state = gulir, modifier = Modifier.fillMaxSize()) {
            itemsIndexed(ayat) { urutan, baris ->
                BarisAyat(
                    baris, { terjemahan = urutan },
                    { tandai(urutan, baris) })
            }
        }
        ayat.getOrNull(terjemahan)?.let { baris ->
            AlertDialog(
                onDismissRequest = {},
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false, usePlatformDefaultWidth = false
                ),
                title = { Text("Terjemahan surat ${baris.judul} ayat ke ${baris.ayatke}") },
                text = { SelectionContainer { TeksDialog(baris.latin) } },
                confirmButton = { TextButton(onClick = { terjemahan = -1 }) { Text("Ok 👌") } })
        }
    }
}

/** Bobot teks membatasi area seleksi agar tombol menu tetap bisa disentuh. */
@Composable
fun BarisAyat(ayat: Ayat, terjemahan: () -> Unit, tandai: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(TemaQuran.jarakKecil),
        verticalAlignment = Alignment.Top
    ) {
        Box {
            TextButton(onClick = { menu = true }) { Text("⋮") }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("Terjemahan") },
                    onClick = { menu = false; terjemahan() })
                DropdownMenuItem(
                    text = { Text("Tandai terakhir dibaca") },
                    onClick = { menu = false; tandai() })
            }
        }
        SelectionContainer(Modifier.weight(1f)) {
            Text(
                ayat.arab, Modifier.fillMaxWidth(),
                style = TemaQuran.teksArab.copy(textDirection = TextDirection.Rtl),
                textAlign = TextAlign.Right
            )
        }
        Text(
            if (ayat.ayatke > 0) angkaArab(ayat.ayatke) else "",
            Modifier.padding(start = TemaQuran.jarakKecil), style = TemaQuran.teksArab
        )
    }
}
