package com.quran.kiblat.salat.hisab

import kotlin.test.Test
import kotlin.test.assertEquals

class UjiWeton {
    @Test
    fun pasaranPadaBatasKabisat() {
        assertEquals("Kliwon", Weton.pasaran(2026, 10, 10))
        assertEquals("Pahing", Weton.pasaran(2024, 1, 1))
        assertEquals("Legi", Weton.pasaran(2024, 2, 29))
        assertEquals("Pahing", Weton.pasaran(2024, 3, 1))
        assertEquals("Kliwon", Weton.pasaran(1900, 2, 28))
        assertEquals("Kliwon", Weton.pasaran(2000, 2, 29))
    }
}
