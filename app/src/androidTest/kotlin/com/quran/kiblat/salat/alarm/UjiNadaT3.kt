package com.quran.kiblat.salat.alarm

import org.junit.Assert.assertEquals
import org.junit.Test

class UjiNadaT3 {
    @Test
    fun satuPutaranNadaDebugBisaDimulai() {
        assertEquals(0.01f, PembantuServis.PENGUATAN_ALARM, 0f)
        val nada = NadaT3()
        try {
            assertEquals(4000L, nada.mulai(1))
        } finally {
            nada.lepas()
        }
    }
}