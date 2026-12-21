package com.quran.kiblat.salat.hisab

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Deklinasi dari World Magnetic Model NOAA 2025–2030, dalam derajat ke timur dari utara sejati. */
class MedanMagnetBumi(lintang: Float, bujur: Float, tinggiMeter: Float, waktuMilis: Long) {
    val declination: Float

    private companion object {
        const val SUMBU_MAYOR = 6378.137f
        const val SUMBU_MINOR = 6356.7523142f
        const val JARI_JARI = 6371.2f
        const val AWAL_MODEL = 1735689600000L // 1 Januari 2025 00.00 UTC

        val G_COEFF = arrayOf(
            floatArrayOf(0.0f),
            floatArrayOf(-29351.8f, -1410.8f),
            floatArrayOf(-2556.6f, 2951.1f, 1649.3f),
            floatArrayOf(1361.0f, -2404.1f, 1243.8f, 453.6f),
            floatArrayOf(895.0f, 799.5f, 55.7f, -281.1f, 12.1f),
            floatArrayOf(-233.2f, 368.9f, 187.2f, -138.7f, -142.0f, 20.9f),
            floatArrayOf(64.4f, 63.8f, 76.9f, -115.7f, -40.9f, 14.9f, -60.7f),
            floatArrayOf(79.5f, -77.0f, -8.8f, 59.3f, 15.8f, 2.5f, -11.1f, 14.2f),
            floatArrayOf(23.2f, 10.8f, -17.5f, 2.0f, -21.7f, 16.9f, 15.0f, -16.8f, 0.9f),
            floatArrayOf(4.6f, 7.8f, 3.0f, -0.2f, -2.5f, -13.1f, 2.4f, 8.6f, -8.7f, -12.9f),
            floatArrayOf(-1.3f, -6.4f, 0.2f, 2.0f, -1.0f, -0.6f, -0.9f, 1.5f, 0.9f, -2.7f, -3.9f),
            floatArrayOf(
                2.9f,
                -1.5f,
                -2.5f,
                2.4f,
                -0.6f,
                -0.1f,
                -0.6f,
                -0.1f,
                1.1f,
                -1.0f,
                -0.2f,
                2.6f
            ),
            floatArrayOf(
                -2.0f,
                -0.2f,
                0.3f,
                1.2f,
                -1.3f,
                0.6f,
                0.6f,
                0.5f,
                -0.1f,
                -0.4f,
                -0.2f,
                -1.3f,
                -0.7f
            ),
        )
        val H_COEFF = arrayOf(
            floatArrayOf(0.0f),
            floatArrayOf(0.0f, 4545.4f),
            floatArrayOf(0.0f, -3133.6f, -815.1f),
            floatArrayOf(0.0f, -56.6f, 237.5f, -549.5f),
            floatArrayOf(0.0f, 278.6f, -133.9f, 212.0f, -375.6f),
            floatArrayOf(0.0f, 45.4f, 220.2f, -122.9f, 43.0f, 106.1f),
            floatArrayOf(0.0f, -18.4f, 16.8f, 48.8f, -59.8f, 10.9f, 72.7f),
            floatArrayOf(0.0f, -48.9f, -14.4f, -1.0f, 23.4f, -7.4f, -25.1f, -2.3f),
            floatArrayOf(0.0f, 7.1f, -12.6f, 11.4f, -9.7f, 12.7f, 0.7f, -5.2f, 3.9f),
            floatArrayOf(0.0f, -24.8f, 12.2f, 8.3f, -3.3f, -5.2f, 7.2f, -0.6f, 0.8f, 10.0f),
            floatArrayOf(0.0f, 3.3f, 0.0f, 2.4f, 5.3f, -9.1f, 0.4f, -4.2f, -3.8f, 0.9f, -9.1f),
            floatArrayOf(
                0.0f,
                0.0f,
                2.9f,
                -0.6f,
                0.2f,
                0.5f,
                -0.3f,
                -1.2f,
                -1.7f,
                -2.9f,
                -1.8f,
                -2.3f
            ),
            floatArrayOf(
                0.0f,
                -1.3f,
                0.7f,
                1.0f,
                -1.4f,
                0.0f,
                0.6f,
                -0.1f,
                0.8f,
                0.1f,
                -1.0f,
                0.1f,
                0.2f
            ),
        )
        val DELTA_G = arrayOf(
            floatArrayOf(0.0f),
            floatArrayOf(12.0f, 9.7f),
            floatArrayOf(-11.6f, -5.2f, -8.0f),
            floatArrayOf(-1.3f, -4.2f, 0.4f, -15.6f),
            floatArrayOf(-1.6f, -2.4f, -6.0f, 5.6f, -7.0f),
            floatArrayOf(0.6f, 1.4f, 0.0f, 0.6f, 2.2f, 0.9f),
            floatArrayOf(-0.2f, -0.4f, 0.9f, 1.2f, -0.9f, 0.3f, 0.9f),
            floatArrayOf(0.0f, -0.1f, -0.1f, 0.5f, -0.1f, -0.8f, -0.8f, 0.8f),
            floatArrayOf(-0.1f, 0.2f, 0.0f, 0.5f, -0.1f, 0.3f, 0.2f, 0.0f, 0.2f),
            floatArrayOf(0.0f, -0.1f, 0.1f, 0.3f, -0.3f, 0.0f, 0.3f, -0.1f, 0.1f, -0.1f),
            floatArrayOf(0.1f, 0.0f, 0.1f, 0.1f, 0.0f, -0.3f, 0.0f, -0.1f, -0.1f, 0.0f, 0.0f),
            floatArrayOf(
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                -0.1f,
                0.0f,
                0.0f,
                -0.1f,
                -0.1f,
                -0.1f,
                -0.1f
            ),
            floatArrayOf(
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                0.1f,
                0.0f,
                0.0f,
                0.0f,
                -0.1f,
                0.0f,
                -0.1f
            ),
        )
        val DELTA_H = arrayOf(
            floatArrayOf(0.0f),
            floatArrayOf(0.0f, -21.5f),
            floatArrayOf(0.0f, -27.7f, -12.1f),
            floatArrayOf(0.0f, 4.0f, -0.3f, -4.1f),
            floatArrayOf(0.0f, -1.1f, 4.1f, 1.6f, -4.4f),
            floatArrayOf(0.0f, -0.5f, 2.2f, 0.4f, 1.7f, 1.9f),
            floatArrayOf(0.0f, 0.3f, -1.6f, -0.4f, 0.9f, 0.7f, 0.9f),
            floatArrayOf(0.0f, 0.6f, 0.5f, -0.8f, 0.0f, -1.0f, 0.6f, -0.2f),
            floatArrayOf(0.0f, -0.2f, 0.5f, -0.4f, 0.4f, -0.5f, -0.6f, 0.3f, 0.2f),
            floatArrayOf(0.0f, -0.3f, 0.3f, -0.3f, 0.3f, 0.2f, -0.1f, -0.2f, 0.4f, 0.1f),
            floatArrayOf(0.0f, 0.0f, 0.0f, -0.2f, 0.1f, -0.1f, 0.1f, 0.0f, -0.1f, 0.2f, 0.0f),
            floatArrayOf(0.0f, 0.0f, 0.1f, 0.0f, 0.1f, 0.0f, 0.0f, 0.1f, 0.0f, 0.0f, 0.0f, 0.0f),
            floatArrayOf(
                0.0f,
                0.0f,
                0.0f,
                -0.1f,
                0.1f,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                -0.1f
            ),
        )

        // Normalisasi Schmidt hanya bergantung pada derajat model.
        val schmidt = Array(G_COEFF.size + 1) { FloatArray(it + 1) }.apply {
            this[0][0] = 1f
            for (n in 1 until size) {
                this[n][0] = this[n - 1][0] * (2 * n - 1) / n
                for (m in 1..n) {
                    val rasio = (n - m + 1) * (if (m == 1) 2 else 1) / (n + m).toFloat()
                    this[n][m] = this[n][m - 1] * sqrt(rasio.toDouble()).toFloat()
                }
            }
        }
    }

