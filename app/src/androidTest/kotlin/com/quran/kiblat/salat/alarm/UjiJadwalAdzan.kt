package com.quran.kiblat.salat.alarm

import android.app.AlarmManager
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.location.Location
import androidx.test.platform.app.InstrumentationRegistry
import com.quran.kiblat.salat.izin.Izin
import com.quran.kiblat.salat.jadwal.JadwalSalat
import com.quran.kiblat.salat.lokasi.Lokasi
import com.quran.kiblat.salat.umum.Pref
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.time.ZonedDateTime

class UjiJadwalAdzan {
    @Test
    fun pengingatDanAdzanTidakDiulangKetikaJadwalMundur() {
        val instrumen = InstrumentationRegistry.getInstrumentation()
        val aplikasi = instrumen.targetContext
        assumeTrue(Izin.alarmTepat(aplikasi))
        val konteksUji = object : ContextWrapper(aplikasi) {
            override fun getApplicationContext() = this
            override fun getSharedPreferences(nama: String, mode: Int): SharedPreferences =
                super.getSharedPreferences("uji_jadwal_" + nama, mode)
        }
        val alarm = aplikasi.getSystemService(AlarmManager::class.java)
        val preferensi = Pref.dari(konteksUji)
        preferensi.edit().clear().apply()
        val lokasi = Location("uji").apply { latitude = -6.2088; longitude = 106.8456 }
        val aktif = BooleanArray(JadwalSalat.jumlahAdzan())
        val sekarang = ZonedDateTime.now()
        val hariIni = checkNotNull(JadwalSalat.hitung(preferensi, lokasi, sekarang))
        val besok = checkNotNull(JadwalSalat.hitung(preferensi, lokasi, sekarang.plusDays(1)))
        val duaTerakhir = aktif.indices.map { indeks ->
            val slot = JadwalSalat.indeksAdzan(indeks)
            indeks to (if (hariIni[slot].isAfter(sekarang)) hariIni[slot] else besok[slot])
        }.sortedBy { it.second }.takeLast(2)
        val (urutan, waktu) = duaTerakhir[0]
        val (urutanBerikut, waktuBerikut) = duaTerakhir[1]
        val epoch = waktu.toInstant().toEpochMilli()
        val nama = JadwalSalat.namaAdzan(urutan)
        val tanggal = waktu.toLocalDate()

        instrumen.runOnMainSync {
            try {
                aktif[urutan] = true
                JadwalSalat.simpanSetelan(preferensi, aktif, 2, 1)
                PenjadwalAdzan.catatBunyi(preferensi, nama, tanggal.minusDays(1).toString(), true)
                PenjadwalAdzan.cekJadwal(konteksUji, lokasi)
                assertEquals(epoch - 600_000, alarm.nextAlarmClock?.triggerTime)

                PenjadwalAdzan.catatBunyi(preferensi, nama, tanggal.toString(), true)
                PenjadwalAdzan.cekJadwal(konteksUji, lokasi)
                assertEquals(epoch, alarm.nextAlarmClock?.triggerTime)

                aktif[urutanBerikut] = true
                JadwalSalat.simpanSetelan(preferensi, aktif, 2, 1)
                PenjadwalAdzan.catatBunyi(preferensi, nama, tanggal.toString(), false)
                PenjadwalAdzan.cekJadwal(konteksUji, lokasi)
                assertEquals(
                    waktuBerikut.toInstant().toEpochMilli() - 600_000,
                    alarm.nextAlarmClock?.triggerTime
                )
            } finally {
                preferensi.edit().clear().apply()
                PenjadwalAdzan.cekJadwal(aplikasi, Lokasi.terakhir(Pref.dari(aplikasi)))
            }
        }
    }
}