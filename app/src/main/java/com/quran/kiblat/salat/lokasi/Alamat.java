package com.quran.kiblat.salat.lokasi;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.location.Location;
import android.util.AtomicFile;
import android.util.Log;

import com.quran.kiblat.salat.umum.Latar;
import com.quran.kiblat.salat.umum.Pref;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Nama desa dan kecamatan dari batas wilayah BIG di dalam aplikasi.
 */
public final class Alamat {

    private static final String ASET = "wilayah_202606.sqlite";
    private static final String KUNCI = "alamat_luring";
    private static final String TIDAK_DIKENAL = "Dimanapun Anda berada";
    private static final int SKALA = 100_000;
    private static final int LEBAR_SEL = SKALA / 10;
    private static SQLiteDatabase basisData;
    private static double lintangTerakhir = Double.NaN;
    private static double bujurTerakhir = Double.NaN;
    private static String namaTerakhir;

    private Alamat() {
    }

    public static String tersimpan(SharedPreferences preferensi) {
        return preferensi.getString(KUNCI, TIDAK_DIKENAL);
    }

    public static void perbarui(Context konteks) {
        Context aplikasi = konteks.getApplicationContext();
        Latar.jalankan(() -> simpanAlamatTerakhir(aplikasi));
    }

    /**
     * Dipanggil di utas latar untuk koordinat yang ditampilkan layar.
     */
    public static String untukLokasi(Context konteks, Location lokasi) {
        if (Lokasi.simpananKosong(Pref.dari(konteks))) return null;
        try {
            return cariDenganTembolok(konteks, lokasi.getLatitude(), lokasi.getLongitude());
        } catch (IOException | SQLiteException | IllegalArgumentException gagal) {
            Log.w("Alamat", "Gagal membaca data batas wilayah", gagal);
            return null;
        }
    }

    private static synchronized void simpanAlamatTerakhir(Context konteks) {
        SharedPreferences preferensi = Pref.dari(konteks);
        if (Lokasi.simpananKosong(preferensi)) {
            return;
        }
        // Ambil fix setelah memperoleh kunci agar pekerjaan lama tidak menimpa alamat yang lebih baru.
        Location lokasi = Lokasi.terakhir(preferensi);
        try {
            String alamat = cariDenganTembolok(konteks, lokasi.getLatitude(), lokasi.getLongitude());
            String teks = alamat == null ? TIDAK_DIKENAL : alamat;
            if (!teks.equals(preferensi.getString(KUNCI, null))) {
                preferensi.edit().putString(KUNCI, teks).apply();
            }
        } catch (IOException | SQLiteException | IllegalArgumentException gagal) {
            Log.w("Alamat", "Gagal membaca data batas wilayah", gagal);
            preferensi.edit().remove(KUNCI).apply();
        }
    }

    private static synchronized String cariDenganTembolok(Context konteks, double lintang, double bujur)
            throws IOException {
        if (lintang != lintangTerakhir || bujur != bujurTerakhir) {
            namaTerakhir = cari(konteks, lintang, bujur);
            lintangTerakhir = lintang;
            bujurTerakhir = bujur;
        }
        return namaTerakhir;
    }

    /**
     * Dipanggil dari utas latar karena pembacaan pertama menyalin aset ke penyimpanan aplikasi.
     */
    static String cari(Context konteks, double lintang, double bujur) throws IOException {
        if (!Double.isFinite(lintang) || !Double.isFinite(bujur)
                || lintang < -90 || lintang > 90 || bujur < -180 || bujur > 180) {
            return null;
        }
        double x = bujur * SKALA;
        double y = lintang * SKALA;
        int sel = (int) Math.floor(x / LEBAR_SEL) * 4096 + (int) Math.floor(y / LEBAR_SEL);
        try (Cursor calon = bukaBasisData(konteks).rawQuery(
                """
                        SELECT desa.nama, kecamatan.nama, desa.batas
                        FROM sel JOIN desa ON desa.id = sel.desa
                        JOIN kecamatan ON kecamatan.id = desa.kec
                        WHERE sel.posisi = ? ORDER BY sel.desa
                        """, new String[]{Integer.toString(sel)})) {
            while (calon.moveToNext()) {
                if (BatasWilayah.memuat(calon.getBlob(2), x, y)) {
                    return calon.getString(0) + ", kec. " + calon.getString(1);
                }
            }
        }
        return null;
    }

    private static synchronized SQLiteDatabase bukaBasisData(Context konteks) throws IOException {
        if (basisData != null) {
            return basisData;
        }
        File berkas = new File(konteks.getNoBackupFilesDir(), ASET);
        if (!berkas.isFile()) {
            AtomicFile atomik = new AtomicFile(berkas);
            try (InputStream sumber = konteks.getAssets().open(ASET)) {
                FileOutputStream tujuan = atomik.startWrite();
                try {
                    byte[] blok = new byte[64 * 1024];
                    int panjang;
                    while ((panjang = sumber.read(blok)) != -1) {
                        tujuan.write(blok, 0, panjang);
                    }
                    atomik.finishWrite(tujuan);
                } catch (IOException gagal) {
                    atomik.failWrite(tujuan);
                    throw gagal;
                }
            }
        }
        basisData = SQLiteDatabase.openDatabase(berkas.getPath(), null, SQLiteDatabase.OPEN_READONLY);
        return basisData;
    }
}