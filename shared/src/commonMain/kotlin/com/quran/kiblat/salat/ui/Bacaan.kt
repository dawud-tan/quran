package com.quran.kiblat.salat.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Nomor ayat, juz dan ulangan selalu memakai digit Arab Timur. */
fun angkaArab(nomor: Int): String = nomor.toString().map { '٠' + it.digitToInt() }.joinToString("")

/** null selama membaca, daftar kosong jika aset tidak terbaca. */
@Composable
internal fun <T> ingatBacaan(vararg kunci: Any?, baca: suspend () -> List<T>): List<T>? {
    var hasil by remember(*kunci) { mutableStateOf<List<T>?>(null) }
    LaunchedEffect(*kunci) {
        hasil = withContext(Dispatchers.Default) {
            try {
                baca()
            } catch (batal: CancellationException) {
                throw batal
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
    return hasil
}
