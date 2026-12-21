package com.quran.kiblat.salat.hisab

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UjiArah {
    @Test
    fun kiblatDanDeklinasiPadaSaatTetap() {
        fun periksa(
            lintang: Double,
            bujur: Double,
            tinggi: Float,
            kiblat: Double,
            deklinasi: Float
        ) {
            assertEquals(kiblat, Geodesic.determineIndonesianQiblaDirection(lintang, bujur), 0.0001)
            val medan = MedanMagnetBumi(lintang.toFloat(), bujur.toFloat(), tinggi, 1798734600000L)
            assertEquals(deklinasi, medan.declination, 0.000001f)
        }
        periksa(-6.2088, 106.8456, 8f, 295.0247, 0.6548054f)
        periksa(-5.1477, 119.4327, 10f, 292.3738928, 0.4213723f)
        periksa(-2.5337, 140.7181, 20f, 291.2818888, 2.7307072f)
        assertTrue(Geodesic.determineIndonesianQiblaDirection(21.4, 39.8).isNaN())
    }
}