package com.quran.kiblat.salat.ui

import android.app.AlarmManager
import android.view.KeyEvent
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.quran.kiblat.salat.AktivitasUtama
import com.quran.kiblat.salat.alarm.PenjadwalAdzan
import com.quran.kiblat.salat.hisab.teksWeton
import com.quran.kiblat.salat.izin.Izin
import com.quran.kiblat.salat.jadwal.JadwalSalat
import com.quran.kiblat.salat.lokasi.Lokasi
import com.quran.kiblat.salat.ui.kompas.teksKamariah
import com.quran.kiblat.salat.umum.Pref
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

class UjiNavigasiSalat {
    @get:Rule
    val layar = createAndroidComposeRule<AktivitasUtama>()

    @Before
    fun lewatiPenjelasanIzinAwal() {
        if (layar.onAllNodesWithText("Nanti").fetchSemanticsNodes().isNotEmpty()) {
            layar.onNodeWithText("Nanti").performClick()
        }
    }

    @Test
    fun semuaArahKembaliKeSalatDanArah() {
        bukaHub()
        listOf("Arah Kiblat", "Arah Terbit", "Arah Tenggelam").forEach { nama ->
            pilihBaris(nama)
            layar.onNodeWithContentDescription("Mata angin").assertExists()
            layar.onNode(hasText(nama) and isHeading()).assertIsDisplayed()
            layar.onNode(hasText("Salat & Arah") and isSelected()).assertIsDisplayed()
            if (nama == "Arah Terbit") {
                layar.activityRule.scenario.recreate()
                layar.onNodeWithContentDescription("Mata angin").assertExists()
                layar.onNode(hasText("Salat & Arah") and isSelected()).assertIsDisplayed()
            }
            if (layar.onAllNodesWithText("Mengerti").fetchSemanticsNodes().isNotEmpty()) {
                layar.onNodeWithText("Mengerti").performClick()
            }
            layar.onNodeWithText("Azimut dari utara sejati").performScrollTo().assertIsDisplayed()
            val keterangan =
                if (nama == "Arah Kiblat") "Jadwal salat" else nama.replace("Arah", "Waktu")
            layar.onNodeWithText(keterangan).performScrollTo().assertIsDisplayed()
            layar.onNodeWithText("Medan magnet").performScrollTo().assertIsDisplayed()
            if (nama == "Arah Kiblat") kembali()
            else layar.onNodeWithContentDescription("Kembali").performClick()
            layar.onNodeWithContentDescription("Mata angin").assertDoesNotExist()
            layar.onNodeWithText("Arah Kiblat").assertExists()
        }
        kembali()
        layar.onNodeWithText("Baca").assertIsSelected()
    }

    @Test
    fun dialogDanMenuKembaliKePemanggil() {
        bukaHub()
        pilihBaris("Ketepatan Kompas")
        layar.onNodeWithText("Ketepatan Arah Kiblat").assertIsDisplayed()
        layar.activityRule.scenario.recreate()
        layar.onNodeWithText("Ketepatan Arah Kiblat").assertIsDisplayed()
        kembali()
        layar.onNodeWithText("Ketepatan Arah Kiblat").assertDoesNotExist()

        pilihBaris("Pengaturan Adzan")
        layar.onNodeWithText("Simpan").assertIsDisplayed()
        kembali()
        layar.onNodeWithText("Simpan").assertDoesNotExist()
        layar.onNode(hasText("Salat & Arah") and isSelected()).assertIsDisplayed()

        layar.onNodeWithContentDescription("Menu aplikasi").performClick()
        val diMenu = hasAnyAncestor(isPopup())
        layar.onAllNodes(diMenu and hasClickAction()).assertCountEquals(1)
        layar.onNode(diMenu and hasText("Izin Aplikasi")).performClick()
        layar.onNodeWithText("Izin Aplikasi").assertIsDisplayed()
        kembali()
        layar.onNodeWithText("Izin Aplikasi").assertDoesNotExist()
        layar.onNode(hasText("Salat & Arah") and isSelected()).assertIsDisplayed()
    }

