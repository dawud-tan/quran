package com.quran.kiblat.salat.ui.ayat

/** Tabel awalan dan akhiran CTC. Setiap jalur untuk satu perubahan melewati
 * bunyi pengganti tepat sekali, selama satu atau beberapa bingkai berurutan. */
internal class PerbandinganCtc(
    private val nilai: FloatArray,
    private val unit: List<Int>,
    lipat: Boolean
) {
    private val bingkai = nilai.size / 38
    private val lebar = unit.size * 2 + 1
    private val kosong = DoubleArray(bingkai) { t ->
        val blank = nilai[t * 38].toDouble()
        if (lipat) jumlahLog(blank, nilai[t * 38 + 1].toDouble()) else blank
    }

    private fun tabel(balik: Boolean): DoubleArray {
        val isi = DoubleArray((bingkai + 1) * lebar) { Double.NEGATIVE_INFINITY }
        isi[0] = 0.0
        val urutan = if (balik) unit.asReversed() else unit
        for (t in 0 until bingkai) {
            val frame = if (balik) bingkai - 1 - t else t
            val lama = t * lebar
            for (i in 0 until lebar) {
                val j = i / 2
                val bunyi = i % 2 != 0
                var masuk = isi[lama + i]
                if (i > 0) masuk = jumlahLog(masuk, isi[lama + i - 1])
                if (bunyi && j > 0 && urutan[j] != urutan[j - 1]) masuk =
                    jumlahLog(masuk, isi[lama + i - 2])
                val emisi = if (bunyi) nilai[frame * 38 + urutan[j]].toDouble() else kosong[frame]
                isi[lama + lebar + i] = masuk + emisi
            }
        }
        return isi
    }

    private val maju = tabel(false)
    private val mundur = tabel(true)
    private val dasar = jumlahLog(maju.last(), maju[maju.lastIndex - 1])

    /** Ganti unit [awal, akhir) dengan satu id; rentang kosong berarti penyisipan. */
    fun selisih(awal: Int, akhir: Int, id: Int): Double {
        var aktif = Double.NEGATIVE_INFINITY
        var total = Double.NEGATIVE_INFINITY
        val dariHuruf = awal > 0 && unit[awal - 1] != id
        val keHuruf = akhir < unit.size && unit[akhir] != id
        for (t in 0 until bingkai) {
            val kiri = t * lebar + awal * 2
            var masuk = maju[kiri]
            if (dariHuruf) masuk = jumlahLog(masuk, maju[kiri - 1])
            aktif = jumlahLog(aktif, masuk) + nilai[t * 38 + id]
            val kanan = (bingkai - 1 - t) * lebar + (unit.size - akhir) * 2
            var keluar = mundur[kanan]
            if (keHuruf) keluar = jumlahLog(keluar, mundur[kanan - 1])
            total = jumlahLog(total, aktif + keluar)
        }
        return total - dasar
    }

    fun hapus(i: Int): Double = when {
        unit.size == 1 -> kosong.sum() - dasar
        i == 0 -> selisih(0, 2, unit[1])
        else -> selisih(i - 1, i + 1, unit[i - 1])
    }
}