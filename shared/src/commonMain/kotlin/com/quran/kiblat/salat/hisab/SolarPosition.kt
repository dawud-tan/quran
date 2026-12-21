package com.quran.kiblat.salat.hisab

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/** Port SPA NREL (I. Reda dan A. Andreas, 2004) dari implementasi Java dawud_tan. */
internal object SolarPosition {
    const val DELTA_T = 69.2
    private const val SUN_RADIUS = 0.266666666666667

    private val SUKU2_L = arrayOf(
        arrayOf(
            doubleArrayOf(175347046.0, 0.0, 0.0),
            doubleArrayOf(3341656.0, 4.6692568, 6283.07585),
            doubleArrayOf(34894.0, 4.6261, 12566.1517),
            doubleArrayOf(3497.0, 2.7441, 5753.3849),
            doubleArrayOf(3418.0, 2.8289, 3.5231),
            doubleArrayOf(3136.0, 3.6277, 77713.7715),
            doubleArrayOf(2676.0, 4.4181, 7860.4194),
            doubleArrayOf(2343.0, 6.1352, 3930.2097),
            doubleArrayOf(1324.0, 0.7425, 11506.7698),
            doubleArrayOf(1273.0, 2.0371, 529.691),
            doubleArrayOf(1199.0, 1.1096, 1577.3435),
            doubleArrayOf(990.0, 5.233, 5884.927),
            doubleArrayOf(902.0, 2.045, 26.298),
            doubleArrayOf(857.0, 3.508, 398.149),
            doubleArrayOf(780.0, 1.179, 5223.694),
            doubleArrayOf(753.0, 2.533, 5507.553),
            doubleArrayOf(505.0, 4.583, 18849.228),
            doubleArrayOf(492.0, 4.205, 775.523),
            doubleArrayOf(357.0, 2.92, 0.067),
            doubleArrayOf(317.0, 5.849, 11790.629),
            doubleArrayOf(284.0, 1.899, 796.298),
            doubleArrayOf(271.0, 0.315, 10977.079),
            doubleArrayOf(243.0, 0.345, 5486.778),
            doubleArrayOf(206.0, 4.806, 2544.314),
            doubleArrayOf(205.0, 1.869, 5573.143),
            doubleArrayOf(202.0, 2.458, 6069.777),
            doubleArrayOf(156.0, 0.833, 213.299),
            doubleArrayOf(132.0, 3.411, 2942.463),
            doubleArrayOf(126.0, 1.083, 20.775),
            doubleArrayOf(115.0, 0.645, 0.98),
            doubleArrayOf(103.0, 0.636, 4694.003),
            doubleArrayOf(102.0, 0.976, 15720.839),
            doubleArrayOf(102.0, 4.267, 7.114),
            doubleArrayOf(99.0, 6.21, 2146.17),
            doubleArrayOf(98.0, 0.68, 155.42),
            doubleArrayOf(86.0, 5.98, 161000.69),
            doubleArrayOf(85.0, 1.3, 6275.96),
            doubleArrayOf(85.0, 3.67, 71430.7),
            doubleArrayOf(80.0, 1.81, 17260.15),
            doubleArrayOf(79.0, 3.04, 12036.46),
            doubleArrayOf(75.0, 1.76, 5088.63),
            doubleArrayOf(74.0, 3.5, 3154.69),
            doubleArrayOf(74.0, 4.68, 801.82),
            doubleArrayOf(70.0, 0.83, 9437.76),
            doubleArrayOf(62.0, 3.98, 8827.39),
            doubleArrayOf(61.0, 1.82, 7084.9),
            doubleArrayOf(57.0, 2.78, 6286.6),
            doubleArrayOf(56.0, 4.39, 14143.5),
            doubleArrayOf(56.0, 3.47, 6279.55),
            doubleArrayOf(52.0, 0.19, 12139.55),
            doubleArrayOf(52.0, 1.33, 1748.02),
            doubleArrayOf(51.0, 0.28, 5856.48),
            doubleArrayOf(49.0, 0.49, 1194.45),
            doubleArrayOf(41.0, 5.37, 8429.24),
            doubleArrayOf(41.0, 2.4, 19651.05),
            doubleArrayOf(39.0, 6.17, 10447.39),
            doubleArrayOf(37.0, 6.04, 10213.29),
            doubleArrayOf(37.0, 2.57, 1059.38),
            doubleArrayOf(36.0, 1.71, 2352.87),
            doubleArrayOf(36.0, 1.78, 6812.77),
            doubleArrayOf(33.0, 0.59, 17789.85),
            doubleArrayOf(30.0, 0.44, 83996.85),
            doubleArrayOf(30.0, 2.74, 1349.87),
            doubleArrayOf(25.0, 3.16, 4690.48),
        ),
        arrayOf(
            doubleArrayOf(628331966747.0, 0.0, 0.0),
            doubleArrayOf(206059.0, 2.678235, 6283.07585),
            doubleArrayOf(4303.0, 2.6351, 12566.1517),
            doubleArrayOf(425.0, 1.59, 3.523),
            doubleArrayOf(119.0, 5.796, 26.298),
            doubleArrayOf(109.0, 2.966, 1577.344),
            doubleArrayOf(93.0, 2.59, 18849.23),
            doubleArrayOf(72.0, 1.14, 529.69),
            doubleArrayOf(68.0, 1.87, 398.15),
            doubleArrayOf(67.0, 4.41, 5507.55),
            doubleArrayOf(59.0, 2.89, 5223.69),
            doubleArrayOf(56.0, 2.17, 155.42),
            doubleArrayOf(45.0, 0.4, 796.3),
            doubleArrayOf(36.0, 0.47, 775.52),
            doubleArrayOf(29.0, 2.65, 7.11),
            doubleArrayOf(21.0, 5.34, 0.98),
            doubleArrayOf(19.0, 1.85, 5486.78),
            doubleArrayOf(19.0, 4.97, 213.3),
            doubleArrayOf(17.0, 2.99, 6275.96),
            doubleArrayOf(16.0, 0.03, 2544.31),
            doubleArrayOf(16.0, 1.43, 2146.17),
            doubleArrayOf(15.0, 1.21, 10977.08),
            doubleArrayOf(12.0, 2.83, 1748.02),
            doubleArrayOf(12.0, 3.26, 5088.63),
            doubleArrayOf(12.0, 5.27, 1194.45),
            doubleArrayOf(12.0, 2.08, 4694.0),
            doubleArrayOf(11.0, 0.77, 553.57),
            doubleArrayOf(10.0, 1.3, 6286.6),
            doubleArrayOf(10.0, 4.24, 1349.87),
            doubleArrayOf(9.0, 2.7, 242.73),
            doubleArrayOf(9.0, 5.64, 951.72),
            doubleArrayOf(8.0, 5.3, 2352.87),
            doubleArrayOf(6.0, 2.65, 9437.76),
            doubleArrayOf(6.0, 4.67, 4690.48),
        ),
        arrayOf(
            doubleArrayOf(52919.0, 0.0, 0.0),
            doubleArrayOf(8720.0, 1.0721, 6283.0758),
            doubleArrayOf(309.0, 0.867, 12566.152),
            doubleArrayOf(27.0, 0.05, 3.52),
            doubleArrayOf(16.0, 5.19, 26.3),
            doubleArrayOf(16.0, 3.68, 155.42),
            doubleArrayOf(10.0, 0.76, 18849.23),
            doubleArrayOf(9.0, 2.06, 77713.77),
            doubleArrayOf(7.0, 0.83, 775.52),
            doubleArrayOf(5.0, 4.66, 1577.34),
            doubleArrayOf(4.0, 1.03, 7.11),
            doubleArrayOf(4.0, 3.44, 5573.14),
            doubleArrayOf(3.0, 5.14, 796.3),
            doubleArrayOf(3.0, 6.05, 5507.55),
            doubleArrayOf(3.0, 1.19, 242.73),
            doubleArrayOf(3.0, 6.12, 529.69),
            doubleArrayOf(3.0, 0.31, 398.15),
            doubleArrayOf(3.0, 2.28, 553.57),
            doubleArrayOf(2.0, 4.38, 5223.69),
            doubleArrayOf(2.0, 3.75, 0.98),
        ),
        arrayOf(
            doubleArrayOf(289.0, 5.844, 6283.076),
            doubleArrayOf(35.0, 0.0, 0.0),
            doubleArrayOf(17.0, 5.49, 12566.15),
            doubleArrayOf(3.0, 5.2, 155.42),
            doubleArrayOf(1.0, 4.72, 3.52),
            doubleArrayOf(1.0, 5.3, 18849.23),
            doubleArrayOf(1.0, 5.97, 242.73),
        ),
        arrayOf(
            doubleArrayOf(114.0, 3.142, 0.0),
            doubleArrayOf(8.0, 4.13, 6283.08),
            doubleArrayOf(1.0, 3.84, 12566.15),
        ),
        arrayOf(
            doubleArrayOf(1.0, 3.14, 0.0),
        ),
    )

