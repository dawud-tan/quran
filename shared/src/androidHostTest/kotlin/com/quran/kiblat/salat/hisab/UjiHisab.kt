package com.quran.kiblat.salat.hisab

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.test.*

/** Patokan UjiHisab Java di revisi 7597a54, melalui adapter tanggal/zona produksi. */
class UjiHisab {
    private val lintang = -6.2088
    private val bujur = 106.8456
    private val elevasi = 8.0
    private val wib = ZoneId.of("Asia/Jakarta")
    private val kiblat = Geodesic.determineIndonesianQiblaDirection(lintang, bujur)

    private fun bayangan(tanggal: LocalDate, maksHari: Int) =
        bayanganBerikutnya(lintang, bujur, elevasi, tanggal, wib, kiblat, maksHari)

    @Test
    fun namaHariDanPasaranDiLayar() {
        assertEquals("Sabtu Kliwon", teksWeton(LocalDate.of(2026, 10, 10)))
        assertEquals("Kamis Legi", teksWeton(LocalDate.of(2024, 2, 29)))
    }

    @Test
    fun rashdulDanCelahEkuinoks() {
        fun periksa(tanggal: String, harap: String, searah: Boolean) {
            val saat = bayangan(LocalDate.parse(tanggal), 30).first()
            val tepat = Instant.ofEpochSecond(saat.detikEpoch).atZone(wib)
            assertEquals(harap, tepat.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
            assertEquals(searah, saat.searahMatahari)
        }
        periksa("2026-05-27", "2026-05-27 16:18:16", true)
        periksa("2026-07-16", "2026-07-16 16:27:14", true)
        periksa("2026-09-28", "2026-10-26 10:40:02", false)
        assertTrue(bayangan(LocalDate.of(2026, 9, 28), 27).isEmpty())
    }

    @Test
    fun bayanganJakartaSetahun() {
        var hariAda = 0
        var galatMaks = 0.0
        val awal = LocalDate.of(2026, 1, 1)
        for (hari in 0 until awal.lengthOfYear()) {
            val daftar = bayangan(awal.plusDays(hari.toLong()), 0)
            if (daftar.isNotEmpty()) hariAda++
            for ((detikEpoch, tinggi, searahMatahari) in daftar) {
                val waktu = Instant.ofEpochSecond(detikEpoch).atZone(wib).waktuHisab()
                val spa = MasukanSpa.buat(waktu, lintang, bujur, elevasi, SolarPosition.SPA.SPA_ZA)
                SolarPosition.spaCalculate(spa)
                val sasaran = if (searahMatahari) kiblat else (kiblat + 180) % 360
                galatMaks = maxOf(galatMaks, abs((spa.azimuth - sasaran + 540) % 360 - 180))
                assertTrue(tinggi in 5.0..75.0)
            }
        }
        assertEquals(299, hariAda)
        assertTrue(galatMaks <= 0.006, "Galat maksimum $galatMaks°")
        println("Jakarta 2026: $hariAda hari, galat maksimum $galatMaks°")
    }

    @Test
    fun zonaJadwalMengikutiTanggalPemanggil() {
        val saat = Instant.parse("2026-12-31T16:30:00Z")
        for ([nama, tanggal, jam] in listOf(
            Triple("Asia/Jakarta", "2026-12-31", 23), Triple("Asia/Makassar", "2027-01-01", 0),
            Triple("Asia/Jayapura", "2027-01-01", 1)
        )) {
            val waktu = saat.atZone(ZoneId.of(nama))
            assertEquals(tanggal, waktu.toLocalDate().toString())
            assertEquals(jam, waktu.waktuHisab().jam)
            assertEquals(waktu.offset.totalSeconds, waktu.waktuHisab().offsetDetik)
            val jadwal = assertNotNull(jadwalSetempat(waktu, lintang, bujur, elevasi, 2, 1))
            assertEquals(7, jadwal.size)
            assertTrue(jadwal.all { it.zone == waktu.zone && it.toLocalDate() == waktu.toLocalDate() })
        }
    }
}