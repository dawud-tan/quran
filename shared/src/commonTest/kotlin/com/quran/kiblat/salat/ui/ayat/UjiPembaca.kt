package com.quran.kiblat.salat.ui.ayat

import com.quran.kiblat.salat.ui.angkaArab
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UjiPembaca {
    private val teks = """{"data":[{"juz":1,"ayah":1,"arabic":"أ","translation":"awal"},
        {"juz":2,"ayah":2,"arabic":"ب","translation":"lanjut"}]}"""

    @Test
    fun basmalahHanyaDiAwalSuratYangMemerlukannya() {
        assertEquals(
            listOf(0, 1, 2),
            SumberQuran.uraiSurat(teks, 2, "Al-Baqarah").map { it.ayatke })
        assertEquals(
            listOf(0, 1),
            SumberQuran.uraiSurat(teks, 2, "Al-Baqarah", 1).map { it.ayatke })
        assertEquals(
            listOf(Ayat(2, 2, "Al-Baqarah", 2, "ب", "lanjut")),
            SumberQuran.uraiSurat(teks, 2, "Al-Baqarah", 2)
        )
        for (id in listOf(1, 9)) {
            assertEquals(listOf(1, 2), SumberQuran.uraiSurat(teks, id, "").map { it.ayatke })
        }
        assertEquals("٢٨٦", angkaArab(286))
    }

    @Test
    fun dataTanpaTerjemahanDitolak() {
        assertFailsWith<SerializationException> {
            SumberQuran.uraiSurat(teks.replace("translation", "lain"), 1, "Al-Fatihah")
        }
    }
}