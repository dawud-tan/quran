package com.quran.kiblat.salat.hisab

object Weton {
    private val bulanBiasa = intArrayOf(0, 4, 1, 0, 0, 4, 4, 3, 2, 2, 1, 1)
    private val namaPasaran = listOf("Legi", "Pahing", "Pon", "Wage", "Kliwon")

    fun pasaran(tahun: Int, bulan: Int, tanggal: Int): String {
        val kabisat = tahun % 4 == 0 && (tahun % 100 != 0 || tahun % 400 == 0)
        val nilaiBulan = when {
            kabisat && bulan == 1 -> 1
            kabisat && bulan == 2 -> 0
            else -> bulanBiasa[bulan - 1]
        }
        val jumlahKabisat = tahun / 4 - tahun / 100 * 25
        return namaPasaran[(jumlahKabisat + tanggal - nilaiBulan).mod(5)]
    }
}