    private val SUKU2_B = arrayOf(
        arrayOf(
            doubleArrayOf(280.0, 3.199, 84334.662),
            doubleArrayOf(102.0, 5.422, 5507.553),
            doubleArrayOf(80.0, 3.88, 5223.69),
            doubleArrayOf(44.0, 3.7, 2352.87),
            doubleArrayOf(32.0, 4.0, 1577.34),
        ),
        arrayOf(
            doubleArrayOf(9.0, 3.9, 5507.55),
            doubleArrayOf(6.0, 1.73, 5223.69),
        ),
    )

    private val SUKU2_R = arrayOf(
        arrayOf(
            doubleArrayOf(100013989.0, 0.0, 0.0),
            doubleArrayOf(1670700.0, 3.0984635, 6283.07585),
            doubleArrayOf(13956.0, 3.05525, 12566.1517),
            doubleArrayOf(3084.0, 5.1985, 77713.7715),
            doubleArrayOf(1628.0, 1.1739, 5753.3849),
            doubleArrayOf(1576.0, 2.8469, 7860.4194),
            doubleArrayOf(925.0, 5.453, 11506.77),
            doubleArrayOf(542.0, 4.564, 3930.21),
            doubleArrayOf(472.0, 3.661, 5884.927),
            doubleArrayOf(346.0, 0.964, 5507.553),
            doubleArrayOf(329.0, 5.9, 5223.694),
            doubleArrayOf(307.0, 0.299, 5573.143),
            doubleArrayOf(243.0, 4.273, 11790.629),
            doubleArrayOf(212.0, 5.847, 1577.344),
            doubleArrayOf(186.0, 5.022, 10977.079),
            doubleArrayOf(175.0, 3.012, 18849.228),
            doubleArrayOf(110.0, 5.055, 5486.778),
            doubleArrayOf(98.0, 0.89, 6069.78),
            doubleArrayOf(86.0, 5.69, 15720.84),
            doubleArrayOf(86.0, 1.27, 161000.69),
            doubleArrayOf(65.0, 0.27, 17260.15),
            doubleArrayOf(63.0, 0.92, 529.69),
            doubleArrayOf(57.0, 2.01, 83996.85),
            doubleArrayOf(56.0, 5.24, 71430.7),
            doubleArrayOf(49.0, 3.25, 2544.31),
            doubleArrayOf(47.0, 2.58, 775.52),
            doubleArrayOf(45.0, 5.54, 9437.76),
            doubleArrayOf(43.0, 6.01, 6275.96),
            doubleArrayOf(39.0, 5.36, 4694.0),
            doubleArrayOf(38.0, 2.39, 8827.39),
            doubleArrayOf(37.0, 0.83, 19651.05),
            doubleArrayOf(37.0, 4.9, 12139.55),
            doubleArrayOf(36.0, 1.67, 12036.46),
            doubleArrayOf(35.0, 1.84, 2942.46),
            doubleArrayOf(33.0, 0.24, 7084.9),
            doubleArrayOf(32.0, 0.18, 5088.63),
            doubleArrayOf(32.0, 1.78, 398.15),
            doubleArrayOf(28.0, 1.21, 6286.6),
            doubleArrayOf(28.0, 1.9, 6279.55),
            doubleArrayOf(26.0, 4.59, 10447.39),
        ),
        arrayOf(
            doubleArrayOf(103019.0, 1.10749, 6283.07585),
            doubleArrayOf(1721.0, 1.0644, 12566.1517),
            doubleArrayOf(702.0, 3.142, 0.0),
            doubleArrayOf(32.0, 1.02, 18849.23),
            doubleArrayOf(31.0, 2.84, 5507.55),
            doubleArrayOf(25.0, 1.32, 5223.69),
            doubleArrayOf(18.0, 1.42, 1577.34),
            doubleArrayOf(10.0, 5.91, 10977.08),
            doubleArrayOf(9.0, 1.42, 6275.96),
            doubleArrayOf(9.0, 0.27, 5486.78),
        ),
        arrayOf(
            doubleArrayOf(4359.0, 5.7846, 6283.0758),
            doubleArrayOf(124.0, 5.579, 12566.152),
            doubleArrayOf(12.0, 3.14, 0.0),
            doubleArrayOf(9.0, 3.63, 77713.77),
            doubleArrayOf(6.0, 1.87, 5573.14),
            doubleArrayOf(3.0, 5.47, 18849.23),
        ),
        arrayOf(
            doubleArrayOf(145.0, 4.273, 6283.076),
            doubleArrayOf(7.0, 3.92, 12566.15),
        ),
        arrayOf(
            doubleArrayOf(4.0, 2.56, 6283.08),
        ),
    )

