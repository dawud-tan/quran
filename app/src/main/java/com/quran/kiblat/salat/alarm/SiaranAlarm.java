package com.quran.kiblat.salat.alarm;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.content.ContextCompat;

import com.quran.kiblat.salat.lokasi.Alamat;
import com.quran.kiblat.salat.umum.Pref;

/**
 * Penerima alarm dari {@link PenjadwalAdzan}: meneruskan ekstranya ke servis
 * latar depan yang membunyikan alarm.
 * <p>
 * Dua turunannya sengaja tetap dua kelas (dua komponen di manifest).
 * PendingIntent keduanya memakai kode permintaan yang sama, dan hanya
 * komponennya yang membuat keduanya dua alarm yang terpisah — sehingga
 * PenjadwalAdzan bisa memasang yang satu sambil mencabut yang lain.
 */
abstract class SiaranAlarm extends BroadcastReceiver {

    /**
     * Servis yang dijalankan saat alarm ini berbunyi.
     */
    protected abstract Class<? extends Service> servis();

    @Override
    public final void onReceive(Context context, Intent intent) {
        String lokasi = PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_LOKASI);
        if (lokasi.isEmpty()) {
            lokasi = Alamat.tersimpan(Pref.dari(context));
        }
        // Dimulai dari alarm tepat waktu, jadi boleh memulai servis latar
        // depan walaupun aplikasinya sedang di latar belakang.
        ContextCompat.startForegroundService(context, new Intent(context, servis())
                .putExtra(PenjadwalAdzan.EKSTRA_NAMA, PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_NAMA))
                .putExtra(PenjadwalAdzan.EKSTRA_WAKTU, PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_WAKTU))
                .putExtra(PenjadwalAdzan.EKSTRA_TANGGAL, PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_TANGGAL))
                .putExtra(PenjadwalAdzan.EKSTRA_LOKASI, lokasi));
    }
}