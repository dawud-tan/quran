package com.quran.kiblat.salat.ui

import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.platform.app.InstrumentationRegistry
import com.quran.kiblat.salat.AktivitasUtama
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class UjiShalawat {
    @get:Rule
    val layar = createAndroidComposeRule<AktivitasUtama>()

    @Test
    fun bukaKeduaShalawatDanPulihkanPosisiBaca() {
        if (layar.onAllNodesWithText("Nanti").fetchSemanticsNodes().isNotEmpty()) {
            layar.onNodeWithText("Nanti").performClick()
        }
        val daftar = layar.onNode(hasScrollToIndexAction())
        layar.onNodeWithText("Daftar").performClick()
        layar.onNodeWithText("Surat").performClick()
        daftar.performScrollToIndex(8)
        layar.onNodeWithText("At-Taubah (التوبة)").performClick()
        tungguDaftar()
        daftar.performScrollToIndex(45)
        val ayat = layar.onNodeWithText("٤٦")
        val posisi = ayat.assertIsDisplayed().getUnclippedBoundsInRoot().top -
                daftar.getUnclippedBoundsInRoot().top

        val menu = layar.onNode(hasText("Shalawat") and hasClickAction())
        menu.performClick().assertIsSelected()
        val pilihan = listOf(
            "Shalawat Munjiyat" to "اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ",
            "Shalawat Nariyah" to "اَللّٰهُمَّ صَلِّ صَلَاةً كَامِلَةً"
        )
        val daftarShalawat = layar.onNode(hasTestTag("daftar-shalawat"))
        val entri =
            layar.onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag("daftar-shalawat")))
        daftarShalawat.assertIsDisplayed()
        entri.assertCountEquals(2)
        for ((urutan, bacaan) in pilihan.withIndex()) {
            val (judul, pembuka) = bacaan
            entri[urutan].assertTextEquals(judul).performClick()
            layar.onNodeWithText(judul).assertIsDisplayed()
            tungguDaftar()
            layar.onNodeWithText(pembuka, substring = true).assertIsDisplayed()
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            entri.assertCountEquals(2)
        }
        layar.onNodeWithContentDescription("Kembali").performClick()
        layar.onNodeWithText("Baca").assertIsSelected()
        tungguDaftar()
        assertEquals(
            posisi, ayat.assertIsDisplayed().getUnclippedBoundsInRoot().top -
                    daftar.getUnclippedBoundsInRoot().top
        )
    }

    @Test
    fun kelimaTujuanDapatDipilihDanLabelUtuh() {
        if (layar.onAllNodesWithText("Nanti").fetchSemanticsNodes().isNotEmpty()) {
            layar.onNodeWithText("Nanti").performClick()
        }
        for (nama in listOf("Daftar", "Salat & Arah", "Tahlil & Yasin", "Shalawat", "Baca")) {
            val tujuan = layar.onNode(hasText(nama) and isSelectable())
            tujuan.assertIsDisplayed().performClick().assertIsSelected()
            val tataLetak = mutableListOf<TextLayoutResult>()
            tujuan.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(tataLetak) }
            val label = tataLetak.single()
            assertEquals(nama, label.layoutInput.text.text)
            assertFalse(nama, label.didOverflowHeight)
            assertEquals(nama, nama.length, label.getLineEnd(label.lineCount - 1))
            for (baris in 0 until label.lineCount) {
                assertFalse(nama, label.isLineEllipsized(baris))
                // Pada API 24 lebar hasil ukur dan tepi baris dapat berbeda satu piksel.
                assertTrue(
                    "$nama: ${label.getLineLeft(baris)}..${label.getLineRight(baris)} " +
                            "dalam ${label.size.width} piksel", label.getLineLeft(baris) >= -1f &&
                            label.getLineRight(baris) <= label.size.width + 1f
                )
            }
        }
    }

    private fun tungguDaftar() {
        layar.waitUntil(15_000) {
            layar.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().size == 1
        }
    }
}