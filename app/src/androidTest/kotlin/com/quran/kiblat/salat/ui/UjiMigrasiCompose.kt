package com.quran.kiblat.salat.ui

import android.content.ContextWrapper
import android.content.Intent
import android.content.SharedPreferences
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.quran.kiblat.salat.alarm.LayarDering
import com.quran.kiblat.salat.izin.PengaturanIzin
import com.quran.kiblat.salat.ui.ayat.LayarAyat
import com.quran.kiblat.salat.ui.ayat.PosisiBaca
import com.quran.kiblat.salat.umum.Pref
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Periksa menu sentuh, terjemahan sesudah rekreasi, dan kompatibilitas penanda baca. */
class UjiMigrasiCompose {
    @get:Rule
    val layar = createComposeRule()
    private val konteks =
        object : ContextWrapper(InstrumentationRegistry.getInstrumentation().targetContext) {
            override fun getSharedPreferences(nama: String, mode: Int): SharedPreferences =
                super.getSharedPreferences("uji_compose_$nama", mode)
        }

    @Before
    fun bersihkanSimpananUji() {
        Pref.dari(konteks).edit().clear().commit()
    }

    @Test
    fun layarDeringMenampilkanWaktuDanBisaDimatikan() {
        var dimatikan = false
        layar.setContent {
            TemaQuran { LayarDering("Waktu isya 18:59:30", "Jakarta") { dimatikan = true } }
        }
        layar.onNodeWithText("Waktu isya 18:59:30").assertIsDisplayed()
        layar.onNodeWithText("Matikan").performClick()
        layar.runOnIdle { assertEquals(true, dimatikan) }
    }

    @Test
    fun sakelarPengecualianBateraiMengikutiAndroidDanMembukaSetelan() {
        var setelan: Intent? = null
        val konteksUji = object : ContextWrapper(konteks) {
            override fun startActivity(intent: Intent) {
                setelan = intent
            }
        }
        val bebasBaterai = konteksUji.getSystemService(PowerManager::class.java)!!
            .isIgnoringBatteryOptimizations(konteksUji.packageName)
        layar.setContent {
            val pemilikRegistri = checkNotNull(LocalActivityResultRegistryOwner.current)
            CompositionLocalProvider(
                LocalContext provides konteksUji,
                LocalActivityResultRegistryOwner provides pemilikRegistri
            ) {
                TemaQuran { PengaturanIzin {} }
            }
        }
        val sakelar = layar.onNode(hasText("Pengecualian optimasi baterai") and isToggleable())
        sakelar.performScrollTo()
        if (bebasBaterai) sakelar.assertIsOn() else sakelar.assertIsOff()
        sakelar.performClick()
        layar.runOnIdle {
            assertEquals(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, setelan?.action)
            assertEquals(null, setelan?.data)
        }
        if (bebasBaterai) sakelar.assertIsOn() else sakelar.assertIsOff()
    }

    @Test
    fun terjemahanTetapTerbukaSesudahRekreasi() {
        val pemulihan = StateRestorationTester(layar)
        pemulihan.setContent {
            CompositionLocalProvider(LocalContext provides konteks) {
                TemaQuran { LayarAyat(1, 0, 0, "Al-Fatihah") }
            }
        }
        tungguAyat()
        layar.onAllNodesWithText("⋮")[0].performClick()
        layar.onNodeWithText("Terjemahan").performClick()
        layar.onNodeWithText("Terjemahan surat Al-Fatihah ayat ke 1").assertIsDisplayed()
        pemulihan.emulateSavedInstanceStateRestore()
        tungguAyat()
        layar.onNodeWithText("Terjemahan surat Al-Fatihah ayat ke 1").assertIsDisplayed()
        layar.onNodeWithText("Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang.")
            .assertIsDisplayed()
        layar.onNodeWithText("Ok 👌").performClick()
        layar.onNodeWithText("Terjemahan surat Al-Fatihah ayat ke 1").assertDoesNotExist()
    }

