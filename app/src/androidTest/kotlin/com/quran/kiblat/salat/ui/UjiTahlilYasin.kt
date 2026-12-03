package com.quran.kiblat.salat.ui

import android.view.KeyEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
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
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.platform.app.InstrumentationRegistry
import com.quran.kiblat.salat.AktivitasUtama
import com.quran.kiblat.salat.ui.wirid.bacaYasinFadlilah
import com.quran.kiblat.salat.ui.ayat.teksAset
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.security.MessageDigest

class UjiTahlilYasin {
    @get:Rule
    val layar = createAndroidComposeRule<AktivitasUtama>()

    @Test
    fun asetDanSisipanMengikutiSumber() = runBlocking {
        val sumber = JSONObject(teksAset("Surat/36.json")).getJSONArray("data")
        val yasin = bacaYasinFadlilah()
        assertEquals((0..83).toList(), yasin.map { (ayat, _) -> ayat.ayatke })
        assertEquals(83, sumber.length())
        for (nomor in 1..83) {
            val ayat = yasin[nomor].first
            val sumberAyat = sumber.getJSONObject(nomor - 1)
            assertEquals(sumberAyat.getInt("ayah"), ayat.ayatke)
            assertEquals(sumberAyat.getString("arabic"), ayat.arab)
        }
        val letak = yasin.flatMap { (ayat, sisipan) ->
            sisipan.map { tambahan ->
                Triple(
                    ayat.ayatke,
                    tambahan.kali,
                    tambahan.ulangan.isNotEmpty()
                )
            }
        }
        assertEquals(
            listOf(
                Triple(0, 1, false),
                Triple(1, 6, true),
                Triple(9, 3, false),
                Triple(9, 1, true),
                Triple(27, 1, false),
                Triple(27, 1, false),
                Triple(27, 1, true),
                Triple(38, 10, true),
                Triple(38, 2, false),
                Triple(38, 1, true),
                Triple(58, 10, true),
                Triple(58, 3, false),
                Triple(71, 3, false),
                Triple(78, 3, false),
                Triple(80, 1, true),
                Triple(80, 1, true),
                Triple(80, 3, false),
                Triple(83, 1, false),
                Triple(83, 1, false),
                Triple(83, 1, false),
                Triple(83, 1, false),
                Triple(83, 1, false)
            ), letak
        )
        assertTrue(yasin[80].second.all { it.doa.isNotBlank() })

        // Patokan isi dan harakat masing-masing edisi.
        val patokan = mapOf(
            "tahlil.json" to "b99850dbebf7721502ea4e94be6a15978fdcf6caad080604f12beaaa86fea8bb",
            "yasin_fadlilah.json" to "a8f259f7f7dd1950db0d801240a7966e5338e417ca3ff73179d08e5c1f2d7bf0"
        )
        for ((nama, hash) in patokan) {
            // Patokan memakai JSON berindentasi dua spasi dengan baris baru di akhir.
            val data = (JSONArray(teksAset(nama)).toString(2) + "\n").toByteArray()
            val hasil = MessageDigest.getInstance("SHA-256").digest(data)
                .joinToString("") { "%02x".format(it.toInt() and 0xff) }
            assertEquals(nama, hash, hasil)
        }
    }

