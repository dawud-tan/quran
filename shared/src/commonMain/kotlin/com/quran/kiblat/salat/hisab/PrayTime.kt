package com.quran.kiblat.salat.hisab

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/** Waktu Kemenag RI dengan posisi matahari SPA NREL (Reda & Andreas) dan sudut jam PrayTimes. */
object PrayTime {
    private fun jamSehari(jam: Double): Double {
        val sisa = jam - 24.0 * floor(jam / 24.0)
        return if (sisa < 0) sisa + 24 else sisa
    }

    private fun posisiMatahari(jd: Double): Pair<Double, Double> = with(SolarPosition) {
        val jce = julianEphemerisCentury(julianEphemerisDay(jd, DELTA_T))
        val jme = julianEphemerisMillennium(jce)
        val theta = geocentricLongitude(earthHeliocentricLongitude(jme))
        val beta = geocentricLatitude(earthHeliocentricLatitude(jme))
        val r = earthRadiusVector(jme)
        // Jalur PrayTime acuan memakai lima argumen nol untuk nutasi sudut jam.
        val [psi, deltaEpsilon] = nutationLongitudeAndObliquity(jce, DoubleArray(5))
        val epsilon = eclipticTrueObliquity(deltaEpsilon, eclipticMeanObliquity(jme))
        val lamda = apparentSunLongitude(theta, psi, aberrationCorrection(r))
        val alpha = geocentricRightAscension(lamda, epsilon, beta)
        Pair(
            geocentricDeclination(beta, epsilon, lamda),
            eot(sunMeanLongitude(jme), alpha, psi, epsilon) / 60.0
        )
    }

    private fun waktuSudut(sudut: Double, lintang: Double, posisi: Pair<Double, Double>): Double {
        val [deklinasi, perataWaktu] = posisi
        val pembilang = -sin(radian(sudut)) - sin(radian(deklinasi)) * sin(radian(lintang))
        val penyebut = cos(radian(deklinasi)) * cos(radian(lintang))
        val selisih = derajat(acos(pembilang / penyebut)) / 15.0
        return jamSehari(12 - perataWaktu) + (if (sudut > 90) -selisih else selisih)
    }

    /** Detik sejak tengah malam setempat, berurutan subuh, terbit, dzuhur, ashar, terbenam, maghrib, isya. */
    fun hitung(
        waktu: WaktuHisab,
        lintang: Double,
        bujur: Double,
        elevasi: Double,
        ihtiyati: Int,
        faktorAshar: Int
    ): IntArray? {
        val spa = MasukanSpa.buat(waktu, lintang, bujur, elevasi, SolarPosition.SPA.SPA_ZA_RTS)
        val jd = SolarPosition.julianDay(
            spa.year,
            spa.month,
            spa.day,
            0,
            0,
            0.0,
            0.0,
            0.0
        ) - bujur / (15.0 * 24.0)
        spa.jd = SolarPosition.julianDay(
            spa.year,
            spa.month,
            spa.day,
            spa.hour,
            spa.minute,
            spa.second,
            spa.delta_ut1,
            spa.timezone
        )
        SolarPosition.calculateGeocentricSunRightAscensionAndDeclination(spa)
        SolarPosition.calculateEotAndSunRiseTransitSet(spa)
        if (!SolarPosition.rtsSah(spa)) return null

        val koreksi = spa.timezone - bujur / 15.0
        var subuh = waktuSudut(160.0, lintang, posisiMatahari(jd + 5.0 / 24)) + koreksi
        val posisiAshar = posisiMatahari(jd + 13.0 / 24)
        val sudutAshar =
            -derajat(atan2(1.0, faktorAshar + tan(radian(abs(lintang - posisiAshar.first)))))
        val ashar = waktuSudut(sudutAshar, lintang, posisiAshar) + koreksi
        var isya = waktuSudut(18.0, lintang, posisiMatahari(jd + 18.0 / 24)) + koreksi

        val malam = jamSehari(spa.sunrise - spa.sunset)
        val batasSubuh = (20.0 / 60) * malam
        if (subuh.isNaN() || jamSehari(spa.sunrise - subuh) > batasSubuh) subuh =
            spa.sunrise - batasSubuh
        val batasIsya = (18.0 / 60) * malam
        if (isya.isNaN() || jamSehari(isya - spa.sunset) > batasIsya) isya = spa.sunset + batasIsya

        val jam =
            doubleArrayOf(subuh, spa.sunrise, spa.suntransit, ashar, spa.sunset, spa.sunset, isya)
        return IntArray(jam.size) { i ->
            val margin = if (i == 1 || i == 4) 0.0 else ihtiyati / 60.0
            val detik = jamSehari(jam[i] + margin) * 3600
            // Math.round pada jalur Java memberi nol untuk Ashar yang tidak terdefinisi.
            if (detik.isNaN()) 0 else detik.roundToInt() % 86400
        }
    }
}