    private val SUKU2_Y = arrayOf(
        intArrayOf(0, 0, 0, 0, 1),
        intArrayOf(-2, 0, 0, 2, 2),
        intArrayOf(0, 0, 0, 2, 2),
        intArrayOf(0, 0, 0, 0, 2),
        intArrayOf(0, 1, 0, 0, 0),
        intArrayOf(0, 0, 1, 0, 0),
        intArrayOf(-2, 1, 0, 2, 2),
        intArrayOf(0, 0, 0, 2, 1),
        intArrayOf(0, 0, 1, 2, 2),
        intArrayOf(-2, -1, 0, 2, 2),
        intArrayOf(-2, 0, 1, 0, 0),
        intArrayOf(-2, 0, 0, 2, 1),
        intArrayOf(0, 0, -1, 2, 2),
        intArrayOf(2, 0, 0, 0, 0),
        intArrayOf(0, 0, 1, 0, 1),
        intArrayOf(2, 0, -1, 2, 2),
        intArrayOf(0, 0, -1, 0, 1),
        intArrayOf(0, 0, 1, 2, 1),
        intArrayOf(-2, 0, 2, 0, 0),
        intArrayOf(0, 0, -2, 2, 1),
        intArrayOf(2, 0, 0, 2, 2),
        intArrayOf(0, 0, 2, 2, 2),
        intArrayOf(0, 0, 2, 0, 0),
        intArrayOf(-2, 0, 1, 2, 2),
        intArrayOf(0, 0, 0, 2, 0),
        intArrayOf(-2, 0, 0, 2, 0),
        intArrayOf(0, 0, -1, 2, 1),
        intArrayOf(0, 2, 0, 0, 0),
        intArrayOf(2, 0, -1, 0, 1),
        intArrayOf(-2, 2, 0, 2, 2),
        intArrayOf(0, 1, 0, 0, 1),
        intArrayOf(-2, 0, 1, 0, 1),
        intArrayOf(0, -1, 0, 0, 1),
        intArrayOf(0, 0, 2, -2, 0),
        intArrayOf(2, 0, -1, 2, 1),
        intArrayOf(2, 0, 1, 2, 2),
        intArrayOf(0, 1, 0, 2, 2),
        intArrayOf(-2, 1, 1, 0, 0),
        intArrayOf(0, -1, 0, 2, 2),
        intArrayOf(2, 0, 0, 2, 1),
        intArrayOf(2, 0, 1, 0, 0),
        intArrayOf(-2, 0, 2, 2, 2),
        intArrayOf(-2, 0, 1, 2, 1),
        intArrayOf(2, 0, -2, 0, 1),
        intArrayOf(2, 0, 0, 0, 1),
        intArrayOf(0, -1, 1, 0, 0),
        intArrayOf(-2, -1, 0, 2, 1),
        intArrayOf(-2, 0, 0, 0, 1),
        intArrayOf(0, 0, 2, 2, 1),
        intArrayOf(-2, 0, 2, 0, 1),
        intArrayOf(-2, 1, 0, 2, 1),
        intArrayOf(0, 0, 1, -2, 0),
        intArrayOf(-1, 0, 1, 0, 0),
        intArrayOf(-2, 1, 0, 0, 0),
        intArrayOf(1, 0, 0, 0, 0),
        intArrayOf(0, 0, 1, 2, 0),
        intArrayOf(0, 0, -2, 2, 2),
        intArrayOf(-1, -1, 1, 0, 0),
        intArrayOf(0, 1, 1, 0, 0),
        intArrayOf(0, -1, 1, 2, 2),
        intArrayOf(2, -1, -1, 2, 2),
        intArrayOf(0, 0, 3, 2, 2),
        intArrayOf(2, -1, 0, 2, 2),
    )

