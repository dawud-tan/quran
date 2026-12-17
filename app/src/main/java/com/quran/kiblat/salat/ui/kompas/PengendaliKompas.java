package com.quran.kiblat.salat.ui.kompas;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.os.CancellationSignal;
import android.provider.Settings;

import androidx.core.content.ContextCompat;
import androidx.core.location.LocationListenerCompat;
import androidx.core.location.LocationManagerCompat;

import com.quran.kiblat.salat.alarm.PenjadwalAdzan;
import com.quran.kiblat.salat.hisab.MedanMagnetBumi;
import com.quran.kiblat.salat.izin.Izin;
import com.quran.kiblat.salat.lokasi.Alamat;
import com.quran.kiblat.salat.lokasi.Lokasi;
import com.quran.kiblat.salat.umum.Pref;

import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * Sensor dan GPS tanpa View; masa hidupnya mengikuti halaman Compose yang aktif.
 */
public final class PengendaliKompas implements Kompas.Pendengar {
    private final Activity aktivitas;
    private final Pendengar pendengar;
    private final SharedPreferences pref;
    private final Kompas kompas;
    private final LocationManager pengelola;
    private final LocationListenerCompat gps = this::lokasiDariGps;
    private CancellationSignal permintaanGps;
    private Location lokasiAlarm;
    private Location lokasi;
    private float deklinasi;
    private LocalDate tanggal;
    private boolean aktif;
    private boolean sudahIngatkan;

    public PengendaliKompas(Activity aktivitas, Pendengar pendengar) {
        this.aktivitas = aktivitas;
        this.pendengar = pendengar;
        pref = Pref.dari(aktivitas);
        kompas = new Kompas(aktivitas, this);
        pengelola = aktivitas.getSystemService(LocationManager.class);
    }

    @SuppressLint("MissingPermission") // Izin.lokasiTepat diperiksa sebelum meminta GPS.
    public void mulai() {
        if (aktif) return;
        aktif = true;
        sudahIngatkan = false;
        lokasiAlarm = Lokasi.terakhir(pref);
        terima(Lokasi.perbarui(aktivitas, false));
        if (Izin.lokasiTepat(aktivitas)
                && pengelola.isProviderEnabled(LocationManager.GPS_PROVIDER)
                && Settings.Global.getInt(aktivitas.getContentResolver(),
                Settings.Global.AIRPLANE_MODE_ON, 0) == 0) {
            pengelola.requestLocationUpdates(LocationManager.GPS_PROVIDER, 600000, 1, gps);
        }
        kompas.mulai();
    }

    public void berhenti() {
        aktif = false;
        if (permintaanGps != null) {
            permintaanGps.cancel();
            permintaanGps = null;
        }
        kompas.berhenti();
        pengelola.removeUpdates(gps);
    }

    @SuppressLint("MissingPermission") // Izin.lokasiTepat diperiksa sebelum meminta GPS.
    public void cariGps(Consumer<Boolean> selesai) {
        if (!aktif || !Izin.lokasiTepat(aktivitas)
                || !pengelola.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            selesai.accept(false);
            return;
        }
        if (permintaanGps != null) permintaanGps.cancel();
        CancellationSignal permintaan = new CancellationSignal();
        permintaanGps = permintaan;
        try {
            LocationManagerCompat.getCurrentLocation(pengelola, LocationManager.GPS_PROVIDER,
                    permintaan, ContextCompat.getMainExecutor(aktivitas), baru -> {
                        if (permintaanGps != permintaan) return;
                        permintaanGps = null;
                        if (baru != null) lokasiDariGps(baru);
                        selesai.accept(baru != null);
                    });
        } catch (SecurityException | IllegalArgumentException gagal) {
            permintaanGps = null;
            selesai.accept(false);
        }
    }

    private void lokasiDariGps(Location baru) {
        if (!aktif) return;
        Lokasi.simpan(pref, baru);
        terima(Lokasi.terakhir(pref));
    }

    private void terima(Location baru) {
        lokasi = baru;
        deklinasi = new MedanMagnetBumi((float) baru.getLatitude(), (float) baru.getLongitude(),
                (float) baru.getAltitude(), System.currentTimeMillis()).getDeclination();
        tanggal = LocalDate.now();
        pendengar.lokasi(baru);
        // Fix baru harus mengganti alarm yang masih memakai lokasi lama/default.
        if (lokasiAlarm.distanceTo(baru) > 1000) {
            lokasiAlarm = baru;
            PenjadwalAdzan.cekJadwal(aktivitas, baru);
        }
        Alamat.perbarui(aktivitas);
    }

    @Override
    public void medanMagnet(float mikrotesla) {
        if (aktif) pendengar.medan(mikrotesla);
    }

    @Override
    public void arahMagnetik(double azimut) {
        if (!aktif) return;
        if (!LocalDate.now().equals(tanggal)) terima(lokasi);
        pendengar.arah((float) (azimut - deklinasi));
    }

    @Override
    public void akurasiRendah(int akurasi) {
        if (aktif && !sudahIngatkan) {
            sudahIngatkan = true;
            pendengar.akurasi(akurasi);
        }
    }

    public interface Pendengar {
        void lokasi(Location lokasi);

        void arah(float utaraSejati);

        void medan(float mikrotesla);

        void akurasi(int akurasi);
    }
}