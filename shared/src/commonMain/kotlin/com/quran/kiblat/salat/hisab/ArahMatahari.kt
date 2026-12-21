package com.quran.kiblat.salat.hisab

object ArahMatahari {
    data class Hasil(val detikSetempat: Int, val azimut: Double)

    fun hitung(
        waktu: WaktuHisab,
        lintang: Double,
        bujur: Double,
        elevasi: Double,
        terbit: Boolean
    ): Hasil? {
        val spa = MasukanSpa.buat(waktu, lintang, bujur, elevasi, SolarPosition.SPA.SPA_ZA_RTS)
        SolarPosition.spaCalculate(spa)
        if (!SolarPosition.rtsSah(spa)) return null

        val jam = if (terbit) spa.sunrise else spa.sunset
        spa.hour = jam.toInt()
        val menit = (jam - spa.hour) * 60.0
        spa.minute = menit.toInt()
        // Azimut memakai detik pecahan. Hanya jam yang ditampilkan dipotong ke detik.
        spa.second = (menit - spa.minute) * 60.0
        spa.function = SolarPosition.SPA.SPA_ZA
        SolarPosition.spaCalculate(spa)
        return Hasil(spa.hour * 3600 + spa.minute * 60 + spa.second.toInt(), spa.azimuth)
    }
}