    private val SUKU2_PE = arrayOf(
        doubleArrayOf(-171996.0, -174.2, 92025.0, 8.9),
        doubleArrayOf(-13187.0, -1.6, 5736.0, -3.1),
        doubleArrayOf(-2274.0, -0.2, 977.0, -0.5),
        doubleArrayOf(2062.0, 0.2, -895.0, 0.5),
        doubleArrayOf(1426.0, -3.4, 54.0, -0.1),
        doubleArrayOf(712.0, 0.1, -7.0, 0.0),
        doubleArrayOf(-517.0, 1.2, 224.0, -0.6),
        doubleArrayOf(-386.0, -0.4, 200.0, 0.0),
        doubleArrayOf(-301.0, 0.0, 129.0, -0.1),
        doubleArrayOf(217.0, -0.5, -95.0, 0.3),
        doubleArrayOf(-158.0, 0.0, 0.0, 0.0),
        doubleArrayOf(129.0, 0.1, -70.0, 0.0),
        doubleArrayOf(123.0, 0.0, -53.0, 0.0),
        doubleArrayOf(63.0, 0.0, 0.0, 0.0),
        doubleArrayOf(63.0, 0.1, -33.0, 0.0),
        doubleArrayOf(-59.0, 0.0, 26.0, 0.0),
        doubleArrayOf(-58.0, -0.1, 32.0, 0.0),
        doubleArrayOf(-51.0, 0.0, 27.0, 0.0),
        doubleArrayOf(48.0, 0.0, 0.0, 0.0),
        doubleArrayOf(46.0, 0.0, -24.0, 0.0),
        doubleArrayOf(-38.0, 0.0, 16.0, 0.0),
        doubleArrayOf(-31.0, 0.0, 13.0, 0.0),
        doubleArrayOf(29.0, 0.0, 0.0, 0.0),
        doubleArrayOf(29.0, 0.0, -12.0, 0.0),
        doubleArrayOf(26.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-22.0, 0.0, 0.0, 0.0),
        doubleArrayOf(21.0, 0.0, -10.0, 0.0),
        doubleArrayOf(17.0, -0.1, 0.0, 0.0),
        doubleArrayOf(16.0, 0.0, -8.0, 0.0),
        doubleArrayOf(-16.0, 0.1, 7.0, 0.0),
        doubleArrayOf(-15.0, 0.0, 9.0, 0.0),
        doubleArrayOf(-13.0, 0.0, 7.0, 0.0),
        doubleArrayOf(-12.0, 0.0, 6.0, 0.0),
        doubleArrayOf(11.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-10.0, 0.0, 5.0, 0.0),
        doubleArrayOf(-8.0, 0.0, 3.0, 0.0),
        doubleArrayOf(7.0, 0.0, -3.0, 0.0),
        doubleArrayOf(-7.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-7.0, 0.0, 3.0, 0.0),
        doubleArrayOf(-7.0, 0.0, 3.0, 0.0),
        doubleArrayOf(6.0, 0.0, 0.0, 0.0),
        doubleArrayOf(6.0, 0.0, -3.0, 0.0),
        doubleArrayOf(6.0, 0.0, -3.0, 0.0),
        doubleArrayOf(-6.0, 0.0, 3.0, 0.0),
        doubleArrayOf(-6.0, 0.0, 3.0, 0.0),
        doubleArrayOf(5.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-5.0, 0.0, 3.0, 0.0),
        doubleArrayOf(-5.0, 0.0, 3.0, 0.0),
        doubleArrayOf(-5.0, 0.0, 3.0, 0.0),
        doubleArrayOf(4.0, 0.0, 0.0, 0.0),
        doubleArrayOf(4.0, 0.0, 0.0, 0.0),
        doubleArrayOf(4.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-4.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-4.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-4.0, 0.0, 0.0, 0.0),
        doubleArrayOf(3.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-3.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-3.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-3.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-3.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-3.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-3.0, 0.0, 0.0, 0.0),
        doubleArrayOf(-3.0, 0.0, 0.0, 0.0),
    )

    fun limitDegrees(degrees: Double): Double {
        val putaran = degrees / 360.0
        var limited = 360.0 * (putaran - floor(putaran))
        if (limited < 0) {
            limited += 360.0
        }

        return limited
    }

    fun limitDegrees180pm(degrees: Double): Double {
        val putaran = degrees / 360.0
        var limited = 360.0 * (putaran - floor(putaran))
        if (limited < -180.0) {
            limited += 360.0
        } else if (limited > 180.0) {
            limited -= 360.0
        }

        return limited
    }

    fun limitDegrees180(degrees: Double): Double {
        val putaran = degrees / 180.0
        var limited = 180.0 * (putaran - floor(putaran))
        if (limited < 0) {
            limited += 180.0
        }

        return limited
    }

    fun limitZero2one(value: Double): Double {
        var limited = value - floor(value)
        if (limited < 0) {
            limited += 1.0
        }

        return limited
    }

    fun limitMinutes(minutes: Double): Double {
        var limited = minutes

        if (limited < -20.0) {
            limited += 1440.0
        } else if (limited > 20.0) {
            limited -= 1440.0
        }

        return limited
    }

    fun dayfracToLocalHr(dayfrac: Double, timezone: Double): Double {
        return 24.0 * limitZero2one(dayfrac + timezone / 24.0)
    }

    fun thirdOrderPolynomial(a: Double, b: Double, c: Double, d: Double, x: Double): Double {
        return ((a * x + b) * x + c) * x + d
    }

    fun validateInputs(spa: SPAData): Int {
        if (spa.year < -2000 || spa.year > 6000) {
            return 1
        }
        if (spa.month !in 1..12) {
            return 2
        }
        if (spa.day !in 1..31) {
            return 3
        }
        if (spa.hour !in 0..24) {
            return 4
        }
        if (spa.minute !in 0..59) {
            return 5
        }
        if (spa.second !in 0.0..<60.0) {
            return 6
        }
        if (spa.pressure !in 0.0..5000.0) {
            return 12
        }
        if (spa.temperature <= -273 || spa.temperature > 6000) {
            return 13
        }
        if (spa.delta_ut1 < -1 || spa.delta_ut1 >= 1) {
            return 17
        }
        if (spa.hour == 24 && spa.minute > 0) {
            return 5
        }
        if (spa.hour == 24 && spa.second > 0) {
            return 6
        }

        if (abs(spa.delta_t) > 8000) {
            return 7
        }
        if (abs(spa.timezone) > 18) {
            return 8
        }
        if (abs(spa.longitude) > 180) {
            return 9
        }
        if (abs(spa.latitude) > 90) {
            return 10
        }
        if (abs(spa.atmos_refract) > 5) {
            return 16
        }
        if (spa.elevation < -6500000) {
            return 11
        }

        if (spa.function == SPA.SPA_ZA_INC || spa.function == SPA.SPA_ALL) {
            if (abs(spa.slope) > 360) {
                return 14
            }
            if (abs(spa.azm_rotation) > 360) {
                return 15
            }
        }

        return 0
    }

