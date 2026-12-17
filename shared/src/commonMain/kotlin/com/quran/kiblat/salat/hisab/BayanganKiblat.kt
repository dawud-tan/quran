package com.quran.kiblat.salat.hisab

import kotlin.math.abs
import kotlin.math.sign

object BayanganKiblat {
    data class Saat(val detikEpoch: Long, val tinggi: Double, val searahMatahari: Boolean)

    private fun selisih(azimut: Double, sasaran: Double) =
        (azimut - sasaran + 540.0) % 360.0 - 180.0

    /** Awal hari dan konversi ke jam setempat berasal dari aturan zona pemanggil. */
    internal fun cari(
        lintang: Double, bujur: Double, elevasi: Double, azimutKiblat: Double,
        awalHari: Long, waktuSetempat: (Long) -> WaktuHisab
    ): List<Saat> {
        fun matahari(detik: Long): SolarPosition.SPAData {
            val spa = MasukanSpa.buat(
                waktuSetempat(detik),
                lintang,
                bujur,
                elevasi,
                SolarPosition.SPA.SPA_ZA
            )
            SolarPosition.spaCalculate(spa)
            return spa
        }

        fun persempit(awal: Long, akhir: Long, sasaran: Double, selisihAwal: Double): Long {
            var kiri = awal
            var kanan = akhir
            var dKiri = selisihAwal
            while (kanan - kiri > 1) {
                val tengah = kiri + (kanan - kiri) / 2
                val dTengah = selisih(matahari(tengah).azimuth, sasaran)
                if (dTengah == 0.0) return tengah
                if (dTengah.sign == dKiri.sign) {
                    kiri = tengah
                    dKiri = dTengah
                } else kanan = tengah
            }
            return kiri
        }

        val hasil = mutableListOf<Saat>()
        val sasaran = doubleArrayOf(azimutKiblat, (azimutKiblat + 180.0) % 360.0)
        var sebelum = matahari(awalHari).azimuth
        for (menit in 1..1440) {
            val detik = awalHari + menit * 60
            val kini = matahari(detik).azimuth
            for (i in sasaran.indices) {
                val dAwal = selisih(sebelum, sasaran[i])
                val dAkhir = selisih(kini, sasaran[i])
                // Jaga lompatan ±180° supaya tidak dianggap melintasi garis kiblat.
                if (dAwal != 0.0 && dAkhir != 0.0 && dAwal.sign != dAkhir.sign &&
                    abs(dAwal) < 90 && abs(dAkhir) < 90
                ) {
                    val tepat = persempit(detik - 60, detik, sasaran[i], dAwal)
                    val tinggi = 90.0 - matahari(tepat).zenith
                    if (tinggi in 5.0..75.0) hasil.add(Saat(tepat, tinggi, i == 0))
                }
            }
            sebelum = kini
        }
        return hasil
    }

    fun cariBerikutnya(
        lintang: Double, bujur: Double, elevasi: Double, azimutKiblat: Double, maksHari: Int,
        awalHari: (Int) -> Long, waktuSetempat: (Long) -> WaktuHisab
    ): List<Saat> {
        for (hari in 0..maksHari) {
            val hasil = cari(lintang, bujur, elevasi, azimutKiblat, awalHari(hari), waktuSetempat)
            if (hasil.isNotEmpty()) return hasil
        }
        return emptyList()
    }
}