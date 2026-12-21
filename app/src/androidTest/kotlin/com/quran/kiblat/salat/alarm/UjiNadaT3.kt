package com.quran.kiblat.salat.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.session.MediaSession
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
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

    @Test
    fun saluranPengingatDiredamTanpaMembukaBlokir() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        val konteks = InstrumentationRegistry.getInstrumentation().targetContext
        val servis = object : Service() {
            init {
                attachBaseContext(konteks)
            }

            override fun onBind(intent: Intent?) = null
        }
        val pengelola = konteks.getSystemService(NotificationManager::class.java)
        val sesi = MediaSession(konteks, "UjiNadaT3")
        try {
            val tingkat =
                listOf(NotificationManager.IMPORTANCE_HIGH, NotificationManager.IMPORTANCE_NONE)
            for (kepentingan in tingkat) {
                val lama = "uji_pengulang_t3_$kepentingan"
                val hening = "${lama}_hening"
                try {
                    pengelola.createNotificationChannel(
                        NotificationChannel(lama, lama, kepentingan).apply { enableVibration(true) }
                    )
                    val notifikasi = PembantuServis.siapkanNotifikasi(
                        servis, lama, "Uji pengingat", "Uji", "", true, sesi
                    )
                    val diblokir = kepentingan == NotificationManager.IMPORTANCE_NONE
                    assertEquals(if (diblokir) lama else hening, notifikasi.channelId)
                    val aktual =
                        checkNotNull(pengelola.getNotificationChannel(notifikasi.channelId))
                    assertEquals(kepentingan, aktual.importance)
                    if (!diblokir) {
                        assertNull(aktual.sound)
                        assertFalse(aktual.shouldVibrate())
                    }
                } finally {
                    pengelola.deleteNotificationChannel(hening)
                    pengelola.deleteNotificationChannel(lama)
                }
            }
        } finally {
            sesi.release()
        }
    }
}