    @Test
    fun simpanAdzanMembatalkanAlarmYangSudahTerpasang() {
        val aktivitas = layar.activity
        assumeTrue(Izin.alarmTepat(aktivitas))
        val preferensi = Pref.dari(aktivitas)
        val alarm = aktivitas.getSystemService(AlarmManager::class.java)
        val jumlah = JadwalSalat.jumlahAdzan()
        val pilihanAwal = BooleanArray(jumlah) { JadwalSalat.adzanAktif(preferensi, it) }
        val ihtiyati = JadwalSalat.ihtiyati(preferensi)
        val bayangan = JadwalSalat.bayanganAshar(preferensi)
        try {
            layar.runOnIdle {
                JadwalSalat.simpanSetelan(
                    preferensi,
                    BooleanArray(jumlah) { it == 0 },
                    ihtiyati,
                    bayangan
                )
                PenjadwalAdzan.cekJadwal(aktivitas, Lokasi.terakhir(preferensi))
            }
            checkNotNull(alarm.nextAlarmClock)
            bukaHub()
            pilihBaris("Pengaturan Adzan")
            layar.onNode(isToggleable() and hasText("Subuh")).performScrollTo().assertIsOn()
                .performClick()
            layar.onNodeWithText("Simpan").performClick()
            layar.runOnIdle {
                check(!JadwalSalat.adaAdzanAktif(preferensi))
                assertNull(alarm.nextAlarmClock)
            }
            layar.onNode(hasText("Salat & Arah") and isSelected()).assertIsDisplayed()
        } finally {
            layar.runOnIdle {
                JadwalSalat.simpanSetelan(preferensi, pilihanAwal, ihtiyati, bayangan)
                PenjadwalAdzan.cekJadwal(aktivitas, Lokasi.terakhir(preferensi))
            }
        }
    }

    @Test
    fun kamariahTabularPadaAwalRamadan1445() {
        // Kalender sipil tabular maju sehari dari hasil sidang isbat Indonesia saat itu.
        val awal = teksKamariah(LocalDate.of(2024, 3, 11)).replace("Ramadhan", "Ramadan")
        val berikutnya = teksKamariah(LocalDate.of(2024, 3, 12)).replace("Ramadhan", "Ramadan")
        assertEquals("1 Ramadan 1445 H (perkiraan)", awal)
        assertEquals("2 Ramadan 1445 H (perkiraan)", berikutnya)
    }

    @Test
    fun jadwalMelintasiBatasBulanDanPulihSesudahRekreasi() {
        val aktivitas = layar.activity
        val preferensi = Pref.dari(aktivitas)
        val hariIni = LocalDate.now()
        val awalBulan = if (hariIni.dayOfMonth <= hariIni.lengthOfMonth() / 2) {
            hariIni.withDayOfMonth(1)
        } else {
            hariIni.plusMonths(1).withDayOfMonth(1)
        }
        val akhirBulanLalu = awalBulan.minusDays(1)
        val sebelumnya = layar.onNodeWithContentDescription("Hari sebelumnya")
        val berikutnya = layar.onNodeWithContentDescription("Hari berikutnya")
        val pemformat = DateTimeFormatter.ofPattern("d MMMM uuuu", Locale.forLanguageTag("id-ID"))

        bukaHub()
        pilihBaris("Arah Kiblat")
        tutupPeringatanKompas()
        val koordinat = Lokasi.terakhir(preferensi)
        fun periksaTanggal(tanggal: LocalDate) {
            layar.onNodeWithText(tanggal.format(pemformat)).performScrollTo().assertIsDisplayed()
        }

        fun periksaJadwal(tanggal: LocalDate) {
            val waktu = checkNotNull(
                JadwalSalat.hitung(
                    preferensi, koordinat, tanggal.atTime(12, 0).atZone(ZoneId.systemDefault())
                )
            )
            repeat(JadwalSalat.jumlahAdzan()) { urutan ->
                val teks = waktu[JadwalSalat.indeksAdzan(urutan)]
                    .format(DateTimeFormatter.ofPattern("HH:mm:ss z"))
                layar.onNodeWithText(teks).performScrollTo().assertIsDisplayed()
            }
        }

        periksaTanggal(hariIni)
        val weton = teksWeton(hariIni)
        layar.onNodeWithText(weton).performScrollTo().assertIsDisplayed()
        val batasKiri = sebelumnya.getUnclippedBoundsInRoot()
        val batasKanan = berikutnya.getUnclippedBoundsInRoot()
        val batasTanggal =
            layar.onNodeWithText(hariIni.format(pemformat)).getUnclippedBoundsInRoot()
        listOf(batasKiri, batasKanan).forEach { batas ->
            check(batas.right - batas.left >= 48.dp && batas.bottom - batas.top >= 48.dp)
        }
        check(batasKiri.right <= batasTanggal.left && batasKanan.left >= batasTanggal.right)
        periksaJadwal(hariIni)
        val jarak = ChronoUnit.DAYS.between(hariIni, awalBulan).toInt()
        val tombolKeAwalBulan = if (jarak < 0) sebelumnya else berikutnya
        repeat(kotlin.math.abs(jarak)) { tombolKeAwalBulan.performScrollTo().performClick() }
        periksaTanggal(awalBulan)
        sebelumnya.performScrollTo().performClick()
        periksaTanggal(akhirBulanLalu)
        periksaJadwal(akhirBulanLalu)
        layar.activityRule.scenario.recreate()
        tutupPeringatanKompas()
        periksaTanggal(akhirBulanLalu)
        periksaJadwal(akhirBulanLalu)
        berikutnya.performScrollTo().performClick()
        periksaTanggal(awalBulan)
        layar.onNodeWithText(teksKamariah(awalBulan)).performScrollTo().assertIsDisplayed()
        kembali()
        pilihBaris("Arah Kiblat")
        tutupPeringatanKompas()
        periksaTanggal(hariIni)
    }

