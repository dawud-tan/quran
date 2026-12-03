package com.quran.kiblat.salat.ui

import androidx.test.platform.app.InstrumentationRegistry
import com.quran.kiblat.salat.ui.ayat.Ayat
import com.quran.kiblat.salat.ui.ayat.SumberQuran
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import java.security.MessageDigest

/** Patokan ditangkap dari aset lengkap sebelum kolom API yang tidak dibaca dipangkas. */
class UjiAsetQuran {
    @Test
    fun semuaSuratDanJuzMempertahankanIsiUrutanDanBasmalah() = runBlocking {
        val instrumentasi = InstrumentationRegistry.getInstrumentation()
        val patokan = instrumentasi.context.assets.open("patokan_quran.json")
            .bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
        val daftar = SumberQuran.daftarSurat()
        for (id in 1..114) {
            val judul = daftar[id - 1].nama
            periksa(
                patokan.getJSONArray("surat").getJSONObject(id - 1),
                SumberQuran.ayatSurat(id, judul)
            )
        }
        for (id in 1..30) {
            periksa(
                patokan.getJSONArray("juz").getJSONObject(id - 1),
                SumberQuran.ayatJuz(id)
            )
        }
    }

    private fun periksa(patokan: JSONObject, daftar: List<Ayat>) {
        assertEquals("Jumlah ayat ${patokan.getInt("id")}", patokan.getInt("jumlah"), daftar.size)
        val hash = MessageDigest.getInstance("SHA-256")
        for (ayat in daftar) {
            for (nilai in listOf(
                ayat.juzke, ayat.suratke, ayat.judul,
                ayat.ayatke, ayat.arab, ayat.latin
            )) {
                hash.update(nilai.toString().toByteArray(Charsets.UTF_8))
                hash.update(0.toByte())
            }
            hash.update('\n'.code.toByte())
        }
        val hasil = hash.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
        assertEquals(
            "Isi atau urutan ayat ${patokan.getInt("id")}",
            patokan.getString("sha256"),
            hasil
        )
    }
}