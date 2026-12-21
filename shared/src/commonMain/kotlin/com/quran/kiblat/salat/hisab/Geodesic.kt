package com.quran.kiblat.salat.hisab

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.ulp
import kotlin.math.withSign

/** Azimut invers Karney pada elipsoid WGS84, dengan titik tujuan tetap di Ka’bah. */
object Geodesic {
    private const val F = 0.0033528106647474805
    private const val ONE_MINUS_F = 0.9966471893352525
    private const val KAABA_LAMBDA2 = 39.8262
    private const val SIN_BETA_2 = -0.36418108372878055
    private const val COS_BETA_2 = 0.931328158198887
    private val C3_POLY_COEFFS = doubleArrayOf(
        0.0234375, 0.03908873781853724, 0.04695366939653196, 0.12499964752736174,
        0.24958019490340408, 0.01953125, 0.02345061890926862, 0.046822392185686165,
        0.062342661206936094, 0.013671875, 0.023393770302437927, 0.025963026642854565,
        0.013671875, 0.01362595881755982, 0.008203125
    )
    private val LAMBDA_POLY_COEFFS = doubleArrayOf(
        -0.0234375, -0.046927475637074494, -0.06281503005876607,
        -0.2502088451303832, -0.49916038980680816, 1.0
    )
    private val A1_POLY_COEFFS = doubleArrayOf(1.0, 4.0, 64.0, 0.0, 256.0)
    private val C1_POLY_COEFFS = doubleArrayOf(
        -1.0, 6.0, -16.0, 32.0,
        -9.0, 64.0, -128.0, 2048.0,
        9.0, -16.0, 768.0,
        3.0, -5.0, 512.0,
        -7.0, 1280.0,
        -7.0, 2048.0
    )

