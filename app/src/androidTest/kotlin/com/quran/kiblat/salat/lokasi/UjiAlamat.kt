package com.quran.kiblat.salat.lokasi

import android.content.ContextWrapper
import android.content.SharedPreferences
import android.location.Location
import androidx.test.platform.app.InstrumentationRegistry
import com.quran.kiblat.salat.umum.Pref
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UjiAlamat {
    private val konteks = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun mengenaliKelurahanDanKecamatanDiDalamAset() {
        assertEquals("Pasar Manggis, kec. Setiabudi", Alamat.cari(konteks, -6.211062, 106.840284))
    }

    @Test
    fun titikDiLautAtauTidakSahTidakMenghasilkanAlamat() {
        assertNull(Alamat.cari(konteks, -9.0, 103.0))
        assertNull(Alamat.cari(konteks, Double.NaN, 106.0))
    }

    @Test
    fun alamatLayarMengikutiKoordinatYangDitampilkan() {
        val konteksUji = object : ContextWrapper(konteks) {
            override fun getSharedPreferences(nama: String, mode: Int): SharedPreferences =
                super.getSharedPreferences("uji_alamat_" + nama, mode)
        }
        val laut = Location("uji").apply { latitude = -9.0; longitude = 103.0 }
        val pasar = Location("uji").apply { latitude = -6.211062; longitude = 106.840284 }
        Lokasi.simpan(Pref.dari(konteksUji), laut)
        assertEquals("Pasar Manggis, kec. Setiabudi", Alamat.untukLokasi(konteksUji, pasar))
        assertNull(Alamat.untukLokasi(konteksUji, laut))
    }
}
