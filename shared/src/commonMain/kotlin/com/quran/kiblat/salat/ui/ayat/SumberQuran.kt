package com.quran.kiblat.salat.ui.ayat

import com.quran.kiblat.salat.aset.Res
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

data class Ayat(
    val juzke: Int,
    val suratke: Int,
    val judul: String,
    val ayatke: Int,
    val arab: String,
    val latin: String
)

@Serializable
data class Surat(
    val id: Int,
    @SerialName("surat_name") val nama: String,
    @SerialName("surat_text") val arab: String
)

@Serializable
private data class IsiSurat(val data: List<Baris>)

@Serializable
private data class Baris(
    val juz: Int, @SerialName("ayah") val nomor: Int,
    @SerialName("arabic") val arab: String, @SerialName("translation") val terjemahan: String
)

object SumberQuran {
    const val JUMLAH_JUZ = 30
    private val json = Json { ignoreUnknownKeys = true }
    private val basmalah = Ayat(
        0, 0, "Al-Fatihah", 0, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
        "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang."
    )

    suspend fun daftarSurat(): List<Surat> = json.decodeFromString(teksAset("daftar_surat.json"))

    suspend fun ayatSurat(id: Int, judul: String): List<Ayat> =
        uraiSurat(teksAset("Surat/$id.json"), id, judul)

    suspend fun ayatJuz(juz: Int): List<Ayat> = buildList {
        for ((id, nama) in daftarSurat()) {
            addAll(uraiSurat(teksAset("Surat/$id.json"), id, nama, juz))
        }
    }

    internal fun uraiSurat(teks: String, id: Int, judul: String, juz: Int? = null): List<Ayat> =
        buildList {
            for ([urutan, baris] in json.decodeFromString<IsiSurat>(teks).data.withIndex()) {
                if (juz != null && baris.juz != juz) continue
                if (urutan == 0 && id > 1 && id != 9) add(basmalah)
                add(Ayat(baris.juz, id, judul, baris.nomor, baris.arab, baris.terjemahan))
            }
        }
}

suspend fun teksAset(nama: String): String = Res.readBytes("files/$nama").decodeToString()