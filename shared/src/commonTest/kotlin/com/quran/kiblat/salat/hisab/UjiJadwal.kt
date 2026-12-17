package com.quran.kiblat.salat.hisab

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class UjiJadwal {
    private val jakarta = WaktuHisab(2026, 5, 27, 13, 37, 21, 7 * 3600)

    @Test
    fun kemenagDanElevasi() {
        fun jadwal(lat: Double, lon: Double, tinggi: Double, ashar: Int) =
            assertNotNull(PrayTime.hitung(jakarta, lat, lon, tinggi, 2, ashar))
        assertContentEquals(
            intArrayOf(16524, 21335, 42705, 54833, 63843, 63963, 68370),
            jadwal(-6.2088, 106.8456, 8.0, 1)
        )
        assertEquals(58032, jadwal(-6.2088, 106.8456, 8.0, 2)[3])
        assertEquals(63935, jadwal(-6.9175, 107.6191, 768.0, 1)[5])
        assertEquals(63685, jadwal(-6.9175, 107.6191, 0.0, 1)[5])
    }

    @Test
    fun pergantianTahunTigaZona() {
        fun periksa(
            waktu: WaktuHisab,
            lat: Double,
            lon: Double,
            tinggi: Double,
            vararg harap: Int
        ) {
            assertContentEquals(harap, PrayTime.hitung(waktu, lat, lon, tinggi, 2, 1))
        }
        // Ketiga tanggal setempat menyatakan 31 Desember 2026 pukul 16.30 UTC.
        periksa(
            WaktuHisab(2026, 12, 31, 23, 30, 0, 25200), -6.2088, 106.8456, 8.0,
            15470, 20467, 43047, 55465, 65416, 65536, 70076
        )
        periksa(
            WaktuHisab(2027, 1, 1, 0, 30, 0, 28800), -5.1477, 119.4327, 10.0,
            16213, 21182, 43653, 56063, 65914, 66034, 70550
        )
        periksa(
            WaktuHisab(2027, 1, 1, 1, 30, 0, 32400), -2.5337, 140.7181, 20.0,
            15012, 19928, 42143, 54525, 64147, 64267, 68738
        )
    }

    @Test
    fun azimutTerbitDanTerbenam() {
        val terbit = assertNotNull(ArahMatahari.hitung(jakarta, -6.2088, 106.8456, 8.0, true))
        val terbenam = assertNotNull(ArahMatahari.hitung(jakarta, -6.2088, 106.8456, 8.0, false))
        assertEquals(21335, terbit.detikSetempat)
        assertEquals(68.716475, terbit.azimut, 0.00001)
        assertEquals(63843, terbenam.detikSetempat)
        assertEquals(291.361207, terbenam.azimut, 0.00001)
    }

    @Test
    fun tanpaTerbitDiLintangTinggi() {
        val waktu = WaktuHisab(2026, 6, 21, 12, 0, 0, 0)
        val spa = MasukanSpa.buat(waktu, 78.0, 15.0, 0.0, SolarPosition.SPA.SPA_ZA_RTS)
        SolarPosition.spaCalculate(spa)
        assertEquals(
            listOf(-99999.0, -99999.0, -99999.0),
            listOf(spa.sunrise, spa.suntransit, spa.sunset)
        )
        assertNull(PrayTime.hitung(waktu, 78.0, 15.0, 0.0, 2, 1))
        assertNull(ArahMatahari.hitung(waktu, 78.0, 15.0, 0.0, true))
    }
}