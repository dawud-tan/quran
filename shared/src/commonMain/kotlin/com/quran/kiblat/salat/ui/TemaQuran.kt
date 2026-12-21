package com.quran.kiblat.salat.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.kiblat.salat.aset.Res
import com.quran.kiblat.salat.aset.lpmq
import org.jetbrains.compose.resources.Font

/** Warna dan ukuran dari tema serta tata letak lama, dipakai bersama seluruh layar. */
object TemaQuran {
    val daluang = Color(0xFAF5BF88)
    val hijau = Color(0xFF00A000)
    val hijauMalam = Color(0xFF00FF00)
    val hijauGelap = Color(0xFF007700)
    val pirus = Color(0xFF03DAC5)
    val pirusGelap = Color(0xFF018786)
    val jarak = 16.dp
    val jarakKecil = 8.dp
    val jarum = 220.dp
    val gambarAlarm = 300.dp
    val sasaranSentuh = 48.dp
    val teksArab: TextStyle
        @Composable get() = TextStyle(
            fontFamily = FontFamily(Font(Res.font.lpmq)),
            fontSize = 26.sp,
            lineHeight = 52.sp
        )
}

@Composable
fun TemaQuran(isi: @Composable () -> Unit) {
    val malam = isSystemInDarkTheme()
    val warna = if (malam) darkColorScheme(
        primary = TemaQuran.hijauMalam, onPrimary = Color.Black,
        primaryContainer = TemaQuran.hijauGelap,
        secondary = TemaQuran.pirus, onSecondary = Color.Black,
        background = Color.Black, surface = Color.Black, onSurface = Color.White,
        onBackground = Color.White
    ) else lightColorScheme(
        primary = TemaQuran.hijau, onPrimary = Color.White,
        primaryContainer = TemaQuran.hijauGelap,
        secondary = TemaQuran.pirus, secondaryContainer = TemaQuran.pirusGelap,
        onSecondary = Color.Black, background = TemaQuran.daluang,
        surface = TemaQuran.daluang, onSurface = Color.Black, onBackground = Color.Black
    )
    MaterialTheme(colorScheme = warna, content = isi)
}