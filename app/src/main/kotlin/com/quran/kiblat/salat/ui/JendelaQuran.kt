package com.quran.kiblat.salat.ui

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.core.graphics.drawable.toDrawable

object JendelaQuran {
    fun warnaToolbar(aktivitas: ComponentActivity, bawaan: Color): Color {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || !aktivitas.window.isWideColorGamut) return bawaan
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            aktivitas.display?.isHdrSdrRatioAvailable == true
        ) {
            return Color(0f, 1f, 0f, 1f, ColorSpaces.Bt2020Hlg)
        }
        return Color(0f, 1f, 0f, 1f, ColorSpaces.DisplayP3)
    }

    @JvmStatic
    fun siapkan(aktivitas: ComponentActivity) {
        val malam = aktivitas.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        aktivitas.setTheme(
            if (malam) android.R.style.Theme_Material_NoActionBar
            else android.R.style.Theme_Material_Light_NoActionBar
        )
        aktivitas.window.setBackgroundDrawable(
            (if (malam) android.graphics.Color.BLACK else 0xFFF5BF88.toInt()).toDrawable()
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            aktivitas.window.isWideColorGamut && aktivitas.display?.isHdrSdrRatioAvailable == true
        ) {
            aktivitas.window.colorMode = ActivityInfo.COLOR_MODE_HDR
        }
        aktivitas.enableEdgeToEdge()
    }
}