    fun julianDay(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Double,
        dut1: Double,
        tz: Double
    ): Double {
        val pecahan = day + (hour - tz + (minute + (second + dut1) / 60.0) / 60.0) / 24.0
        val tahun = if (month < 3) year - 1 else year
        val bulan = if (month < 3) month + 12 else month
        var jd =
            (365.25 * (tahun + 4716.0)).toInt() + (30.6001 * (bulan + 1)).toInt() + pecahan - 1524.5
        if (jd > 2299160.0) {
            val abad = (tahun / 100.0).toInt()
            jd += 2 - abad + abad / 4
        }
        return jd
    }

    fun julianCentury(jd: Double): Double {
        return (jd - 2451545.0) / 36525.0
    }

    fun julianEphemerisDay(jd: Double, delta_t: Double): Double {
        return jd + delta_t / 86400.0
    }

    fun julianEphemerisCentury(jde: Double): Double {
        return (jde - 2451545.0) / 36525.0
    }

    fun julianEphemerisMillennium(jce: Double): Double {
        return (jce / 10.0)
    }

    private fun earthValues(tabel: Array<Array<DoubleArray>>, jme: Double): Double {
        var jumlah = 0.0
        for (i in tabel.indices) {
            var suku = 0.0
            for ([a, b, c] in tabel[i]) suku += a * cos(b + c * jme)
            jumlah += suku * jme.pow(i.toDouble())
        }
        return jumlah / 1.0e8
    }

    fun earthHeliocentricLongitude(jme: Double) = limitDegrees(derajat(earthValues(SUKU2_L, jme)))
    fun earthHeliocentricLatitude(jme: Double) = derajat(earthValues(SUKU2_B, jme))
    fun earthRadiusVector(jme: Double) = earthValues(SUKU2_R, jme)

    fun geocentricLongitude(l: Double): Double {
        var theta = l + 180.0

        if (theta >= 360.0) {
            theta -= 360.0
        }

        return theta
    }

    fun geocentricLatitude(b: Double): Double {
        return -b
    }

    fun meanElongationMoonSun(jce: Double): Double {
        return thirdOrderPolynomial(1.0 / 189474.0, -0.0019142, 445267.11148, 297.85036, jce)
    }

    fun meanAnomalySun(jce: Double): Double {
        return thirdOrderPolynomial(-1.0 / 300000.0, -0.0001603, 35999.05034, 357.52772, jce)
    }

    fun meanAnomalyMoon(jce: Double): Double {
        return thirdOrderPolynomial(1.0 / 56250.0, 0.0086972, 477198.867398, 134.96298, jce)
    }

    fun argumentLatitudeMoon(jce: Double): Double {
        return thirdOrderPolynomial(1.0 / 327270.0, -0.0036825, 483202.017538, 93.27191, jce)
    }

    fun ascendingLongitudeMoon(jce: Double): Double {
        return thirdOrderPolynomial(1.0 / 450000.0, 0.0020708, -1934.136261, 125.04452, jce)
    }

    fun xyTermSummation(i: Int, x: DoubleArray): Double {
        var sum = 0.0

        for ([j, element] in x.withIndex()) {
            sum += element * SUKU2_Y[i][j]
        }

        return sum
    }

    fun nutationLongitudeAndObliquity(jce: Double, x: DoubleArray): Pair<Double, Double> {
        var sum_psi = 0.0
        var sum_epsilon = 0.0

        for (i in SUKU2_Y.indices) {
            val xy_term_sum = radian(xyTermSummation(i, x))
            sum_psi += (SUKU2_PE[i][0] + jce * SUKU2_PE[i][1]) * sin(xy_term_sum)
            sum_epsilon += (SUKU2_PE[i][2] + jce * SUKU2_PE[i][3]) * cos(xy_term_sum)
        }

        return Pair(sum_psi / 36000000.0, sum_psi / sum_epsilon / 36000000.0)
    }

    fun eclipticMeanObliquity(jme: Double): Double {
        val u = jme / 10.0

        return 84381.448 + u * (-4680.93 + u * (-1.55 + u * (1999.25 + u * (-51.38 + u * (-249.67 +
                u * (-39.05 + u * (7.12 + u * (27.87 + u * (5.79 + u * 2.45)))))))))
    }

    fun eclipticTrueObliquity(delta_epsilon: Double, epsilon0: Double): Double {
        return delta_epsilon + epsilon0 / 3600.0
    }

    fun aberrationCorrection(r: Double): Double {
        return -20.4898 / (3600.0 * r)
    }

    fun apparentSunLongitude(theta: Double, delta_psi: Double, delta_tau: Double): Double {
        return theta + delta_psi + delta_tau
    }

    fun greenwichMeanSiderealTime(jd: Double, jc: Double): Double {
        return limitDegrees(
            280.46061837 + 360.98564736629 * (jd - 2451545.0) +
                    jc * jc * (0.000387933 - jc / 38710000.0)
        )
    }

    fun greenwichSiderealTime(nu0: Double, delta_psi: Double, epsilon: Double): Double {
        return nu0 + delta_psi * cos(radian(epsilon))
    }

