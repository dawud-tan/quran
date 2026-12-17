package com.quran.kiblat.salat.hisab

/** Tanggal dan jam setempat beserta offset UTC pada saat tersebut. */
data class WaktuHisab(
    val tahun: Int, val bulan: Int, val tanggal: Int,
    val jam: Int, val menit: Int, val detik: Int, val offsetDetik: Int
)

internal object MasukanSpa {
    fun buat(
        waktu: WaktuHisab,
        lintang: Double,
        bujur: Double,
        elevasi: Double,
        fungsi: SolarPosition.SPA
    ) =
        SolarPosition.SPAData().apply {
            year = waktu.tahun
            month = waktu.bulan
            day = waktu.tanggal
            hour = waktu.jam
            minute = waktu.menit
            second = waktu.detik.toDouble()
            timezone = waktu.offsetDetik / 3600.0
            latitude = lintang
            longitude = bujur
            elevation = elevasi // meter di atas permukaan laut
            delta_t = SolarPosition.DELTA_T
            pressure = 1000.0
            temperature = 27.7
            atmos_refract = 0.5667
            azm_rotation = 180.0
            function = fungsi
        }
}