    @Test
    fun penelusuranTanggalTidakMemasangUlangAlarm() {
        val aktivitas = layar.activity
        assumeTrue(Izin.alarmTepat(aktivitas))
        val preferensi = Pref.dari(aktivitas)
        val alarm = aktivitas.getSystemService(AlarmManager::class.java)
        val jumlah = JadwalSalat.jumlahAdzan()
        val pilihanAwal = BooleanArray(jumlah) { JadwalSalat.adzanAktif(preferensi, it) }
        val ihtiyati = JadwalSalat.ihtiyati(preferensi)
        val bayangan = JadwalSalat.bayanganAshar(preferensi)
        bukaHub()
        pilihBaris("Arah Kiblat")
        tutupPeringatanKompas()
        try {
            val penanda = layar.runOnIdle {
                JadwalSalat.simpanSetelan(
                    preferensi,
                    BooleanArray(jumlah) { it == 0 },
                    ihtiyati,
                    bayangan
                )
                PenjadwalAdzan.cekJadwal(aktivitas, Lokasi.terakhir(preferensi))
                val terpasang = checkNotNull(alarm.nextAlarmClock)
                // Geser pemicu agar pemasangan ulang pada jam aslinya dapat terdeteksi.
                val waktuUji = terpasang.triggerTime + 172_800_000
                alarm.setAlarmClock(
                    AlarmManager.AlarmClockInfo(waktuUji, terpasang.showIntent),
                    terpasang.showIntent
                )
                waktuUji
            }
            listOf("Hari berikutnya", "Hari sebelumnya", "Hari sebelumnya").forEach { keterangan ->
                layar.onNodeWithContentDescription(keterangan).performScrollTo().performClick()
                layar.runOnIdle { assertEquals(penanda, alarm.nextAlarmClock?.triggerTime) }
            }
        } finally {
            layar.runOnIdle {
                JadwalSalat.simpanSetelan(preferensi, pilihanAwal, ihtiyati, bayangan)
                PenjadwalAdzan.cekJadwal(aktivitas, Lokasi.terakhir(preferensi))
            }
        }
    }

    private fun tutupPeringatanKompas() {
        if (layar.onAllNodesWithText("Mengerti").fetchSemanticsNodes().isNotEmpty()) {
            layar.onNodeWithText("Mengerti").performClick()
        }
    }

    @Test
    fun snackbarDanBilahBawahTetapDapatDipakai() {
        assumeTrue(!Izin.alarmTepat(layar.activity))
        bukaHub()
        val atur = layar.onNodeWithText("Atur")
        val bilah = layar.onNode(hasText("Salat & Arah") and isSelected())
        atur.assertIsDisplayed()
        bilah.assertIsDisplayed()
        check(atur.getUnclippedBoundsInRoot().bottom <= bilah.getUnclippedBoundsInRoot().top)
        pilihBaris("Ketepatan Kompas")
        layar.onNodeWithText("Mengerti").performClick()
        atur.performClick()
        layar.onNodeWithText("Izin Aplikasi").assertIsDisplayed()
        kembali()
        bilah.assertIsDisplayed()
    }

    private fun bukaHub() {
        val tujuan = layar.onNode(hasText("Salat & Arah") and hasClickAction())
        tujuan.performClick().assertIsSelected()
        tujuan.performClick().assertIsSelected()
        layar.onNode(hasText("Salat & Arah") and isHeading()).assertIsDisplayed()
        layar.onNodeWithContentDescription("Mata angin").assertDoesNotExist()
    }

    private fun pilihBaris(nama: String) {
        layar.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(nama))
        layar.onNodeWithText(nama).performClick()
    }

    private fun kembali() {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        layar.waitForIdle()
    }
}