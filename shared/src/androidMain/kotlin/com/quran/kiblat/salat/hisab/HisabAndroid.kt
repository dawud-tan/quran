@file:JvmName("HisabAndroid")

package com.quran.kiblat.salat.hisab

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val namaHari = DateTimeFormatter.ofPattern("eeee", Locale.forLanguageTag("id-Latn-ID"))

fun teksWeton(tanggal: LocalDate): String =
    tanggal.format(namaHari) + " " + Weton.pasaran(
        tanggal.year,
        tanggal.monthValue,
        tanggal.dayOfMonth
    )

fun ZonedDateTime.waktuHisab() =
    WaktuHisab(year, monthValue, dayOfMonth, hour, minute, second, offset.totalSeconds)

fun jadwalSetempat(
    hari: ZonedDateTime,
    lintang: Double,
    bujur: Double,
    elevasi: Double,
    ihtiyati: Int,
    faktorAshar: Int
): List<ZonedDateTime>? =
    PrayTime.hitung(hari.waktuHisab(), lintang, bujur, elevasi, ihtiyati, faktorAshar)?.map {
        hari.toLocalDate().atTime(LocalTime.ofSecondOfDay(it.toLong())).atZone(hari.zone)
    }

fun bayanganBerikutnya(
    lintang: Double,
    bujur: Double,
    elevasi: Double,
    mulai: LocalDate,
    zona: ZoneId,
    kiblat: Double,
    maksHari: Int
): List<BayanganKiblat.Saat> =
    BayanganKiblat.cariBerikutnya(
        lintang, bujur, elevasi, kiblat, maksHari,
        { mulai.plusDays(it.toLong()).atStartOfDay(zona).toEpochSecond() },
        { Instant.ofEpochSecond(it).atZone(zona).waktuHisab() })