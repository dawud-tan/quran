package com.quran.kiblat.salat.alarm

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.drawable.toBitmap
import com.quran.kiblat.salat.ui.TemaQuran

object TampilanDering {
    @JvmStatic
    fun pasang(aktivitas: ComponentActivity, judul: String, isi: String, matikan: Runnable) {
        aktivitas.setContent { TemaQuran { LayarDering(judul, isi, matikan::run) } }
    }
}

/** Tombol selalu dapat dicapai pada layar pendek dan dengan ukuran huruf besar. */
@Composable
fun LayarDering(judul: String, isi: String, matikan: () -> Unit) {
    val sumber = LocalResources.current
    val tema = LocalContext.current.theme
    val ikon = remember(sumber, tema, LocalConfiguration.current) {
        sumber.getDrawable(android.R.drawable.ic_lock_idle_alarm, tema).toBitmap().asImageBitmap()
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(TemaQuran.hijau)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(TemaQuran.jarak),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TemaQuran.jarak)
    ) {
        Image(ikon, "Alarm", Modifier.size(TemaQuran.gambarAlarm))
        Text(
            judul, color = Color.White, textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium
        )
        Text(isi, color = Color.White, textAlign = TextAlign.Center)
        Button(onClick = matikan, modifier = Modifier.fillMaxWidth()) { Text("Matikan") }
    }
}

@Preview
@Composable
private fun PratinjauDering() {
    TemaQuran { LayarDering("Adzan subuh", "Jakarta") {} }
}