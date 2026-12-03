package com.quran.kiblat.salat.hisab

import kotlin.math.PI

internal fun radian(derajat: Double): Double = derajat * (PI / 180.0)
internal fun derajat(radian: Double): Double = radian * (180.0 / PI)
