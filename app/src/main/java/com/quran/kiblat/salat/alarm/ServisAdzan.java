package com.quran.kiblat.salat.alarm;

import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.os.IBinder;

import androidx.annotation.Nullable;

import com.quran.kiblat.salat.R;
import com.quran.kiblat.salat.umum.Pref;

/**
 * Adzan tepat pada waktunya, diputar MediaPlayer dari res/raw. Berhenti
 * sendiri begitu adzannya habis.
 */
public class ServisAdzan extends Service {
    private MediaSession mediaSession;
    private MediaPlayer pemutar;

    /**
     * Dipakai tombol di AktivitasDering dan oleh {@link SiaranMatikan}.
     * Adzan tidak menaikkan volume, jadi cukup stopService.
     */
    public static void matikan(Context context) {
        context.stopService(new Intent(context, ServisAdzan.class));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mediaSession = PembantuServis.buatSesi(this, "ServisAdzan", this::panggilAdzan);
    }

    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        String nama = PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_NAMA);
        String waktu = PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_WAKTU);
        String lokasitks = PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_LOKASI);

        Notification notifikasi = PembantuServis.siapkanNotifikasi(this, nama,
                "adzan", "Waktu " + nama + " " + waktu, lokasitks, false, mediaSession);

        PembantuServis.mulaiLatarDepan(this, notifikasi);
        PenjadwalAdzan.catatBunyi(Pref.dari(this), nama,
                PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_TANGGAL), false);
        PenjadwalAdzan.segarkanJadwal(this, true);
        ServisLokasiAdzan.mulai(this);

        // Baru diputar sesudah servisnya di latar depan: mulai Android 17
        // pemutaran dari latar belakang tanpa servis latar depan dibisukan.
        int adzan = nama.equals("subuh") ? R.raw.adzan_subuh_syech : R.raw.adzan_reguler_syech;
        lepasPemutar();
        pemutar = PembantuServis.putar(this, adzan, mediaSession, this::panggilAdzan);
        if (pemutar == null) {
            panggilAdzan();
        }
        return START_NOT_STICKY;
    }

    /**
     * Menutup servis. Jadwal berikutnya dihitung ulang di onDestroy, yang
     * dilewati semua jalan keluar — termasuk penghentian dari AktivitasDering
     * dan dari notifikasi.
     */
    private void panggilAdzan() {
        lepasPemutar();
        stopSelf();
    }

    private void lepasPemutar() {
        if (pemutar != null) {
            pemutar.release();
            pemutar = null;
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onTaskRemoved(@Nullable Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        if (pemutar == null) {
            stopSelf();
        }
    }

    @Override
    public void onDestroy() {
        // Dulu lewat LocationWorker. Sekarang lokasinya cuma dibaca dari
        // tembolok, jadi selesai seketika di sini; WorkManager hanya menambah
        // jeda, dan di Android 10-11 pekerjaan expedited tanpa
        // getForegroundInfo() bisa mogok.
        lepasPemutar();
        mediaSession.release();
        PenjadwalAdzan.segarkanJadwal(this, true);
        super.onDestroy();
    }
}
