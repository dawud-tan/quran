package com.quran.kiblat.salat.ui.ayat

import ai.quranlab.tajweedformer.TajweedCalibration
import ai.quranlab.tajweedformer.TajweedHeads
import ai.quranlab.tajweedformer.TajweedReferenceWord

internal fun periksaMad(
    rujukan: List<TajweedReferenceWord>, kal: TajweedCalibration?,
    konteks: String, kepala: TajweedHeads
): Set<Int> {
    fun nilai(vararg jalur: String) = kal?.value("contexts", konteks, "madd", *jalur)
    if (nilai("status") != "validated") return emptySet()
    val waktu = kepala["timing_log_probs"]?.takeIf { it.classes == 38 && it.frameMs == 20 }
        ?: return emptySet()
    val kata = rujukan.map { it.units.toList() }
    val rentang = rentangBunyi(kata, waktu.values)
    val minimum = nilai("min_short_vowels") as? Number ?: return emptySet()
    val median = medianVokalPendek(kata.flatten(), rentang, minimum.toInt()) ?: return emptySet()
    val berbeda = mutableSetOf<Int>()
    var awal = 0
    for ([i, r] in rujukan.withIndex()) {
        for ([j, unit] in r.units.withIndex()) {
            if (unit !in 34..36) continue
            val mad = r.madd.firstOrNull { it.unit == j && it.maddLetter }
            var kelas = mad?.maddClass?.name?.lowercase()
            var diterima = mad?.accepted
            if (i == rujukan.lastIndex && j == r.units.size - 2 && r.units.last() in 2..29 &&
                (kelas == null || kelas == "fixed2")
            ) {
                kelas = "free"
                diterima = intArrayOf(2, 4, 6)
            }
            if (kelas == null || diterima == null || diterima.isEmpty()) continue
            if (kelas == "lazim" && nilai("cuts", kelas, "status") != "validated") continue
            fun batas(nama: String) = ((nilai("preset_cuts", "strict", kelas, nama)
                ?: nilai("cuts", kelas, nama) ?: nilai(
                    "cuts",
                    "free",
                    nama
                )) as? Number)?.toDouble()

            val hitungan = hitunganMad(
                rentang[awal + j].count(),
                median,
                batas("2|4") ?: continue,
                batas("4|6") ?: continue
            )
            if (hitungan !in diterima) berbeda.add(i)
        }
        awal += r.units.size
    }
    return berbeda
}