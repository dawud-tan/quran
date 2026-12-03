package com.quran.kiblat.salat.ui

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.lifecycle.Lifecycle
import com.quran.kiblat.salat.AktivitasUtama
import com.quran.kiblat.salat.umum.Pref
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class UjiNavigasiBaca {
    @get:Rule
    val layar = createAndroidComposeRule<AktivitasUtama>()

    @Before
    fun bukaDaftar() {
        if (layar.onAllNodesWithText("Nanti").fetchSemanticsNodes().isNotEmpty()) {
            layar.onNodeWithText("Nanti").performClick()
        }
        layar.onNodeWithText("Baca").assertIsSelected()
        layar.onNodeWithText("Daftar").performClick()
    }

    @Test
    fun kembaliMemulihkanGulirDanPilihanSuratMenggantiPembaca() {
        layar.onNodeWithText("Surat").performClick()
        val surat = layar.onNodeWithText("At-Taubah (التوبة)")
        layar.onNode(hasScrollToIndexAction()).performScrollToIndex(8)
        surat.performClick()
        layar.onNodeWithText("Surat At-Taubah").assertIsDisplayed()
        tungguAyat("١")
        layar.onNodeWithText("بَرَاۤءَةٌ مِّنَ اللّٰهِ", substring = true).assertIsDisplayed()
        layar.onNode(hasScrollToIndexAction()).performScrollToIndex(45)
        val ayat = layar.onNodeWithText("٤٦")
        val posisiAyat = posisiDalamDaftar(ayat)

        layar.onNodeWithText("Daftar").performClick()
        surat.assertIsSelected().assertIsDisplayed()
        layar.onNodeWithText("Juz").performClick()
        layar.activityRule.scenario.onActivity { aktivitas -> aktivitas.onBackPressedDispatcher.onBackPressed() }
        tungguAyat("٤٦")
        assertEquals(posisiAyat, posisiDalamDaftar(ayat))

        layar.onNode(hasText("Salat & Arah") and hasClickAction()).performClick().assertIsSelected()
        layar.onNodeWithContentDescription("Kembali").performClick()
        tungguAyat("٤٦")
        assertEquals(posisiAyat, posisiDalamDaftar(ayat))

        layar.onNodeWithText("Daftar").performClick()
        layar.onNodeWithText("Juz").assertIsSelected()
        layar.onNodeWithText("Surat").performClick()
        surat.assertIsDisplayed().performClick()
        tungguAyat("١")
        ayat.assertDoesNotExist()
        layar.onNodeWithText("Baca").performClick().assertIsSelected()
        val skenario = layar.activityRule.scenario
        skenario.onActivity { aktivitas -> aktivitas.onBackPressedDispatcher.onBackPressed() }
        layar.waitUntil(5_000) { skenario.state < Lifecycle.State.RESUMED }
    }

    @Test
    fun juzDanGulirIndeksBertahanSaatAktivitasDibuatUlang() {
        val preferensi = Pref.dari(layar.activity)
        val modeAwal = preferensi.getString("mode", null)
        layar.onNodeWithText("Juz").performClick()
        layar.onNode(hasScrollToIndexAction()).performScrollToIndex(19)
        val juz = layar.onNodeWithText("Juz ٢٠")
        val posisiJuz = posisiDalamDaftar(juz)
        layar.activityRule.scenario.recreate()
        layar.onNodeWithText("Daftar").assertIsSelected()
        layar.onNodeWithText("Juz").assertIsSelected()
        assertEquals(posisiJuz, posisiDalamDaftar(juz))
        juz.performClick()
        layar.onNodeWithText("Juz ke ٢٠").assertIsDisplayed()
        tungguAyat("٦٠")
        layar.onNodeWithText("اَمَّنْ خَلَقَ السَّمٰوٰتِ", substring = true).assertIsDisplayed()
        layar.onNodeWithText("Daftar").performClick()
        juz.assertIsDisplayed().assertIsSelected()
        layar.onNodeWithText("Baca").performClick()
        tungguAyat("٦٠")
        assertEquals(modeAwal, preferensi.getString("mode", null))
    }

    private fun posisiDalamDaftar(baris: SemanticsNodeInteraction) =
        baris.assertIsDisplayed().getUnclippedBoundsInRoot().top -
                layar.onNode(hasScrollToIndexAction()).getUnclippedBoundsInRoot().top

    private fun tungguAyat(nomor: String) {
        layar.waitUntil(15_000) {
            layar.onAllNodesWithText(nomor).fetchSemanticsNodes().isNotEmpty()
        }
        layar.onNodeWithText(nomor).assertIsDisplayed()
    }
}