    init {
        val lintangRad = radian(lintang.coerceIn(-90f + 1e-5f, 90f - 1e-5f).toDouble())
        val bujurRad = radian(bujur.toDouble()).toFloat()
        val tinggiKm = tinggiMeter / 1000f
        val a2 = SUMBU_MAYOR * SUMBU_MAYOR
        val b2 = SUMBU_MINOR * SUMBU_MINOR
        val c = cos(lintangRad).toFloat()
        val s = sin(lintangRad).toFloat()
        val a = a2 * c * c + b2 * s * s
        val akar = sqrt(a.toDouble()).toFloat()
        val tangen = (s / c) * (akar * tinggiKm + b2) / (akar * tinggiKm + a2)
        val lintangPusat = atan(tangen.toDouble()).toFloat()
        val radiusKuadrat = tinggiKm * tinggiKm + 2 * tinggiKm * akar +
                (a2 * a2 * c * c + b2 * b2 * s * s) / a
        val radius = sqrt(radiusKuadrat.toDouble()).toFloat()

        val jumlah = G_COEFF.size
        val pangkatRadius = FloatArray(jumlah + 2)
        pangkatRadius[0] = 1f
        pangkatRadius[1] = JARI_JARI / radius
        for (i in 2 until pangkatRadius.size) {
            pangkatRadius[i] = pangkatRadius[i - 1] * pangkatRadius[1]
        }
        val sinus = FloatArray(jumlah)
        val kosinus = FloatArray(jumlah)
        kosinus[0] = 1f
        sinus[1] = sin(bujurRad.toDouble()).toFloat()
        kosinus[1] = cos(bujurRad.toDouble()).toFloat()
        for (m in 2 until jumlah) {
            val x = m / 2
            sinus[m] = sinus[m - x] * kosinus[x] + kosinus[m - x] * sinus[x]
            kosinus[m] = kosinus[m - x] * kosinus[x] - sinus[m - x] * sinus[x]
        }

        // Fungsi Legendre dan turunannya terhadap sudut dari kutub.
        val theta = (PI / 2.0 - lintangPusat).toFloat().toDouble()
        val ct = cos(theta).toFloat()
        val st = sin(theta).toFloat()
        val p = Array(jumlah) { FloatArray(it + 1) }
        val turunan = Array(jumlah) { FloatArray(it + 1) }
        p[0][0] = 1f
        val tahun = (waktuMilis - AWAL_MODEL) / (365f * 24f * 60f * 60f * 1000f)
        val inversKosinus = 1f / cos(lintangPusat.toDouble()).toFloat()
        var utara = 0f
        var timur = 0f
        var bawah = 0f
        for (n in 1 until jumlah) {
            for (m in 0..n) {
                when {
                    n == m -> {
                        p[n][m] = st * p[n - 1][m - 1]
                        turunan[n][m] = ct * p[n - 1][m - 1] + st * turunan[n - 1][m - 1]
                    }

                    n == 1 || m == n - 1 -> {
                        p[n][m] = ct * p[n - 1][m]
                        turunan[n][m] = -st * p[n - 1][m] + ct * turunan[n - 1][m]
                    }

                    else -> {
                        val k = ((n - 1) * (n - 1) - m * m) / ((2 * n - 1) * (2 * n - 3)).toFloat()
                        p[n][m] = ct * p[n - 1][m] - k * p[n - 2][m]
                        turunan[n][m] =
                            -st * p[n - 1][m] + ct * turunan[n - 1][m] - k * turunan[n - 2][m]
                    }
                }
                val g = G_COEFF[n][m] + tahun * DELTA_G[n][m]
                val h = H_COEFF[n][m] + tahun * DELTA_H[n][m]
                val v = g * kosinus[m] + h * sinus[m]
                utara += pangkatRadius[n + 2] * v * turunan[n][m] * schmidt[n][m]
                timur += pangkatRadius[n + 2] * m * (g * sinus[m] - h * kosinus[m]) *
                        p[n][m] * schmidt[n][m] * inversKosinus
                bawah -= (n + 1) * pangkatRadius[n + 2] * v * p[n][m] * schmidt[n][m]
            }
        }
        val selisih = lintangRad - lintangPusat
        val utaraGeodetik = (utara * cos(selisih) + bawah * sin(selisih)).toFloat()
        declination = derajat(atan2(timur.toDouble(), utaraGeodetik.toDouble())).toFloat()
    }
}