    fun determineIndonesianQiblaDirection(
        latitude1Phi1: Double,
        longitude1lambda1: Double
    ): Double {
        if (latitude1Phi1 !in -11.0..6.1 || longitude1lambda1 !in 95.0..142.0) return Double.NaN
        val seriC1 = DoubleArray(7)
        val seriC3 = DoubleArray(6)
        val lambda12 = longitude1lambda1 - KAABA_LAMBDA2
        val sinCosLambda12 = sinCos(lambda12)
        val sinCosPhi1 = sinCos(-latitude1Phi1)
        val beta1_magnitude = hypot(ONE_MINUS_F * sinCosPhi1.first, sinCosPhi1.second)
        val sin_beta1 = ONE_MINUS_F * sinCosPhi1.first / beta1_magnitude
        val cos_beta1 = sinCosPhi1.second / beta1_magnitude
        val sin_beta_diff = sin_beta1 * COS_BETA_2 - cos_beta1 * SIN_BETA_2
        var sin_alpha1 = cos_beta1 * sinCosLambda12.first
        var cos_alpha1 = sin_beta_diff + cos_beta1 * SIN_BETA_2 * sinCosLambda12.first *
                sinCosLambda12.first / (1 + sinCosLambda12.second)
        var sin_alpha2 = Double.NaN
        var cos_alpha2 = Double.NaN
        var converged = false
        var lambda_residual = 0.0

        // Iterasi Newton pada selisih bujur di bola bantu Karney.
        do {
            val sin_alpha0 = sin_alpha1 * COS_BETA_2
            val cos_alpha0 = hypot(cos_alpha1, sin_alpha1 * SIN_BETA_2)
            val sin_omega1 = sin_alpha0 * SIN_BETA_2
            val cos_omega1 = cos_alpha1 * COS_BETA_2
            val sigma1_magnitude = hypot(SIN_BETA_2, cos_omega1)
            val sin_sigma1 = SIN_BETA_2 / sigma1_magnitude
            val cos_sigma1 = cos_omega1 / sigma1_magnitude
            sin_alpha2 = sin_alpha0 / cos_beta1
            cos_alpha2 = sqrt(
                cos_alpha1 * COS_BETA_2 * cos_alpha1 * COS_BETA_2 +
                        (SIN_BETA_2 - sin_beta1) * (SIN_BETA_2 + sin_beta1)
            ) / cos_beta1
            val sin_omega2 = sin_alpha0 * sin_beta1
            val cos_omega2 = cos_alpha2 * cos_beta1
            val sigma2_magnitude = hypot(sin_beta1, cos_omega2)
            val sin_sigma2 = sin_beta1 / sigma2_magnitude
            val cos_sigma2 = cos_omega2 / sigma2_magnitude
            val sigma12 = atan2(
                cos_sigma1 * sin_sigma2 - sin_sigma1 * cos_sigma2,
                cos_sigma1 * cos_sigma2 + sin_sigma1 * sin_sigma2
            )
            val sin_omega12 = cos_omega1 * sin_omega2 - sin_omega1 * cos_omega2
            val cos_omega12 = cos_omega1 * cos_omega2 + sin_omega1 * sin_omega2
            val kSquared = cos_alpha0 * cos_alpha0 * F * (2.0 - F) /
                    (ONE_MINUS_F * ONE_MINUS_F)
            var epsilon = kSquared / (2.0 * (1.0 + sqrt(1.0 + kSquared)) + kSquared)

            // Koefisien deret C3 dan C1 dihitung dengan skema Horner.
            var multiplier = 1.0
            var offset = 0
            for (degree in 1 until 6) {
                val remainingTerms = 6 - degree - 1
                multiplier *= epsilon
                var c3Degree = remainingTerms
                var c3StartIndex = offset
                var y = C3_POLY_COEFFS[c3StartIndex++]
                while (--c3Degree >= 0) {
                    y = y * epsilon + C3_POLY_COEFFS[c3StartIndex++]
                }
                seriC3[degree] = multiplier * y
                offset += remainingTerms + 1
            }
            var lambdaDegree = 5
            var lambdaStartIndex = 0
            var y_lambda = LAMBDA_POLY_COEFFS[lambdaStartIndex++]
            while (--lambdaDegree >= 0) {
                y_lambda = y_lambda * epsilon + LAMBDA_POLY_COEFFS[lambdaStartIndex++]
            }
            lambda_residual = atan2(
                sin_omega12 * sinCosLambda12.second - cos_omega12 * sinCosLambda12.first,
                cos_omega12 * sinCosLambda12.second + sin_omega12 * sinCosLambda12.first
            ) - F * y_lambda * sin_alpha0 *
                    (sigma12 + sinCosSeries(sin_sigma2, cos_sigma2, seriC3) -
                            sinCosSeries(sin_sigma1, cos_sigma1, seriC3))
            var a1Degree = 3
            var a1StartIndex = 0
            var y_a1 = A1_POLY_COEFFS[a1StartIndex++]
            while (--a1Degree >= 0) {
                y_a1 = y_a1 * epsilon * epsilon + A1_POLY_COEFFS[a1StartIndex++]
            }
            var A1 = (y_a1 / A1_POLY_COEFFS[4] + epsilon) / (1 - epsilon)
            var c1Offset = 0
            for (degree in 1..6) {
                val remainingTerms = (6 - degree) / 2
                var c1Degree = 3
                var c1StartIndex = 0
                var yC1 = C1_POLY_COEFFS[c1StartIndex++]
                while (--c1Degree >= 0) {
                    yC1 = yC1 * epsilon * epsilon + C1_POLY_COEFFS[c1StartIndex++]
                }
                seriC1[degree] = epsilon * yC1 / C1_POLY_COEFFS[c1Offset + remainingTerms + 1]
                c1Offset += remainingTerms + 2
                epsilon *= epsilon
            }
            A1++
            var dlambda_dalpha1 = A1 * (sigma12 +
                    sinCosSeries(sin_sigma2, cos_sigma2, seriC1) -
                    sinCosSeries(sin_sigma1, cos_sigma1, seriC1))
            dlambda_dalpha1 *= ONE_MINUS_F / (cos_alpha2 * cos_beta1)
            converged = abs(lambda_residual) < 1.0.ulp
            if (!converged) {
                val delta_alpha1 = -lambda_residual / dlambda_dalpha1
                val sinDeltaAlpha1 = sin(delta_alpha1)
                val cosDeltaAlpha1 = cos(delta_alpha1)
                val new_cos = cos_alpha1 * cosDeltaAlpha1 - sin_alpha1 * sinDeltaAlpha1
                val new_sin = sin_alpha1 * cosDeltaAlpha1 + cos_alpha1 * sinDeltaAlpha1
                val alpha1_magnitude = hypot(new_sin, new_cos)
                sin_alpha1 = new_sin / alpha1_magnitude
                cos_alpha1 = new_cos / alpha1_magnitude
            }
        } while (!converged)
        val temp = cos_alpha2
        cos_alpha2 = sin_alpha2
        sin_alpha2 = temp
        return 270.0 + atan2(sin_alpha2, cos_alpha2) * 180.0 / PI
    }

    private fun sinCos(degrees: Double): Pair<Double, Double> {
        var degreesMod = degrees % 360.0
        val quadrant = (degreesMod / 90.0).roundToInt()
        degreesMod -= 90.0 * quadrant
        val radians = degreesMod * PI / 180.0
        val sinus = when (quadrant and 3) {
            0 -> sin(radians)
            1 -> cos(radians)
            else -> 0.0
        }
        val cosinus = when (quadrant and 3) {
            0 -> cos(radians)
            1 -> -sin(radians)
            else -> 0.0
        }
        return Pair(if (sinus == 0.0) sinus.withSign(degrees) else sinus, cosinus)
    }

    private fun sinCosSeries(
        sinValue: Double,
        cosValue: Double,
        coefficients: DoubleArray
    ): Double {
        var index = coefficients.size
        var order = index - 1
        val ar = 2.0 * (cosValue - sinValue) * (cosValue + sinValue)
        var evenTerm = if ((order and 1) != 0) coefficients[--index] else 0.0
        var oddTerm = 0.0
        order /= 2
        while (order-- > 0) {
            oddTerm = ar * evenTerm - oddTerm + coefficients[--index]
            evenTerm = ar * oddTerm - evenTerm + coefficients[--index]
        }
        return 2.0 * sinValue * cosValue * evenTerm
    }
}