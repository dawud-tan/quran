package com.quran.kiblat.salat.ui.ayat

import kotlin.math.exp
import kotlin.math.ln1p

/** Rentang UTF-16 pada teks asli. Tanda waqaf yang berdiri sendiri bukan kata. */
fun rentangKata(ayat: Ayat, jumlah: Int): List<IntRange> {
    if (ayat.ayatke <= 0) return emptyList()
    // Aset memakai huruf U+06D5 sebagai bagian dari tanda waqaf, misalnya ەۚ di 2:255.
    val kata = Regex("\\S+").findAll(ayat.arab)
        .filter { kata -> kata.value.any { it.isLetter() && it != '\u06D5' } }
        .map { it.range }.toList()
    return kata.takeIf { it.size == jumlah }.orEmpty()
}

fun kemajuanBacaan(acuan: List<List<Int>>, token: List<Int>, menetap: Int, batas: Int): Int {
    var kata = 0
    var unit = 0
    for (id in token.take(menetap)) {
        if (kata == acuan.size) break
        if (id == batas) {
            if (unit != acuan[kata].size) break
            kata++
            unit = 0
        } else {
            // Model dapat menyambung dua kata tanpa mengeluarkan token batas.
            if (unit == acuan[kata].size) {
                if (id != acuan.getOrNull(kata + 1)?.firstOrNull()) break
                kata++
                unit = 0
            }
            if (id != acuan[kata].getOrNull(unit)) break
            unit++
        }
    }
    return kata
}

/** Pulihkan batas kata hanya jika seluruh urutan bunyi tanpa pemisah sama dengan acuan. */
fun kataTerdengar(acuan: List<List<Int>>, terdengar: List<List<Int>>): List<List<Int>> =
    if (acuan.size > 1 && terdengar.singleOrNull() == acuan.flatten()) acuan else terdengar

internal fun jumlahLog(a: Double, b: Double): Double {
    val besar = maxOf(a, b)
    if (besar == Double.NEGATIVE_INFINITY) return besar
    return besar + ln1p(exp(minOf(a, b) - besar))
}

/** Peluang CTC seluruh rekaman pada kosakata V4. Kepala antara melipat batas kata ke blank. */
internal fun peluangCtc(nilai: FloatArray, unit: List<Int>, lipat: Boolean): Double {
    if (nilai.isEmpty() || nilai.size % 38 != 0 || unit.any { it !in 2..36 }) return Double.NaN
    val jalur = IntArray(unit.size * 2 + 1) { if (it % 2 == 0) 0 else unit[it / 2] }
    var lama = DoubleArray(jalur.size) { Double.NEGATIVE_INFINITY }
    var baru = lama.copyOf()
    lama[0] = 0.0
    for (awal in nilai.indices step 38) {
        val kosong = if (lipat) jumlahLog(nilai[awal].toDouble(), nilai[awal + 1].toDouble())
        else nilai[awal].toDouble()
        for ([i, id] in jalur.withIndex()) {
            var masuk = lama[i]
            if (i >= 1) masuk = jumlahLog(masuk, lama[i - 1])
            if (i >= 2 && id != 0 && id != jalur[i - 2]) masuk = jumlahLog(masuk, lama[i - 2])
            baru[i] = masuk + if (id == 0) kosong else nilai[awal + id].toDouble()
        }
        val simpan = lama
        lama = baru
        baru = simpan
    }
    return if (jalur.size == 1) lama[0] else jumlahLog(lama.last(), lama[lama.lastIndex - 1])
}

enum class HasilKata(val pesan: String) {
    COCOK("Terdengar sesuai acuan"), ULANG("Kemungkinan berbeda, coba ulangi"), RAGU("Belum dapat dinilai")
}

data class AmbangBacaan(val bobot: Double, val ketat: Double?)

/** Periksa alternatif pada ayat lengkap. Ketidakpastian batas kata tidak boleh
 * berubah menjadi peringatan pelafalan. Kedua kepala memakai seluruh rekaman. */