    fun geocentricRightAscension(lamda: Double, epsilon: Double, beta: Double): Double {
        val lamda_rad = radian(lamda)
        val epsilon_rad = radian(epsilon)

        return limitDegrees(
            derajat(
                atan2(
                    sin(lamda_rad) * cos(epsilon_rad) -
                            tan(radian(beta)) * sin(epsilon_rad), cos(lamda_rad)
                )
            )
        )
    }

    fun geocentricDeclination(beta: Double, epsilon: Double, lamda: Double): Double {
        val beta_rad = radian(beta)
        val epsilon_rad = radian(epsilon)

        return derajat(
            asin(
                sin(beta_rad) * cos(epsilon_rad) +
                        cos(beta_rad) * sin(epsilon_rad) * sin(radian(lamda))
            )
        )
    }

    fun observerHourAngle(nu: Double, longitude: Double, alpha_deg: Double): Double {
        return limitDegrees(nu + longitude - alpha_deg)
    }

    fun sunEquatorialHorizontalParallax(r: Double): Double {
        return 8.794 / (3600.0 * r)
    }

    fun rightAscensionParallaxAndTopocentricDec(
        latitude: Double,
        elevation: Double,
        xi: Double,
        h: Double,
        delta: Double
    ): Pair<Double, Double> {

        val lat_rad = radian(latitude)
        val xi_rad = radian(xi)
        val h_rad = radian(h)
        val delta_rad = radian(delta)
        val u = atan(0.99664719 * tan(lat_rad))
        val y = 0.99664719 * sin(u) + elevation * sin(lat_rad) / 6378140.0
        val x = cos(u) + elevation * cos(lat_rad) / 6378140.0

        val delta_alpha_rad = atan2(
            -x * sin(xi_rad) * sin(h_rad),
            cos(delta_rad) - x * sin(xi_rad) * cos(h_rad)
        )

        return Pair(
            derajat(
                atan2(
                    (sin(delta_rad) - y * sin(xi_rad)) * cos(delta_alpha_rad),
                    cos(delta_rad) - x * sin(xi_rad) * cos(h_rad)
                )
            ),
            derajat(delta_alpha_rad)
        )
    }

    fun topocentricRightAscension(alpha_deg: Double, delta_alpha: Double): Double {
        return alpha_deg + delta_alpha
    }

    fun topocentricLocalHourAngle(h: Double, delta_alpha: Double): Double {
        return h - delta_alpha
    }

    fun topocentricElevationAngle(latitude: Double, delta_prime: Double, h_prime: Double): Double {
        val lat_rad = radian(latitude)
        val delta_prime_rad = radian(delta_prime)

        return derajat(
            asin(
                sin(lat_rad) * sin(delta_prime_rad) +
                        cos(lat_rad) * cos(delta_prime_rad) * cos(radian(h_prime))
            )
        )
    }

    fun atmosphericRefractionCorrection(
        pressure: Double,
        temperature: Double,
        atmos_refract: Double,
        e0: Double
    ): Double {
        var del_e = 0.0

        if (e0 >= -1 * (SUN_RADIUS + atmos_refract)) {
            del_e = (pressure / 1010.0) * (283.0 / (273.0 + temperature)) *
                    1.02 / (60.0 * tan(radian(e0 + 10.3 / (e0 + 5.11))))
        }

        return del_e
    }

    fun topocentricElevationAngleCorrected(e0: Double, delta_e: Double): Double {
        return e0 + delta_e
    }

    fun topocentricZenithAngle(e: Double): Double {
        return 90.0 - e
    }

    fun topocentricAzimuthAngleAstro(
        h_prime: Double,
        latitude: Double,
        delta_prime: Double
    ): Double {
        val h_prime_rad = radian(h_prime)
        val lat_rad = radian(latitude)

        return limitDegrees(
            derajat(
                atan2(
                    sin(h_prime_rad),
                    cos(h_prime_rad) * sin(lat_rad) - tan(radian(delta_prime)) * cos(lat_rad)
                )
            )
        )
    }

    fun topocentricAzimuthAngle(azimuth_astro: Double): Double {
        return limitDegrees(azimuth_astro + 180.0)
    }

    fun surfaceIncidenceAngle(
        zenith: Double,
        azimuth_astro: Double,
        azm_rotation: Double,
        slope: Double
    ): Double {
        val zenith_rad = radian(zenith)
        val slope_rad = radian(slope)

        return derajat(
            acos(
                cos(zenith_rad) * cos(slope_rad) +
                        sin(slope_rad) * sin(zenith_rad) * cos(radian(azimuth_astro - azm_rotation))
            )
        )
    }

    fun sunMeanLongitude(jme: Double): Double {
        return limitDegrees(
            280.4664567 + jme * (360007.6982779 + jme * (0.03032028 +
                    jme * (1 / 49931.0 + jme * (-1 / 15300.0 + jme * (-1 / 2000000.0)))))
        )
    }

    fun eot(m: Double, alpha: Double, del_psi: Double, epsilon: Double): Double {
        return limitMinutes(4.0 * (m - 0.0057183 - alpha + del_psi * cos(radian(epsilon))))
    }

    fun approxSunTransitTime(alpha_zero: Double, longitude: Double, nu: Double): Double {
        return (alpha_zero - longitude - nu) / 360.0
    }

    // Kerendahan ufuk / dip of horizon [derajat] untuk pengamat di ketinggian h meter di atas
    // permukaan laut: ufuk terlihat turun, jadi matahari terbit lebih awal dan terbenam
    // lebih lambat.
    //
    // Koefisiennya sengaja disamakan dengan praytimes.org (riseSetAngle di PrayTimes.js),
    // yang memakai 0,833 + 0,0347 * sqrt(h) sebagai sudut terbit/terbenam. Di sini 0,833
    // sudah diwakili SUN_RADIUS + atmos_refract, jadi yang ditambahkan tinggal suku dip-nya.
    // Bandingkan: dip geometri murni = 0,0321 * sqrt(h), dan rumus falak klasik yang sudah
    // memperhitungkan refraksi terestrial = 1,76' * sqrt(h) = 0,0293 * sqrt(h). Selisih
    // ketiganya sekitar setengah menit di ketinggian 800 m.
    // false kalau matahari tidak terbit atau tidak terbenam di tanggal itu (lintang tinggi):
    // calculateEotAndSunRiseTransitSet() mengisi -99999 sebagai penanda, dan nilai itu tidak
    // boleh diteruskan ke LocalTime/penjadwalan
    fun rtsSah(spa: SPAData): Boolean {
        return spa.sunrise > -99998 && spa.sunset > -99998 && spa.suntransit > -99998
    }

