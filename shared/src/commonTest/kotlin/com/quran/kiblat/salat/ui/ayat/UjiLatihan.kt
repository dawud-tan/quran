package com.quran.kiblat.salat.ui.ayat

import kotlin.math.exp
import kotlin.math.ln
import kotlin.test.Test
import kotlin.test.assertEquals

class UjiLatihan {
    private val acuan = listOf(listOf(3), listOf(6))

    @Test
    fun hanyaKataUtuhYangMenetap() {
        val token = listOf(3, 1, 6, 1)
        assertEquals(0, kemajuanBacaan(acuan, token, 1, 1))
        assertEquals(1, kemajuanBacaan(acuan, token, 3, 1))
        assertEquals(2, kemajuanBacaan(acuan, token, 4, 1))
        assertEquals(1, kemajuanBacaan(acuan, listOf(3, 1, 3, 1), 4, 1))
        assertEquals(0, kemajuanBacaan(acuan, listOf(6, 1), 2, 1))
    }

    @Test
    fun mengikutiBacaanTanpaPemisahKata() {
        val kata = listOf(listOf(3, 32), listOf(24, 34), listOf(11, 31))
        val token = kata.flatten()
        assertEquals(0, kemajuanBacaan(kata, token, 2, 1))
        assertEquals(1, kemajuanBacaan(kata, token, 3, 1))
        assertEquals(2, kemajuanBacaan(kata, token, token.size, 1))
        assertEquals(0, kemajuanBacaan(kata, listOf(3, 32, 11), 3, 1))

        val dengar = kataTerdengar(kata, listOf(token))
        assertEquals(kata, dengar)
        assertEquals(List(3) { HasilKata.COCOK }, nilaiBacaan(kata, dengar, null, null) { null })
        for (berbeda in listOf(token.dropLast(1), token + 26, listOf(6) + token.drop(1))) {
            val belumCocok = kataTerdengar(kata, listOf(berbeda))
            assertEquals(listOf(berbeda), belumCocok)
            assertEquals(List(3) { HasilKata.RAGU }, nilaiBacaan(kata, belumCocok, null, null) { null })
        }
    }

    @Test
    fun rentangSamaDiKeduaRute() {
        val data = """{"data":[{"juz":2,"ayah":1,"arabic":"مَا ۖ قَالَ","translation":""}]}"""
        val surat = SumberQuran.uraiSurat(data, 2, "Al-Baqarah")
        val juz = SumberQuran.uraiSurat(data, 2, "Al-Baqarah", 2)
        assertEquals(surat, juz)
        assertEquals(emptyList(), rentangKata(surat.first(), 4))
        assertEquals(
            listOf("مَا", "قَالَ"),
            rentangKata(juz.last(), 2).map(juz.last().arab::substring)
        )
        assertEquals(emptyList(), rentangKata(juz.last(), 3))
    }

    @Test
    fun tandaWaqafAyatKursiTidakDihitungSebagaiKata() {
        val ayat = Ayat(3, 2, "Al-Baqarah", 255, "الْقَيُّوْمُ ەۚ لَا تَأْخُذُهٗ", "")
        assertEquals(
            listOf("الْقَيُّوْمُ", "لَا", "تَأْخُذُهٗ"),
            rentangKata(ayat, 3).map(ayat.arab::substring)
        )
    }

    @Test
    fun perbandinganSeluruhRekaman() {
        val data = FloatArray(76) { ln(0.01).toFloat() }
        data[3] = ln(0.7).toFloat()
        data[38 + 3] = ln(0.6).toFloat()
        assertEquals(
            0.7 * 0.6 + 0.01 * 0.6 + 0.7 * 0.01,
            exp(peluangCtc(data, listOf(3), false)),
            0.00001
        )
        assertEquals(
            0.7 * 0.6 + 0.02 * 0.6 + 0.7 * 0.02,
            exp(peluangCtc(data, listOf(3), true)),
            0.00001
        )
        val kata = listOf(listOf(6))
        val dengar = listOf(listOf(3))
        assertEquals(listOf(HasilKata.RAGU), nilaiBacaan(kata, dengar, data, data) { null })
        assertEquals(
            listOf(HasilKata.ULANG),
            nilaiBacaan(kata, dengar, data, data) { AmbangBacaan(0.5, 1.0) })
        assertEquals(listOf(HasilKata.RAGU), nilaiBacaan(kata, emptyList(), data, data) { null })
    }

    @Test
    fun rentangDanHitunganMad() {
        val waktu = FloatArray(6 * 38) { -12f }
        listOf(0, 3, 31, 0, 6, 34).forEachIndexed { i, id -> waktu[i * 38 + id] = 0f }
        val kata = listOf(listOf(3, 31), listOf(6, 34))
        val rentang = rentangBunyi(kata, waktu)
        assertEquals(listOf(1..1, 2..2, 4..4, 5..5), rentang)
        assertEquals(null, medianVokalPendek(kata.flatten(), rentang, 2))
        assertEquals(1.0, medianVokalPendek(kata.flatten(), rentang, 1))
        assertEquals(4, hitunganMad(4, 1.0, 4.0, 6.0))
        assertEquals(6, hitunganMad(6, 1.0, 4.0, 6.0))
    }

    @Test
    fun perubahanTermasukBunyiBerulangSamaDenganCtcPenuh() {
        val dasar = listOf(3, 3, 31)
        val data = FloatArray(8 * 38) { -((it * 7 % 19) + 1).toFloat() / 3 }
        for (lipat in listOf(false, true)) {
            val banding = PerbandinganCtc(data, dasar, lipat)
            val awal = peluangCtc(data, dasar, lipat)
            for (i in dasar.indices) {
                val hapus = dasar.toMutableList().apply { removeAt(i) }
                assertEquals(peluangCtc(data, hapus, lipat) - awal, banding.hapus(i), 1e-9)
                for (id in listOf(3, 5, 31)) {
                    val ubah = dasar.toMutableList().apply { set(i, id) }
                    assertEquals(
                        peluangCtc(data, ubah, lipat) - awal,
                        banding.selisih(i, i + 1, id),
                        1e-9
                    )
                }
            }
            for (i in 0..dasar.size) {
                val sisip = dasar.toMutableList().apply { add(i, 3) }
                assertEquals(peluangCtc(data, sisip, lipat) - awal, banding.selisih(i, i, 3), 1e-9)
            }
        }
    }

    @Test
    fun pembatalanMenghentikanPenilaianSebelumHasilBaru() {
        val data = FloatArray(38 * 6) { -2f }
        kotlin.test.assertFailsWith<kotlin.coroutines.cancellation.CancellationException> {
            nilaiBacaan(acuan, acuan, data, data, cekAktif = {
                throw kotlin.coroutines.cancellation.CancellationException()
            }) { AmbangBacaan(0.5, 1.0) }
        }
    }
}