fun nilaiBacaan(
    acuan: List<List<Int>>, terdengar: List<List<Int>>, akhir: FloatArray?,
    antara: FloatArray?, ambangKata: Double? = null, cekAktif: () -> Unit = {},
    ambang: (String) -> AmbangBacaan?
): List<HasilKata> {
    if (acuan.size != terdengar.size || acuan.any { it.isEmpty() } || terdengar.any { it.isEmpty() }) {
        return List(acuan.size) { HasilKata.RAGU }
    }
    if (acuan.isEmpty()) return emptyList()
    val hasil = acuan.mapIndexed { i, kata ->
        if (kata == terdengar[i]) HasilKata.COCOK else HasilKata.RAGU
    }.toMutableList()
    // Pengulangan atau pergeseran antarkata membuat letak temuan ambigu.
    if (terdengar.last().size < acuan.last().size && acuan.last()
            .take(terdengar.last().size) == terdengar.last()
    ) return hasil
    if (terdengar.indices.any { i ->
            terdengar[i] != acuan[i] &&
                    (terdengar[i] in acuan || acuan[i] in terdengar)
        }) return hasil
    val kelas = listOf(
        "cons_sub",
        "vowel_sub",
        "short_to_long",
        "long_to_short",
        "cons_del",
        "vowel_del",
        "vowel_ins"
    )
    val batas = kelas.associateWith(ambang)
    if (ambangKata == null && batas.values.none { it?.ketat != null }) return hasil
    val unit = acuan.flatten()
    if (unit.any { it !in 2..36 } || akhir == null || antara == null || akhir.size != antara.size ||
        akhir.isEmpty() || akhir.size % 38 != 0) return hasil
    // Batasi empat tabel Double pada 24 MiB. Bacaan panjang tetap mendapat pencocokan teks.
    if ((akhir.size / 38 + 1L) * (unit.size * 2 + 1) > 786432) return hasil
    val a = PerbandinganCtc(akhir, unit, false)
    val b = PerbandinganCtc(antara, unit, true)
    var awal = 0
    for ([kata, bunyi] in acuan.withIndex()) {
        for ([lokal, id] in bunyi.withIndex()) {
            cekAktif()
            val i = awal + lokal
            val vokal = id in 31..36
            val situs = id in 2..29 || (vokal && unit.getOrNull(i - 1) in 2..29)
            fun periksa(
                jenis: String,
                adaSitus: Boolean,
                adaKata: Boolean,
                llr: (PerbandinganCtc) -> Double
            ) {
                val aturan = batas[jenis] ?: return
                val ambangSitus = aturan.ketat.takeIf { adaSitus }
                if ((ambangSitus == null && (!adaKata || ambangKata == null)) || aturan.bobot !in 0.0..1.0) return
                val gabung = aturan.bobot * llr(a) + (1 - aturan.bobot) * llr(b)
                if (!gabung.isFinite()) return
                val skor = gabung.coerceIn(-30.0, 30.0)
                if ((ambangSitus != null && skor > ambangSitus) ||
                    (adaKata && ambangKata != null && skor >= ambangKata)
                ) hasil[kata] = HasilKata.ULANG
            }
            for (lain in if (vokal) 31..36 else 2..30) {
                if (lain == id) continue
                val jenis = when {
                    !vokal -> "cons_sub"
                    kotlin.math.abs(lain - id) != 3 -> "vowel_sub"
                    lain > id -> "short_to_long"
                    else -> "long_to_short"
                }
                periksa(jenis, situs, true) { it.selisih(i, i + 1, lain) }
            }
            periksa(if (vokal) "vowel_del" else "cons_del", situs, bunyi.size > 1) { it.hapus(i) }
            if (!vokal) {
                val sisipSitus = id in 2..29 && unit.getOrNull(i + 1) !in 31..36
                val sisipKata = bunyi.getOrNull(lokal + 1) !in 31..36
                for (sisip in 31..36) periksa("vowel_ins", sisipSitus, sisipKata) {
                    it.selisih(i + 1, i + 1, sisip)
                }
            }
        }
        awal += bunyi.size
    }
    return hasil
}