    fun dipOfHorizon(elevation: Double): Double {
        if (!(elevation > 0)) { // termasuk NaN dan ketinggian di bawah permukaan laut
            return 0.0
        }
        return 0.0347 * sqrt(elevation)
    }

    fun sunHourAngleAtRiseSet(latitude: Double, delta_zero: Double, h0_prime: Double): Double {
        var h0 = -99999.0
        val latitude_rad = radian(latitude)
        val delta_zero_rad = radian(delta_zero)
        val argument = (sin(radian(h0_prime)) - sin(latitude_rad) * sin(delta_zero_rad)) /
                (cos(latitude_rad) * cos(delta_zero_rad))

        if (abs(argument) <= 1) {
            h0 = limitDegrees180(derajat(acos(argument)))
        }

        return h0
    }

    fun approxSunRiseAndSet(m_rts: DoubleArray, h0: Double) {
        val h0_dfrac = h0 / 360.0

        m_rts[1] = limitZero2one(m_rts[0] - h0_dfrac)
        m_rts[2] = limitZero2one(m_rts[0] + h0_dfrac)
        m_rts[0] = limitZero2one(m_rts[0])
    }

    fun rtsAlphaDeltaPrime(ad: DoubleArray, n: Double): Double {
        var a = ad[1] - ad[0]
        var b = ad[2] - ad[1]

        if (abs(a) >= 2.0) {
            a = limitZero2one(a)
        }
        if (abs(b) >= 2.0) {
            b = limitZero2one(b)
        }

        return ad[1] + n * (a + b + (b - a) * n) / 2.0
    }

    fun rtsRunAltitude(latitude: Double, delta_prime: Double, h_prime: Double): Double {
        val latitude_rad = radian(latitude)
        val delta_prime_rad = radian(delta_prime)

        return derajat(
            asin(
                sin(latitude_rad) * sin(delta_prime_rad) +
                        cos(latitude_rad) * cos(delta_prime_rad) * cos(radian(h_prime))
            )
        )
    }

    fun sunRiseAndSet(
        m_rts: DoubleArray,
        h_rts: DoubleArray,
        delta_prime: DoubleArray,
        latitude: Double,
        h_prime: DoubleArray,
        h0_prime: Double,
        sun: Int
    ): Double {
        return m_rts[sun] + (h_rts[sun] - h0_prime) /
                (360.0 * cos(radian(delta_prime[sun])) * cos(radian(latitude)) * sin(radian(h_prime[sun])))
    }

    fun calculateGeocentricSunRightAscensionAndDeclination(spa: SPAData) {
        val x = DoubleArray(5)

        spa.jc = julianCentury(spa.jd)

        spa.jde = julianEphemerisDay(spa.jd, spa.delta_t)
        spa.jce = julianEphemerisCentury(spa.jde)
        spa.jme = julianEphemerisMillennium(spa.jce)

        spa.l = earthHeliocentricLongitude(spa.jme)
        spa.b = earthHeliocentricLatitude(spa.jme)
        spa.r = earthRadiusVector(spa.jme)

        spa.theta = geocentricLongitude(spa.l)
        spa.beta = geocentricLatitude(spa.b)

        x[0] = meanElongationMoonSun(spa.jce)
        x[1] = meanAnomalySun(spa.jce)
        x[2] = meanAnomalyMoon(spa.jce)
        x[3] = argumentLatitudeMoon(spa.jce)
        x[4] = ascendingLongitudeMoon(spa.jce)

        val [psi, epsilon] = nutationLongitudeAndObliquity(spa.jce, x)

        spa.del_psi = psi
        spa.del_epsilon = epsilon
        spa.epsilon0 = eclipticMeanObliquity(spa.jme)
        spa.epsilon = eclipticTrueObliquity(spa.del_epsilon, spa.epsilon0)

        spa.del_tau = aberrationCorrection(spa.r)

        spa.lamda = apparentSunLongitude(spa.theta, spa.del_psi, spa.del_tau)

        spa.nu0 = greenwichMeanSiderealTime(spa.jd, spa.jc)
        spa.nu = greenwichSiderealTime(spa.nu0, spa.del_psi, spa.epsilon)

        spa.alpha = geocentricRightAscension(spa.lamda, spa.epsilon, spa.beta)
        spa.delta = geocentricDeclination(spa.beta, spa.epsilon, spa.lamda)
    }

