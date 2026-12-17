package com.quran.kiblat.salat.ui.ayat

/** Viterbi 20 ms: blank hanya di tepi ayat dan di antara kata. */
fun rentangBunyi(kata: List<List<Int>>, waktu: FloatArray): List<IntRange> {
    if (kata.isEmpty() || kata.any { it.isEmpty() } || waktu.size % 38 != 0) return emptyList()
    val jalur = buildList {
        add(0); for (unit in kata) {
        addAll(unit); add(0)
    }
    }
    if (jalur.any { it !in 0..36 }) return emptyList()
    val bingkai = waktu.size / 38
    // Batasi tabel jejak pada 8 MiB; rekaman sangat panjang tetap memperoleh hasil kata.
    if (bingkai == 0 || bingkai.toLong() * jalur.size > 8 * 1024 * 1024) return emptyList()
    val asal = ByteArray(bingkai * jalur.size)
    var lama = DoubleArray(jalur.size) { Double.NEGATIVE_INFINITY }
    var baru = lama.copyOf()
    lama[0] = 0.0
    for (t in 0 until bingkai) {
        for ([i, unit] in jalur.withIndex()) {
            var sumber = i
            if (i > 0 && lama[i - 1] > lama[sumber]) sumber = i - 1
            if (i >= 2 && unit != 0 && jalur[i - 1] == 0 && lama[i - 2] > lama[sumber]) sumber =
                i - 2
            asal[t * jalur.size + i] = (i - sumber).toByte()
            baru[i] = lama[sumber] + waktu[t * 38 + unit]
        }
        val simpan = lama
        lama = baru
        baru = simpan
    }
    var i = jalur.lastIndex
    if (lama[i - 1] > lama[i]) i--
    if (!lama[i].isFinite()) return emptyList()
    val mulai = IntArray(jalur.size) { bingkai }
    val akhir = IntArray(jalur.size)
    for (t in bingkai - 1 downTo 0) {
        mulai[i] = t
        akhir[i] = maxOf(akhir[i], t + 1)
        i -= asal[t * jalur.size + i].toInt()
    }
    return jalur.indices.filter { jalur[it] != 0 }.map { mulai[it] until akhir[it] }
}

fun medianVokalPendek(unit: List<Int>, rentang: List<IntRange>, minimum: Int): Double? {
    if (rentang.size != unit.size) return null
    val durasi = unit.indices.filter { unit[it] in 31..33 }.map { rentang[it].count() }.sorted()
    if (durasi.size < minimum || durasi.isEmpty()) return null
    return (durasi[(durasi.size - 1) / 2] + durasi[durasi.size / 2]) / 2.0
}

fun hitunganMad(durasi: Int, median: Double, batasEmpat: Double, batasEnam: Double): Int {
    val rasio = durasi / median
    return when {
        rasio < batasEmpat -> 2
        rasio < maxOf(batasEmpat, batasEnam) -> 4
        else -> 6
    }
}