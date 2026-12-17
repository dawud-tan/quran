package com.quran.kiblat.salat.ui.ayat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.quran.kiblat.salat.ui.TemaQuran
import com.quran.kiblat.salat.umum.Pref

@Composable
fun LayarAyat(surat: Int, juz: Int, posisi: Int, judul: String) {
    val konteks = LocalContext.current
    val pref = remember(konteks) { Pref.dari(konteks) }
    LayarAyat(surat, juz, posisi, judul, latihan = menuLatihan(surat, juz)) { urutan, ayat ->
        PosisiBaca.tandai(pref, urutan, surat, juz, judul, ayat)
    }
}

@Preview
@Composable
private fun PratinjauAyat() {
    TemaQuran {
        BarisAyat(
            Ayat(
                1, 1, "Al-Fatihah", 1,
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", ""
            ),
            {}, {})
    }
}