    @Test
    fun penandaMemakaiKunciSimpananLama() {
        layar.setContent {
            CompositionLocalProvider(LocalContext provides konteks) {
                TemaQuran { LayarAyat(1, 0, 0, "Al-Fatihah") }
            }
        }
        tungguAyat()
        layar.onAllNodesWithText("⋮")[0].performClick()
        layar.onNodeWithText("Tandai terakhir dibaca").performClick()
        layar.runOnIdle {
            val preferensi = Pref.dari(konteks)
            assertEquals("id_surat", preferensi.getString("mode", null))
            val argumen = PosisiBaca.argumenAwal(preferensi)
            assertEquals(1, argumen.getInt(PosisiBaca.ARG_SURAT))
            assertEquals(0, argumen.getInt(PosisiBaca.ARG_POSISI))
            assertEquals("Al-Fatihah", argumen.getString(PosisiBaca.ARG_JUDUL))
        }
    }

    @Test
    fun suratYangTidakAdaMenampilkanPesan() {
        layar.setContent { TemaQuran { LayarAyat(115, 0, 0, "") } }
        val pesan = "Teks surat tidak dapat dibaca."
        layar.waitUntil(10_000) {
            layar.onAllNodesWithText(pesan).fetchSemanticsNodes().isNotEmpty()
        }
        layar.onNodeWithText(pesan).assertIsDisplayed()
    }

    @Test
    fun latihanSuratDanJuzMenutupPilihanSebelumnya() {
        val juz = androidx.compose.runtime.mutableIntStateOf(0)
        layar.setContent { TemaQuran { LayarAyat(1, juz.intValue, 0, "Al-Fatihah") } }
        fun buka(indeks: Int) {
            tungguAyat()
            layar.onAllNodesWithText("⋮")[indeks].performClick()
            layar.onNodeWithText("Latihan Bacaan").performClick()
        }

        val pertama = "Latihan Bacaan · Al-Fatihah 1"
        val siapkan = layar.onNodeWithText("Setuju dan siapkan")
        val tanggal = layar.onNodeWithText("Tanggal lahir (DDMMTTTT)")
        val format = DateTimeFormatter.ofPattern("ddMMuuuu")
        val hariIni = LocalDate.now()
        buka(0)
        layar.onNodeWithText(pertama).assertIsDisplayed()
        siapkan.assertDoesNotExist()
        tanggal.performTextInput("31022000")
        layar.onNodeWithText("Lanjut").performClick()
        layar.onNodeWithText("Masukkan tanggal lahir yang sah.").assertIsDisplayed()
        siapkan.assertDoesNotExist()
        layar.onNodeWithText("Kembali membaca").performClick()

        buka(0)
        tanggal.performTextInput(hariIni.minusYears(18).plusDays(1).format(format))
        layar.onNodeWithText("Lanjut").performClick()
        layar.onNodeWithText(
            "Latihan Bacaan tersedia untuk peserta berusia 18 tahun ke atas.",
            substring = true
        )
            .assertIsDisplayed()
        siapkan.assertDoesNotExist()
        layar.onNodeWithText("Mulai").assertDoesNotExist()
        layar.onNodeWithText("Pengaturan donasi").assertDoesNotExist()
        layar.onNodeWithText("Kembali membaca").performClick()

        layar.runOnIdle { juz.intValue = 1 }
        buka(0)
        layar.onNodeWithText(pertama).assertIsDisplayed()
        siapkan.assertDoesNotExist()
        tanggal.performTextInput(hariIni.minusYears(18).format(format))
        layar.onNodeWithText("Lanjut").performClick()
        layar.onNodeWithText(
            "Sejak penyiapan, Quran Lab menerima statistik wajib",
            substring = true
        )
            .assertExists()
        siapkan.assertIsDisplayed()
        layar.onNodeWithText("Kembali membaca").performClick()
        buka(1)
        layar.onNodeWithText(pertama).assertDoesNotExist()
        layar.onNodeWithText("Latihan Bacaan · Al-Fatihah 2").assertIsDisplayed()
    }

    private fun tungguAyat() {
        layar.waitUntil(timeoutMillis = 10_000) {
            layar.onAllNodesWithText("⋮").fetchSemanticsNodes().isNotEmpty()
        }
    }
}