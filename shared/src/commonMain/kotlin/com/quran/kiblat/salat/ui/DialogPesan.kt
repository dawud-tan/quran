package com.quran.kiblat.salat.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun TeksDialog(isi: String) {
    Text(isi, Modifier.verticalScroll(rememberScrollState()))
}

@Composable
fun DialogPesan(judul: String, isi: String, tutup: () -> Unit) {
    AlertDialog(
        onDismissRequest = tutup, title = { Text(judul) },
        text = { TeksDialog(isi) },
        confirmButton = { TextButton(onClick = tutup) { Text("Mengerti") } })
}