    fun calculateEotAndSunRiseTransitSet(spa: SPAData) {

        val alpha = DoubleArray(3)
        val delta = DoubleArray(3)
        val m_rts = DoubleArray(3)
        val nu_rts = DoubleArray(3)
        val h_rts = DoubleArray(3)
        val alpha_prime = DoubleArray(3)
        val delta_prime = DoubleArray(3)
        val h_prime = DoubleArray(3)
        val h0_prime = -1 * (SUN_RADIUS + spa.atmos_refract + dipOfHorizon(spa.elevation))

        val sun_rts = SPAData()

        val m = sunMeanLongitude(spa.jme)
        spa.eot = eot(m, spa.alpha, spa.del_psi, spa.epsilon)

        sun_rts.delta_t = spa.delta_t
        sun_rts.jd = julianDay(spa.year, spa.month, spa.day, 0, 0, 0.0, 0.0, 0.0)
        calculateGeocentricSunRightAscensionAndDeclination(sun_rts)
        val nu = sun_rts.nu

        sun_rts.delta_t = 0.0
        sun_rts.jd--
        for (i in 0 until 3) {
            calculateGeocentricSunRightAscensionAndDeclination(sun_rts)
            alpha[i] = sun_rts.alpha
            delta[i] = sun_rts.delta
            sun_rts.jd++
        }

        m_rts[0] = approxSunTransitTime(alpha[1], spa.longitude, nu)
        val h0 = sunHourAngleAtRiseSet(spa.latitude, delta[1], h0_prime)

        if (h0 >= 0) {
            approxSunRiseAndSet(m_rts, h0)
            for (i in 0 until 3) {
                nu_rts[i] = nu + 360.985647 * m_rts[i]
                val n = m_rts[i] + spa.delta_t / 86400.0
                alpha_prime[i] = rtsAlphaDeltaPrime(alpha, n)
                delta_prime[i] = rtsAlphaDeltaPrime(delta, n)
                h_prime[i] = limitDegrees180pm(nu_rts[i] + spa.longitude - alpha_prime[i])
                h_rts[i] = rtsRunAltitude(spa.latitude, delta_prime[i], h_prime[i])
            }
            spa.srha = h_prime[1]
            spa.ssha = h_prime[2]
            spa.sta = h_rts[0]
            spa.suntransit = dayfracToLocalHr(
                m_rts[0] - h_prime[0] / 360.0,
                spa.timezone
            )
            spa.sunrise = dayfracToLocalHr(
                sunRiseAndSet(
                    m_rts, h_rts, delta_prime,
                    spa.latitude, h_prime, h0_prime, 1
                ), spa.timezone
            )
            spa.sunset = dayfracToLocalHr(
                sunRiseAndSet(
                    m_rts, h_rts, delta_prime,
                    spa.latitude, h_prime, h0_prime, 2
                ), spa.timezone
            )
        } else {
            spa.srha = -99999.0
            spa.ssha = -99999.0
            spa.sta = -99999.0
            spa.suntransit = -99999.0
            spa.sunrise = -99999.0
            spa.sunset = -99999.0
        }

    }

    fun spaCalculate(spa: SPAData) {
        val result = validateInputs(spa)
        if (result == 0) {
            spa.jd = julianDay(
                spa.year, spa.month, spa.day, spa.hour,
                spa.minute, spa.second, spa.delta_ut1, spa.timezone
            )

            calculateGeocentricSunRightAscensionAndDeclination(spa)

            spa.h = observerHourAngle(spa.nu, spa.longitude, spa.alpha)
            spa.xi = sunEquatorialHorizontalParallax(spa.r)

            val [deltaPrime, deltaAlpha] = rightAscensionParallaxAndTopocentricDec(
                spa.latitude, spa.elevation, spa.xi,
                spa.h, spa.delta
            )
            spa.del_alpha = deltaAlpha
            spa.delta_prime = deltaPrime

            spa.alpha_prime = topocentricRightAscension(spa.alpha, spa.del_alpha)
            spa.h_prime = topocentricLocalHourAngle(spa.h, spa.del_alpha)

            spa.e0 = topocentricElevationAngle(spa.latitude, spa.delta_prime, spa.h_prime)
            spa.del_e = atmosphericRefractionCorrection(
                spa.pressure, spa.temperature,
                spa.atmos_refract, spa.e0
            )
            spa.e = topocentricElevationAngleCorrected(spa.e0, spa.del_e)

            spa.zenith = topocentricZenithAngle(spa.e)
            spa.azimuth_astro = topocentricAzimuthAngleAstro(
                spa.h_prime, spa.latitude,
                spa.delta_prime
            )
            spa.azimuth = topocentricAzimuthAngle(spa.azimuth_astro)

            if ((spa.function == SPA.SPA_ZA_INC) || (spa.function == SPA.SPA_ALL)) {
                spa.incidence = surfaceIncidenceAngle(
                    spa.zenith, spa.azimuth_astro,
                    spa.azm_rotation, spa.slope
                )
            }

            if ((spa.function == SPA.SPA_ZA_RTS) || (spa.function == SPA.SPA_ALL)) {
                calculateEotAndSunRiseTransitSet(spa)
            }
        }
    }

    enum class SPA { SPA_ZA, SPA_ZA_INC, SPA_ZA_RTS, SPA_ALL }

    class SPAData {
        var year = 0
        var month = 0
        var day = 0
        var hour = 0
        var minute = 0
        var second = 0.0
        var delta_ut1 = 0.0
        var delta_t = 0.0
        var timezone = 0.0
        var longitude = 0.0
        var latitude = 0.0
        var elevation = 0.0
        var pressure = 0.0
        var temperature = 0.0
        var slope = 0.0
        var azm_rotation = 0.0
        var atmos_refract = 0.0
        var function = SPA.SPA_ZA
        var jd = 0.0
        var jc = 0.0
        var jde = 0.0
        var jce = 0.0
        var jme = 0.0
        var l = 0.0
        var b = 0.0
        var r = 0.0
        var theta = 0.0
        var beta = 0.0
        var del_psi = 0.0
        var del_epsilon = 0.0
        var epsilon0 = 0.0
        var epsilon = 0.0
        var del_tau = 0.0
        var lamda = 0.0
        var nu0 = 0.0
        var nu = 0.0
        var alpha = 0.0
        var delta = 0.0
        var h = 0.0
        var xi = 0.0
        var del_alpha = 0.0
        var delta_prime = 0.0
        var alpha_prime = 0.0
        var h_prime = 0.0
        var e0 = 0.0
        var del_e = 0.0
        var e = 0.0
        var eot = 0.0
        var srha = 0.0
        var ssha = 0.0
        var sta = 0.0
        var zenith = 0.0
        var azimuth_astro = 0.0
        var azimuth = 0.0
        var incidence = 0.0
        var suntransit = 0.0
        var sunrise = 0.0
        var sunset = 0.0
    }
}