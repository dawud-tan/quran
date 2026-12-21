package com.quran.kiblat.salat.alarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ServiceCompat;
import androidx.core.location.LocationListenerCompat;
import androidx.core.location.LocationManagerCompat;
import androidx.core.location.LocationRequestCompat;

import com.quran.kiblat.salat.BuildConfig;
import com.quran.kiblat.salat.R;
import com.quran.kiblat.salat.izin.Izin;
import com.quran.kiblat.salat.jadwal.JadwalSalat;
import com.quran.kiblat.salat.lokasi.Lokasi;
import com.quran.kiblat.salat.umum.Pref;

/**
 * Mencari satu fix GPS untuk adzan yang sudah dijadwalkan dari lokasi terakhir.
 */
public class ServisLokasiAdzan extends Service implements LocationListenerCompat {

    private static final String SALURAN = "lokasi_adzan";
    private static final String AKSI_BERHENTI = BuildConfig.APPLICATION_ID + ".HENTIKAN_GPS_ADZAN";
    private static final long BATAS_MILIDETIK = 60_000;

    private final Handler penjadwal = new Handler(Looper.getMainLooper());
    private LocationManager pengelolaLokasi;
    private long mulaiPencarian;

    static void mulai(Context konteks) {
        if (dilarangMencari(konteks)) {
            return;
        }
        try {
            // Servis bunyi sudah di latar depan dari alarm tepat waktu.
            konteks.startService(new Intent(konteks, ServisLokasiAdzan.class));
        } catch (IllegalStateException | SecurityException gagal) {
            Log.w("ServisLokasiAdzan", "Android menolak memulai pencarian GPS", gagal);
        }
    }

    private static boolean dilarangMencari(Context konteks) {
        return !Izin.lokasiLatarAktif(konteks) || !Izin.lokasiTepat(konteks)
                || !JadwalSalat.adaAdzanAktif(Pref.dari(konteks))
                || !konteks.getSystemService(LocationManager.class).isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    @Override
    public int onStartCommand(Intent niat, int tanda, int idMulai) {
        if ((niat != null && AKSI_BERHENTI.equals(niat.getAction())) || dilarangMencari(this)) {
            akhiri();
        } else if (pengelolaLokasi == null) {
            try {
                int tipe = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                        ? ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION : 0;
                ServiceCompat.startForeground(this, 2, notifikasi(), tipe);
                pengelolaLokasi = getSystemService(LocationManager.class);
                mulaiPencarian = SystemClock.elapsedRealtimeNanos();
                LocationRequestCompat permintaan = new LocationRequestCompat.Builder(1_000)
                        .setQuality(LocationRequestCompat.QUALITY_HIGH_ACCURACY)
                        .setDurationMillis(BATAS_MILIDETIK)
                        .build();
                LocationManagerCompat.requestLocationUpdates(pengelolaLokasi, LocationManager.GPS_PROVIDER,
                        permintaan, this, penjadwal.getLooper());
                penjadwal.postDelayed(this::akhiri, BATAS_MILIDETIK);
            } catch (IllegalArgumentException | IllegalStateException | SecurityException gagal) {
                Log.w("ServisLokasiAdzan", "GPS adzan tidak tersedia", gagal);
                akhiri();
            }
        }
        return START_NOT_STICKY;
    }

    @SuppressWarnings("deprecation") // Notifikasi tanpa saluran untuk Android 7.
    private Notification notifikasi() {
        Notification.Builder pembuat;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager.class).createNotificationChannel(
                    new NotificationChannel(SALURAN, "Lokasi adzan", NotificationManager.IMPORTANCE_LOW));
            pembuat = new Notification.Builder(this, SALURAN);
        } else {
            pembuat = new Notification.Builder(this).setPriority(Notification.PRIORITY_LOW);
        }
        PendingIntent hentikan = PendingIntent.getService(this, 0,
                new Intent(this, ServisLokasiAdzan.class).setAction(AKSI_BERHENTI), PendingIntent.FLAG_IMMUTABLE);
        return pembuat.setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Mencari lokasi untuk jadwal adzan")
                .addAction(new Notification.Action.Builder(null, "Hentikan", hentikan).build())
                .setDeleteIntent(hentikan)
                .setOngoing(true)
                .build();
    }

    @Override
    public void onLocationChanged(@NonNull Location lokasi) {
        if (pengelolaLokasi == null || lokasi.getElapsedRealtimeNanos() < mulaiPencarian) {
            return;
        }
        akhiri();
        if (Izin.lokasiLatarAktif(this) && Izin.lokasiTepat(this)) {
            SharedPreferences preferensi = Pref.dari(this);
            Lokasi.simpan(preferensi, lokasi);
            PenjadwalAdzan.cekJadwal(this, Lokasi.terakhir(preferensi));
        }
    }

    @Override
    public void onProviderDisabled(@NonNull String penyedia) {
        akhiri();
    }

    private void akhiri() {
        lepasGps();
        stopSelf();
    }

    private void lepasGps() {
        penjadwal.removeCallbacksAndMessages(null);
        if (pengelolaLokasi != null) {
            try {
                LocationManagerCompat.removeUpdates(pengelolaLokasi, this);
            } catch (SecurityException dicabut) {
                Log.w("ServisLokasiAdzan", "Izin GPS dicabut saat menghentikan pencarian", dicabut);
            } finally {
                pengelolaLokasi = null;
            }
        }
    }

    @Override
    public void onDestroy() {
        lepasGps();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent niat) {
        return null;
    }
}