    @Test
    fun bukaKeduaBacaanDanKembaliKeGulirPembaca() {
        if (layar.onAllNodesWithText("Nanti").fetchSemanticsNodes().isNotEmpty()) {
            layar.onNodeWithText("Nanti").performClick()
        }
        layar.onNodeWithText("Daftar").performClick()
        layar.onNodeWithText("Surat").performClick()
        daftar().performScrollToIndex(8)
        layar.onNodeWithText("At-Taubah (التوبة)").performClick()
        layar.onNodeWithText("Surat At-Taubah").assertIsDisplayed()
        tungguDaftar()
        daftar().performScrollToIndex(45)
        val ayatAwal = layar.onNodeWithText("٤٦")
        val posisi = posisiDalamDaftar(ayatAwal)

        val menu = layar.onNode(hasText("Tahlil & Yasin") and hasClickAction())
        menu.performClick().assertIsSelected()
        val tahlil = layar.onNodeWithText("Tahlil")
        val ringkas = layar.onNodeWithText("Ringkas")
        tahlil.assertIsSelected()
        ringkas.assertIsSelected()
        tungguDaftar()
        layar.onNodeWithText("إِلَى حَضْرَةِ النَّبِيِّ", substring = true).assertIsDisplayed()
        val bagianLengkap = hasText("لِلّٰهِ مَا فِى السَّمٰوٰتِ", substring = true)
        daftar().performScrollToIndex(15)
        layar.onNodeWithText("أَسْتَغْفِرُ اللهَ", substring = true).assertIsDisplayed()
        layar.onNode(bagianLengkap).assertDoesNotExist()
        layar.onNodeWithText("Lengkap").performClick().assertIsSelected()
        daftar().performScrollToNode(bagianLengkap)
        layar.onNode(bagianLengkap).assertIsDisplayed()
        daftar().performScrollToNode(hasText("رَبَّنَا أَرِنَا الْحَقَّ", substring = true))
        layar.onNodeWithText("رَبَّنَا أَرِنَا الْحَقَّ", substring = true).assertIsDisplayed()

        val yasinTab = layar.onNodeWithText("Yasin Fadlilah")
        yasinTab.performClick().assertIsSelected()
        ringkas.assertDoesNotExist()
        tungguDaftar()
        val yasin = runBlocking { bacaYasinFadlilah() }
        layar.onNodeWithText(yasin[0].second.single().doa).assertIsDisplayed()
        daftar().performScrollToIndex(2)
        layar.onNodeWithText("١").assertIsDisplayed()
        layar.onNodeWithText(yasin[1].first.arab).assertIsDisplayed()
        val pengulangan = List(6) { yasin[1].second.single().ulangan }.joinToString(" ")
        val tataLetak = mutableListOf<TextLayoutResult>()
        layar.onNodeWithText(pengulangan).assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(tataLetak) }
        assertEquals(Color(0xFF767676), tataLetak.single().layoutInput.style.color)
        for (nomor in listOf(38, 58)) {
            val lafaz = yasin[nomor].second.first().ulangan
            val teks = List(10) { lafaz }.joinToString(". ", postfix = ".")
            daftar().performScrollToNode(hasText(teks))
            layar.onNodeWithText(teks).assertIsDisplayed()
        }
        val doaKeselamatan = "${yasin[58].second.last().doa} ×٣"
        daftar().performScrollToNode(hasText(doaKeselamatan))
        layar.onNodeWithText(doaKeselamatan).assertIsDisplayed()
        val petikanAyat81 = yasin[80].second.take(2).map { "${it.ulangan} ${it.doa}" }
        for (teks in petikanAyat81) {
            daftar().performScrollToNode(hasText(teks))
            layar.onNodeWithText(teks).assertIsDisplayed()
        }

        layar.onNodeWithContentDescription("Menu aplikasi").performClick()
        layar.onNodeWithText("Izin Aplikasi").performClick()
        layar.onNodeWithText("Izin Aplikasi").assertIsDisplayed()
        kembali()
        layar.onNodeWithText(petikanAyat81.last()).assertIsDisplayed()
        tahlil.performClick().assertIsSelected()
        tungguDaftar()
        layar.onNodeWithText("Lengkap").assertIsSelected()
        layar.onNodeWithText("رَبَّنَا أَرِنَا الْحَقَّ", substring = true).assertIsDisplayed()
        yasinTab.performClick().assertIsSelected()
        tungguDaftar()
        layar.onNodeWithText(petikanAyat81.last()).assertIsDisplayed()
        kembali()
        layar.onNodeWithText("Baca").assertIsSelected()
        tungguDaftar()
        assertEquals(posisi, posisiDalamDaftar(ayatAwal))
    }

    private fun kembali() {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        layar.waitForIdle()
    }

    private fun daftar() = layar.onNode(hasScrollToIndexAction())

    private fun tungguDaftar() {
        layar.waitUntil(15_000) {
            layar.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().size == 1
        }
    }

    private fun posisiDalamDaftar(baris: SemanticsNodeInteraction) =
        baris.assertIsDisplayed()
            .getUnclippedBoundsInRoot().top - daftar().getUnclippedBoundsInRoot().top
}
